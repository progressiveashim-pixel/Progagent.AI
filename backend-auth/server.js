const crypto = require("node:crypto");
const fs = require("node:fs");
const path = require("node:path");
const express = require("express");
const cors = require("cors");
const helmet = require("helmet");
const rateLimit = require("express-rate-limit");
const Database = require("better-sqlite3");
const { OAuth2Client } = require("google-auth-library");
const jwt = require("jsonwebtoken");
const { ROLES, hasRole, isAllowedRole, normalizeAdminEmails, isSoleAdminEmailConfigured, SOLE_ADMIN_EMAIL } = require("./authz");
const { createAgentRouter } = require("./agent-runtime");
const { SKILLS, GMAIL_AUTOMATION_SKILL } = require("./skill-catalog");

const requiredEnv = ["GOOGLE_WEB_CLIENT_ID", "SESSION_SECRET", "ADMIN_EMAILS"];
for (const key of requiredEnv) {
  if (!process.env[key]) throw new Error(`Missing required environment variable: ${key}`);
}
if (process.env.SESSION_SECRET.length < 32) {
  throw new Error("SESSION_SECRET must be at least 32 characters.");
}
if (!isSoleAdminEmailConfigured(process.env.ADMIN_EMAILS)) {
  throw new Error(`ADMIN_EMAILS must contain only ${SOLE_ADMIN_EMAIL}.`);
}

const app = express();
const googleClient = new OAuth2Client(process.env.GOOGLE_WEB_CLIENT_ID);
const databasePath = process.env.DATABASE_PATH || path.join(__dirname, "progagent-auth.sqlite");
fs.mkdirSync(path.dirname(databasePath), { recursive: true });
const db = new Database(databasePath);
db.pragma("journal_mode = WAL");
db.pragma("foreign_keys = ON");
db.exec(`
  CREATE TABLE IF NOT EXISTS users (
    google_sub TEXT PRIMARY KEY,
    email TEXT NOT NULL UNIQUE,
    name TEXT NOT NULL DEFAULT '',
    picture TEXT NOT NULL DEFAULT '',
    role TEXT NOT NULL CHECK(role IN ('ADMIN','STUDENT','PARENT')),
    is_minor INTEGER NOT NULL DEFAULT 0,
    guardian_consent_at TEXT,
    created_at TEXT NOT NULL,
    updated_at TEXT NOT NULL
  );
  CREATE TABLE IF NOT EXISTS sessions (
    jti TEXT PRIMARY KEY,
    google_sub TEXT NOT NULL REFERENCES users(google_sub),
    expires_at INTEGER NOT NULL,
    revoked_at TEXT
  );
  CREATE TABLE IF NOT EXISTS approval_requests (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    requester_sub TEXT NOT NULL REFERENCES users(google_sub),
    action TEXT NOT NULL CHECK(action IN ('SHARE','SEND','DELETE','PUBLISH')),
    target TEXT NOT NULL,
    details TEXT NOT NULL DEFAULT '',
    status TEXT NOT NULL DEFAULT 'PENDING' CHECK(status IN ('PENDING','APPROVED','REJECTED')),
    reviewer_sub TEXT REFERENCES users(google_sub),
    review_note TEXT NOT NULL DEFAULT '',
    created_at TEXT NOT NULL,
    reviewed_at TEXT
  );
  CREATE TABLE IF NOT EXISTS module_controls (
    module_id TEXT PRIMARY KEY,
    enabled INTEGER NOT NULL DEFAULT 1,
    updated_at TEXT NOT NULL
  );
  CREATE TABLE IF NOT EXISTS task_queue (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    owner_sub TEXT NOT NULL REFERENCES users(google_sub),
    title TEXT NOT NULL,
    skill_id TEXT NOT NULL,
    payload TEXT NOT NULL DEFAULT '{}',
    status TEXT NOT NULL DEFAULT 'QUEUED'
      CHECK(status IN ('QUEUED','RUNNING','COMPLETED','FAILED','CANCELLED')),
    result TEXT NOT NULL DEFAULT '',
    created_at TEXT NOT NULL,
    started_at TEXT,
    finished_at TEXT
  );
  CREATE TABLE IF NOT EXISTS payment_requests (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    owner_sub TEXT NOT NULL REFERENCES users(google_sub),
    plan_id TEXT NOT NULL,
    amount_minor INTEGER NOT NULL,
    currency TEXT NOT NULL,
    status TEXT NOT NULL DEFAULT 'PENDING'
      CHECK(status IN ('PENDING','HANDOFF_CREATED','FAILED','CANCELLED')),
    provider TEXT NOT NULL DEFAULT '',
    provider_session_id TEXT NOT NULL DEFAULT '',
    created_at TEXT NOT NULL
  );
`);

const seedModules = db.prepare(
  "INSERT OR IGNORE INTO module_controls (module_id,enabled,updated_at) VALUES (?,?,?)"
);
const moduleSeedTime = new Date().toISOString();
for (const skill of [...SKILLS, GMAIL_AUTOMATION_SKILL]) {
  seedModules.run(skill.id, 1, moduleSeedTime);
}

app.disable("x-powered-by");
app.use(helmet());
app.use(express.json({ limit: "32kb" }));
app.use(cors({
  origin: (process.env.ALLOWED_ORIGINS || "").split(",").map(x => x.trim()).filter(Boolean),
  methods: ["GET", "POST", "PATCH"],
  allowedHeaders: ["Content-Type", "Authorization"]
}));
app.use(express.static(path.join(__dirname, "..", "web"), {
  extensions: ["html"],
  maxAge: "1h"
}));

const authLimiter = rateLimit({ windowMs: 15 * 60 * 1000, limit: 20, standardHeaders: "draft-7", legacyHeaders: false });
app.use("/auth/google", authLimiter);

function jsonError(res, status, error) {
  return res.status(status).json({ ok: false, error });
}

function adminEmails() {
  return normalizeAdminEmails(process.env.ADMIN_EMAILS);
}

function authenticate(req, res, next) {
  const header = req.get("authorization") || "";
  const match = header.match(/^Bearer\s+(.+)$/i);
  if (!match) return jsonError(res, 401, "Authentication required.");
  try {
    const claims = jwt.verify(match[1], process.env.SESSION_SECRET, {
      issuer: "progagent-auth",
      audience: "progagent-mobile"
    });
    const session = db.prepare("SELECT jti FROM sessions WHERE jti = ? AND revoked_at IS NULL AND expires_at > ?")
      .get(claims.jti, Math.floor(Date.now() / 1000));
    if (!session) return jsonError(res, 401, "Session expired or signed out.");
    const user = db.prepare("SELECT google_sub AS sub, email, name, picture, role, is_minor AS isMinor FROM users WHERE google_sub = ?")
      .get(claims.sub);
    if (!user) return jsonError(res, 401, "Account not found.");
    req.user = user;
    req.sessionJti = claims.jti;
    next();
  } catch (_) {
    return jsonError(res, 401, "Invalid or expired session.");
  }
}

function requireAdmin(req, res, next) {
  if (!hasRole(req.user, ROLES.ADMIN)) return jsonError(res, 403, "Admin access required.");
  next();
}

app.get("/health", (_req, res) => res.json({ ok: true, service: "PROGAGENT.AI Auth API" }));

app.get("/public/brands", (_req, res) => res.json({
  ok: true,
  brands: [
    { id: "progagent", name: "ProgAgent.AI", audience: "Public", tagline: "The Unified AI Agent" },
    { id: "artech", name: "ARtech.AI", audience: "Student Mode", tagline: "Learn, create and build safely" },
    { id: "comicsonic", name: "COMICSONIC.AI", audience: "Admin Only", tagline: "Private creative intelligence" }
  ]
}));

app.get("/public/skills", (_req, res) => {
  const modules = db.prepare("SELECT module_id,enabled FROM module_controls").all();
  const enabled = new Map(modules.map(row => [row.module_id, Boolean(row.enabled)]));
  res.json({
    ok: true,
    skills: SKILLS.filter(skill => enabled.get(skill.id) !== false),
    gmailAutomation: GMAIL_AUTOMATION_SKILL
  });
});

app.get("/public/plans", (_req, res) => res.json({
  ok: true,
  plans: [
    { id: "public-free", name: "Public", amountMinor: 0, currency: "USD", billing: "free" },
    { id: "student-monthly", name: "ARtech.AI Student", amountMinor: 499, currency: "USD", billing: "monthly" },
    { id: "admin-monthly", name: "Central Intelligence Admin", amountMinor: 1999, currency: "USD", billing: "monthly" }
  ]
}));

app.post("/payments/checkout", authenticate, (req, res) => {
  const planId = req.body?.planId;
  const plans = {
    "student-monthly": { amountMinor: 499, currency: "USD" },
    "admin-monthly": { amountMinor: 1999, currency: "USD" }
  };
  if (!Object.hasOwn(plans, planId || "")) return jsonError(res, 400, "Choose a valid paid plan.");
  const plan = plans[planId];
  const result = db.prepare(`
    INSERT INTO payment_requests (owner_sub,plan_id,amount_minor,currency,status,created_at)
    VALUES (?,?,?,?,?,?)
  `).run(req.user.sub, planId, plan.amountMinor, plan.currency, "PENDING", new Date().toISOString());
  res.status(201).json({
    ok: true,
    paymentId: result.lastInsertRowid,
    status: "PENDING",
    message: "No payment was charged. A live provider can be connected only through approved deployment configuration."
  });
});

app.post("/tasks", authenticate, (req, res) => {
  const title = req.body?.title;
  const skillId = req.body?.skillId;
  const payload = req.body?.payload;
  if (typeof title !== "string" || !title.trim() || title.length > 120) {
    return jsonError(res, 400, "A task title is required.");
  }
  const skill = SKILLS.find(item => item.id === skillId) ||
    (skillId === GMAIL_AUTOMATION_SKILL.id ? GMAIL_AUTOMATION_SKILL : null);
  if (!skill) {
    return jsonError(res, 400, "Unknown skill.");
  }
  if (skill.adminOnly && req.user.role !== "ADMIN") {
    return jsonError(res, 403, `${skill.name} is Admin-only.`);
  }
  const moduleControl = db.prepare("SELECT enabled FROM module_controls WHERE module_id=?").get(skillId);
  if (!moduleControl?.enabled) {
    return jsonError(res, 403, "This skill is currently disabled by an administrator.");
  }
  const running = db.prepare("SELECT COUNT(*) AS count FROM task_queue WHERE status='RUNNING'").get().count;
  if (running >= 3) return jsonError(res, 429, "Only three concurrent tasks are allowed.");
  const status = "RUNNING";
  const now = new Date().toISOString();
  const result = db.prepare(`
    INSERT INTO task_queue (owner_sub,title,skill_id,payload,status,created_at,started_at)
    VALUES (?,?,?,?,?,?,?)
  `).run(req.user.sub, title.trim(), skillId, JSON.stringify(payload || {}), status, now, now);
  res.status(201).json({ ok: true, taskId: result.lastInsertRowid, status, concurrencyLimit: 3 });
});

app.get("/tasks", authenticate, (req, res) => {
  const tasks = db.prepare(`
    SELECT id,title,skill_id AS skillId,payload,status,result,created_at AS createdAt,
           started_at AS startedAt,finished_at AS finishedAt
    FROM task_queue WHERE owner_sub=? ORDER BY id DESC LIMIT 100
  `).all(req.user.sub);
  res.json({ ok: true, tasks });
});

app.post("/tasks/:id/complete", authenticate, (req, res) => {
  const id = Number(req.params.id);
  const task = db.prepare("SELECT id,status FROM task_queue WHERE id=? AND owner_sub=?").get(id, req.user.sub);
  if (!task) return jsonError(res, 404, "Task not found.");
  if (task.status !== "RUNNING") return jsonError(res, 409, "Only running tasks can be completed.");
  const result = typeof req.body?.result === "string" ? req.body.result.slice(0, 4000) : "";
  db.prepare("UPDATE task_queue SET status='COMPLETED',result=?,finished_at=? WHERE id=?")
    .run(result, new Date().toISOString(), id);
  res.json({ ok: true, status: "COMPLETED" });
});

app.post("/tasks/:id/cancel", authenticate, (req, res) => {
  const id = Number(req.params.id);
  const result = db.prepare(`
    UPDATE task_queue SET status='CANCELLED',finished_at=? WHERE id=? AND owner_sub=? AND status='RUNNING'
  `).run(new Date().toISOString(), id, req.user.sub);
  if (!result.changes) return jsonError(res, 404, "Running task not found.");
  res.json({ ok: true, status: "CANCELLED" });
});

app.post("/central-intelligence/plan", authenticate, (req, res) => {
  const request = typeof req.body?.request === "string" ? req.body.request.trim().slice(0, 4000) : "";
  if (!request) return jsonError(res, 400, "A request is required.");
  const plan = [
    "Clarify the requested outcome and required approvals.",
    "Use only enabled skills appropriate to the account role.",
    "Keep Gmail Automation separate and Admin-only.",
    "Run at most three concurrent tasks.",
    "Stop before external send, publish, delete or purchase actions."
  ];
  res.json({ ok: true, plan, safety: "Human approval is required for sensitive actions." });
});

app.post("/auth/google", async (req, res) => {
  try {
    const { idToken, nonce, authIntent, requestedRole, ageGroup, guardianConsent } = req.body || {};
    if (!["SIGN_UP", "SIGN_IN"].includes(authIntent)) {
      return jsonError(res, 400, "Choose whether to create an account or sign in.");
    }
    if (typeof idToken !== "string" || typeof nonce !== "string" || nonce.length < 16) {
      return jsonError(res, 400, "A Google ID token and valid sign-in nonce are required.");
    }
    const ticket = await googleClient.verifyIdToken({
      idToken,
      audience: process.env.GOOGLE_WEB_CLIENT_ID
    });
    const payload = ticket.getPayload();
    if (!payload || !payload.sub || payload.email_verified !== true || payload.nonce !== nonce) {
      return jsonError(res, 401, "Google identity could not be verified.");
    }

    const email = String(payload.email || "").trim().toLowerCase();
    if (!email.endsWith("@gmail.com")) {
      return jsonError(res, 403, "Please sign in with a Gmail address.");
    }
    const now = new Date().toISOString();
    const existing = db.prepare("SELECT role,is_minor,guardian_consent_at FROM users WHERE google_sub = ?").get(payload.sub);
    const isAllowlistedAdmin = adminEmails().has(email);

    // Keep account creation and returning-user sign-in distinct, as in a conventional auth flow.
    if (authIntent === "SIGN_IN" && !existing && !isAllowlistedAdmin) {
      return jsonError(res, 404, "No account was found for this Google account. Choose Sign up first.");
    }
    if (authIntent === "SIGN_UP" && existing && !isAllowlistedAdmin) {
      return jsonError(res, 409, "An account already exists. Choose Log in instead.");
    }
    if (authIntent === "SIGN_UP" && !isAllowlistedAdmin &&
        (!isAllowedRole(requestedRole) || ![ROLES.STUDENT, ROLES.PARENT].includes(requestedRole))) {
      return jsonError(res, 400, "Choose Student or Parent for a new account.");
    }
    if (!existing && !isAllowlistedAdmin) {
      if (!["UNDER_18", "18_PLUS"].includes(ageGroup)) {
        return jsonError(res, 400, "Choose the appropriate age group.");
      }
      if (ageGroup === "UNDER_18" && requestedRole !== ROLES.STUDENT) {
        return jsonError(res, 400, "Under-18 accounts must use the Student role.");
      }
      if (ageGroup === "UNDER_18" && guardianConsent !== true) {
        return jsonError(res, 400, "Guardian consent is required before creating an under-18 student account.");
      }
    }
    const role = isAllowlistedAdmin ? ROLES.ADMIN :
      (existing && existing.role !== ROLES.ADMIN ? existing.role : requestedRole);
    const minor = existing ? existing.is_minor : (ageGroup === "UNDER_18" ? 1 : 0);
    const consentAt = existing ? existing.guardian_consent_at :
      (minor && guardianConsent === true ? now : null);

    db.prepare(`
      INSERT INTO users (google_sub,email,name,picture,role,is_minor,guardian_consent_at,created_at,updated_at)
      VALUES (@sub,@email,@name,@picture,@role,@minor,@consentAt,@now,@now)
      ON CONFLICT(google_sub) DO UPDATE SET
        email=excluded.email, name=excluded.name, picture=excluded.picture,
        role=excluded.role, updated_at=excluded.updated_at
    `).run({
      sub: payload.sub,
      email,
      name: String(payload.name || ""),
      picture: String(payload.picture || ""),
      role,
      minor,
      consentAt,
      now
    });

    const jti = crypto.randomUUID();
    const expiresAt = Math.floor(Date.now() / 1000) + 8 * 60 * 60;
    const sessionToken = jwt.sign({ sub: payload.sub, role, jti }, process.env.SESSION_SECRET, {
      expiresIn: "8h",
      issuer: "progagent-auth",
      audience: "progagent-mobile"
    });
    db.prepare("INSERT INTO sessions (jti,google_sub,expires_at) VALUES (?,?,?)")
      .run(jti, payload.sub, expiresAt);

    const user = db.prepare("SELECT google_sub AS sub,email,name,picture,role,is_minor AS isMinor FROM users WHERE google_sub = ?")
      .get(payload.sub);
    return res.json({ ok: true, token: sessionToken, expiresIn: 28800, user });
  } catch (error) {
    console.error("Google authentication failed:", error.message);
    return jsonError(res, 401, "Google sign-in failed. Check OAuth configuration and try again.");
  }
});

app.post("/auth/introspect", (req, res) => {
  if (typeof req.body?.token !== "string") return jsonError(res, 401, "Authentication required.");
  req.headers.authorization = "Bearer " + req.body.token;
  return authenticate(req, res, () => {
    if (!hasRole(req.user, ROLES.ADMIN)) return jsonError(res, 403, "Admin access required.");
    return res.json({ ok: true, role: req.user.role, email: req.user.email });
  });
});

app.get("/auth/me", authenticate, (req, res) => res.json({ ok: true, user: req.user }));

app.post("/auth/signout", authenticate, (req, res) => {
  db.prepare("UPDATE sessions SET revoked_at = ? WHERE jti = ?").run(new Date().toISOString(), req.sessionJti);
  return res.json({ ok: true });
});

app.get("/admin/agent", authenticate, requireAdmin, (_req, res) => {
  res.json({ ok: true, access: "ADMIN_PERSONAL_AGENT" });
});
app.use("/admin/agent", createAgentRouter({ db, authenticate, requireAdmin }));

app.get("/admin/modules", authenticate, requireAdmin, (_req, res) => {
  const rows = db.prepare("SELECT module_id AS moduleId,enabled,updated_at AS updatedAt FROM module_controls ORDER BY module_id").all();
  res.json({ ok: true, modules: rows, comicsonic: { enabled: true, adminOnly: true } });
});

app.patch("/admin/modules/:id", authenticate, requireAdmin, (req, res) => {
  const moduleId = req.params.id;
  if (typeof req.body?.enabled !== "boolean") return jsonError(res, 400, "Enabled must be true or false.");
  const known = [...SKILLS, GMAIL_AUTOMATION_SKILL].some(skill => skill.id === moduleId);
  if (!known) return jsonError(res, 404, "Module not found.");
  db.prepare("UPDATE module_controls SET enabled=?,updated_at=? WHERE module_id=?")
    .run(req.body.enabled ? 1 : 0, new Date().toISOString(), moduleId);
  res.json({ ok: true, moduleId, enabled: req.body.enabled });
});

app.post("/actions/request", authenticate, (req, res) => {
  const { action, target, details = "" } = req.body || {};
  if (!["SHARE", "SEND", "DELETE", "PUBLISH"].includes(action)) {
    return jsonError(res, 400, "Unsupported sensitive action.");
  }
  if (typeof target !== "string" || !target.trim() || target.length > 500 ||
      typeof details !== "string" || details.length > 4000) {
    return jsonError(res, 400, "A valid target and short description are required.");
  }
  const result = db.prepare(`
    INSERT INTO approval_requests (requester_sub,action,target,details,created_at)
    VALUES (?,?,?,?,?)
  `).run(req.user.sub, action, target.trim(), details, new Date().toISOString());
  res.status(201).json({ ok: true, requestId: result.lastInsertRowid, status: "PENDING_ADMIN_APPROVAL" });
});

app.get("/admin/approvals", authenticate, requireAdmin, (_req, res) => {
  const rows = db.prepare(`
    SELECT a.id,a.action,a.target,a.details,a.status,a.created_at AS createdAt,
           u.email AS requesterEmail
    FROM approval_requests a JOIN users u ON u.google_sub=a.requester_sub
    ORDER BY a.id DESC LIMIT 100
  `).all();
  res.json({ ok: true, requests: rows });
});

app.post("/admin/approvals/:id/decision", authenticate, requireAdmin, (req, res) => {
  const id = Number(req.params.id);
  const { decision, note = "" } = req.body || {};
  if (!Number.isSafeInteger(id) || id < 1 || !["APPROVE", "REJECT"].includes(decision)) {
    return jsonError(res, 400, "Invalid approval decision.");
  }
  const request = db.prepare("SELECT id,status,requester_sub FROM approval_requests WHERE id = ?").get(id);
  if (!request) return jsonError(res, 404, "Approval request not found.");
  if (request.status !== "PENDING") return jsonError(res, 409, "This request has already been reviewed.");
  if (request.requester_sub === req.user.sub) return jsonError(res, 403, "A requester cannot approve their own action.");
  const status = decision === "APPROVE" ? "APPROVED" : "REJECTED";
  db.prepare(`
    UPDATE approval_requests SET status=?,reviewer_sub=?,review_note=?,reviewed_at=?
    WHERE id=? AND status='PENDING'
  `).run(status, req.user.sub, String(note).slice(0, 1000), new Date().toISOString(), id);
  res.json({ ok: true, status });
});

app.use((err, _req, res, _next) => {
  console.error("Unhandled API error:", err.message);
  res.status(500).json({ ok: false, error: "Internal server error." });
});

if (require.main === module) {
  const port = Number(process.env.PORT || 8080);
  app.listen(port, () => console.log(`PROGAGENT.AI Auth API listening on ${port}`));
}

module.exports = { app, db, authenticate, requireAdmin };

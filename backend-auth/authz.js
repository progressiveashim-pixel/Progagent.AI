const ROLES = Object.freeze({ ADMIN: "ADMIN", STUDENT: "STUDENT", PARENT: "PARENT" });
const SOLE_ADMIN_EMAIL = "progressiveashim@gmail.com";

function hasRole(user, role) {
  return Boolean(user && user.role === role);
}

function isAllowedRole(role) {
  return Object.values(ROLES).includes(role);
}

function normalizeAdminEmails(value) {
  return new Set(String(value || "").split(",").map(email => email.trim().toLowerCase()).filter(Boolean));
}

function isSoleAdminEmailConfigured(value) {
  const emails = normalizeAdminEmails(value);
  return emails.size === 1 && emails.has(SOLE_ADMIN_EMAIL);
}

module.exports = {
  ROLES,
  SOLE_ADMIN_EMAIL,
  hasRole,
  isAllowedRole,
  normalizeAdminEmails,
  isSoleAdminEmailConfigured
};

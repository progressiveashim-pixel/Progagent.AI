const test = require("node:test");
const assert = require("node:assert/strict");
const {
  ROLES,
  SOLE_ADMIN_EMAIL,
  hasRole,
  isAllowedRole,
  normalizeAdminEmails,
  isSoleAdminEmailConfigured
} = require("../authz");

test("only the three supported account roles are valid", () => {
  assert.equal(isAllowedRole(ROLES.ADMIN), true);
  assert.equal(isAllowedRole(ROLES.STUDENT), true);
  assert.equal(isAllowedRole(ROLES.PARENT), true);
  assert.equal(isAllowedRole("USER"), false);
  assert.equal(isAllowedRole("OWNER"), false);
  assert.equal(isAllowedRole("admin"), false);
});

test("role checks require an exact server-assigned role", () => {
  assert.equal(hasRole({ role: ROLES.ADMIN }, ROLES.ADMIN), true);
  assert.equal(hasRole({ role: ROLES.STUDENT }, ROLES.ADMIN), false);
  assert.equal(hasRole({ role: ROLES.PARENT }, ROLES.ADMIN), false);
  assert.equal(hasRole(null, ROLES.ADMIN), false);
});

test("Admin email matching is case-insensitive and whitespace-normalized", () => {
  const emails = normalizeAdminEmails("  Progressiveashim@gmail.com , ");
  assert.equal(emails.size, 1);
  assert.equal(emails.has(SOLE_ADMIN_EMAIL), true);
});

test("only Progressiveashim@gmail.com can be configured as the sole Admin", () => {
  assert.equal(isSoleAdminEmailConfigured("Progressiveashim@gmail.com"), true);
  assert.equal(isSoleAdminEmailConfigured(" progressiveashim@gmail.com "), true);
  assert.equal(isSoleAdminEmailConfigured("other@gmail.com"), false);
  assert.equal(isSoleAdminEmailConfigured("Progressiveashim@gmail.com,other@gmail.com"), false);
  assert.equal(isSoleAdminEmailConfigured(""), false);
});

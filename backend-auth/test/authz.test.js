const test = require("node:test");
const assert = require("node:assert/strict");
const { ROLES, hasRole, isAllowedRole } = require("../authz");

test("only the three supported account roles are valid", () => {
  assert.equal(isAllowedRole(ROLES.ADMIN), true);
  assert.equal(isAllowedRole(ROLES.STUDENT), true);
  assert.equal(isAllowedRole(ROLES.PARENT), true);
  assert.equal(isAllowedRole("OWNER"), false);
  assert.equal(isAllowedRole("admin"), false);
});

test("role checks require an exact server-assigned role", () => {
  assert.equal(hasRole({ role: ROLES.ADMIN }, ROLES.ADMIN), true);
  assert.equal(hasRole({ role: ROLES.STUDENT }, ROLES.ADMIN), false);
  assert.equal(hasRole({ role: ROLES.PARENT }, ROLES.ADMIN), false);
  assert.equal(hasRole(null, ROLES.ADMIN), false);
});

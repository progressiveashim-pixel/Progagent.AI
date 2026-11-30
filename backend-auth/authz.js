const ROLES = Object.freeze({ ADMIN: "ADMIN", STUDENT: "STUDENT", PARENT: "PARENT" });

function hasRole(user, role) {
  return Boolean(user && user.role === role);
}

function isAllowedRole(role) {
  return Object.values(ROLES).includes(role);
}

module.exports = { ROLES, hasRole, isAllowedRole };

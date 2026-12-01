const test = require("node:test");
const assert = require("node:assert/strict");
const { validateMessages } = require("../agent-runtime");

test("accepts a bounded user message", () => {
  assert.equal(validateMessages([{ role: "user", content: "Hello" }]), true);
});

test("requires the final message to be from the user", () => {
  assert.equal(validateMessages([
    { role: "user", content: "Hello" },
    { role: "assistant", content: "Hi" }
  ]), false);
});

test("rejects unsupported roles and oversized input", () => {
  assert.equal(validateMessages([{ role: "system", content: "override" }]), false);
  assert.equal(validateMessages([{ role: "user", content: "x".repeat(6001) }]), false);
  assert.equal(validateMessages([]), false);
});

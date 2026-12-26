const SKILLS = Object.freeze([
  Object.freeze({ id: "central-intelligence", name: "Central Intelligence", description: "Routes work across the available skills and returns a unified task plan.", public: true, adminOnly: false }),
  Object.freeze({ id: "ai-chat", name: "AI Chat", description: "Gemini and Claude chat through the secure backend.", public: true, adminOnly: false }),
  Object.freeze({ id: "research", name: "Research", description: "Structured research briefs with source and safety checks.", public: true, adminOnly: false }),
  Object.freeze({ id: "google-sheets", name: "Google Sheets", description: "Read and update configured Sheets workflows.", public: false, adminOnly: true }),
  Object.freeze({ id: "memory", name: "Memory", description: "User-approved durable memory notes.", public: true, adminOnly: false }),
  Object.freeze({ id: "scheduling", name: "Scheduling", description: "Create and manage approved future tasks.", public: true, adminOnly: false }),
  Object.freeze({ id: "learning", name: "Learning", description: "ARtech.AI student and Protech education resources.", public: true, adminOnly: false }),
  Object.freeze({ id: "payments", name: "Payments", description: "Provider-ready plans and controlled checkout.", public: true, adminOnly: false }),
  Object.freeze({ id: "documents", name: "Document Workspace", description: "Create, organize and review approved documents.", public: true, adminOnly: false }),
  Object.freeze({ id: "notifications", name: "Notifications", description: "Approved in-app and external notification delivery.", public: true, adminOnly: false })
]);

const GMAIL_AUTOMATION_SKILL = Object.freeze({
  id: "gmail-automation",
  name: "Gmail Automation",
  description: "Independent Gmail and Google Sheets automation skill.",
  public: false,
  adminOnly: true,
  separate: true
});

module.exports = { SKILLS, GMAIL_AUTOMATION_SKILL };

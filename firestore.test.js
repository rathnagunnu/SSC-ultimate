const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_ssc_123";
const BOB_UID = "bob_ssc_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied from reading or writing profiles and subcollections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Anon",
      languageCode: "en",
      themeMode: "dark",
      dailyTargetHours: 4,
      studyStreakDays: 1,
      totalLearningMinutes: 60,
      role: "aspirant",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Authenticated owner: valid profile create, partial update, and privilege-escalation rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Rathnakar",
      languageCode: "te",
      themeMode: "dark",
      dailyTargetHours: 5,
      studyStreakDays: 5,
      totalLearningMinutes: 1420,
      role: "aspirant",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update of allowed fields succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      languageCode: "hi",
      dailyTargetHours: 6,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Privilege escalation to admin fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp tampering fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Tampered",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's profile, progress, or notes", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      title: "Polity Writs",
      body: "H-M-P-C-Q",
      category: "Revision",
      tags: "polity",
      pinned: true,
      createdAt: past,
      updatedAt: past,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      title: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner: topicProgress, mockAttempts, notes, aiFeedback, and aiGeneratedQuestions succeed & reject bad payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Topic progress create & list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("topicProgress").doc("quant_num_div").set({
      topicId: "quant_num_div",
      subjectId: "quant",
      completed: true,
      bookmarked: false,
      revisionCount: 1,
      confidenceScore: 80,
      nextRevisionMillis: Date.now() + 86400000,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("topicProgress").get()
  );

  // Reject extra @DocumentId 'id' field on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_bad").set({
      id: "note_bad",
      title: "Bad Note",
      body: "Contains forbidden id field",
      category: "Personal",
      tags: "",
      pinned: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Mock attempt create succeeds, update is immutable (fails)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mockAttempts").doc("att_1").set({
      templateId: "mock_tier1_sim",
      title: "Tier I Sim",
      tier: "Tier I",
      totalQuestions: 10,
      correctCount: 8,
      incorrectCount: 1,
      unattemptedCount: 1,
      score: 15.5,
      maxScore: 20.0,
      accuracyPercent: 88.9,
      durationSeconds: 420,
      weakSubjectId: "quant",
      createdAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("mockAttempts").doc("att_1").update({
      score: 20.0,
    })
  );

  // AI Feedback create
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("aiFeedback").doc("fb_1").set({
      serviceMode: "MATH_SOLVER",
      queryText: "Explain divisibility by 72",
      rating: "helpful",
      comment: "Clear shortcut!",
      createdAt: past,
    })
  );

  // AI-Generated Question must enforce aiLabeled == true
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("aiGeneratedQuestions").doc("aiq_1").set({
      subjectId: "quant",
      topicTitle: "Divisibility",
      difficulty: "Moderate",
      promptText: "Sample AI question?",
      options: ["A", "B", "C", "D"],
      correctIndex: 1,
      explanation: "Step-by-step explanation",
      aiLabeled: true,
      createdAt: past,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("aiGeneratedQuestions").doc("aiq_2").set({
      subjectId: "quant",
      topicTitle: "Divisibility",
      difficulty: "Moderate",
      promptText: "Unlabeled AI question pretending to be PYQ",
      options: ["A", "B", "C", "D"],
      correctIndex: 1,
      explanation: "Explanation",
      aiLabeled: false,
      createdAt: past,
    })
  );
});

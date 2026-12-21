const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function futureDate(offsetMs = 60000) {
  return new Date(Date.now() + offsetMs);
}

function baseProfile() {
  const ts = pastDate(10000);
  return {
    displayName: "أحمد علي",
    email: "ahmed@example.com",
    planTier: "free",
    themeMode: "system",
    languageCode: "ar",
    educationLevel: "ثانوي",
    favoriteSubjects: ["رياضيات", "فيزياء"],
    completedLessonsCount: 0,
    streakDays: 1,
    dailyAiCount: 0,
    dailyQuizCount: 0,
    dailyAnalysisCount: 0,
    quotaDate: "2026-12-20",
    createdAt: ts,
    updatedAt: ts,
  };
}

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

test("Unauthenticated user cannot read or write user data", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(baseProfile()));
  await assertFails(unauth.collection("users").doc(ALICE_UID).collection("conversations").get());
  await assertFails(unauth.collection("users").get());
});

test("Owner can create, read, update allowed fields, and cannot escalate planTier or spoof createdAt", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = alice.collection("users").doc(ALICE_UID);

  await assertSucceeds(ref.set(baseProfile()));
  await assertSucceeds(ref.get());

  // Cannot list /users collection
  await assertFails(alice.collection("users").get());

  // Valid partial update
  await assertSucceeds(
    ref.update({
      displayName: "أحمد محمد",
      themeMode: "dark",
      dailyAiCount: 2,
      updatedAt: pastDate(1000),
    })
  );

  // Cannot self-upgrade planTier to pro
  await assertFails(
    ref.update({
      planTier: "pro",
      updatedAt: pastDate(500),
    })
  );

  // Cannot mutate createdAt
  await assertFails(
    ref.update({
      createdAt: pastDate(500),
      updatedAt: pastDate(500),
    })
  );

  // Cannot inject ghost field
  await assertFails(
    ref.update({
      isAdmin: true,
      updatedAt: pastDate(500),
    })
  );

  // Cannot send future timestamp
  await assertFails(
    ref.update({
      displayName: "أحمد",
      updatedAt: futureDate(),
    })
  );

  // Cross-user isolation
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ displayName: "Hacked" }));
  await assertFails(bob.collection("users").doc(ALICE_UID).delete());
});

test("Self-assigned pro plan on create is rejected", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const badProfile = { ...baseProfile(), planTier: "pro" };
  await assertFails(alice.collection("users").doc(ALICE_UID).set(badProfile));
});

test("Conversations and messages enforce ownership and immutability", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(10000);

  const convRef = alice.collection("users").doc(ALICE_UID).collection("conversations").doc("conv_1");
  await assertSucceeds(
    convRef.set({
      title: "شرح قانون نيوتن",
      subject: "فيزياء",
      lastMessagePreview: "ما هو القانون الثاني؟",
      messageCount: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Query list matches client repo
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("conversations").get()
  );

  // Reject extra @DocumentId field 'id'
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("conversations").doc("conv_2").set({
      id: "conv_2",
      title: "محادثة",
      subject: "",
      lastMessagePreview: "",
      messageCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  const msgRef = convRef.collection("messages").doc("msg_1");
  await assertSucceeds(
    msgRef.set({
      role: "user",
      content: "اشرح لي قانون نيوتن الثاني ببساطة",
      subject: "فيزياء",
      createdAt: ts,
    })
  );

  // Messages are immutable
  await assertFails(msgRef.update({ content: "تم التعديل" }));

  // Bob cannot read or write Alice's conversations/messages
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("conversations").get()
  );
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("conversations").doc("conv_1").collection("messages").get()
  );
});

test("Documents, quizzes, flashcards, studyPlans, and activities enforce per-user isolation and schema bounds", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = pastDate(8000);

  // Document
  const docRef = alice.collection("users").doc(ALICE_UID).collection("documents").doc("doc_1");
  await assertSucceeds(
    docRef.set({
      title: "درس الخلية النباتية",
      subject: "أحياء",
      sourceType: "image",
      analysisMode: "summary",
      extractedText: "تحتوي الخلية النباتية على جدار خلوي وبلاستيدات خضراء",
      summary: "ملخص مكونات الخلية النباتية",
      explanation: "شرح مبسط للمبتدئين",
      keyPoints: ["الجدار الخلوي", "البلاستيدات الخضراء"],
      pageCount: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("documents").doc("doc_1").get());

  // Quiz
  const quizRef = alice.collection("users").doc(ALICE_UID).collection("quizzes").doc("quiz_1");
  await assertSucceeds(
    quizRef.set({
      subject: "رياضيات",
      topic: "المعادلات الخطية",
      difficulty: "medium",
      questionTypes: ["mcq", "tf"],
      questionCount: 2,
      questions: [
        { prompt: "2 + 2 = ؟", type: "mcq", options: ["3", "4", "5", "6"], correctAnswer: "4", explanation: "جمع بسيط", aiFeedback: "" },
      ],
      userAnswers: ["4"],
      score: 1,
      percentage: 100,
      levelLabel: "ممتاز",
      finished: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("quizzes").doc("quiz_bad").set({
      subject: "رياضيات",
      topic: "المعادلات",
      difficulty: "impossible",
      questionTypes: ["mcq"],
      questionCount: 1,
      questions: [],
      userAnswers: [],
      score: 0,
      percentage: 0,
      levelLabel: "",
      finished: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Flashcard
  const cardRef = alice.collection("users").doc(ALICE_UID).collection("flashcards").doc("card_1");
  await assertSucceeds(
    cardRef.set({
      subject: "كيمياء",
      question: "ما هو رمز الماء الكيميائي؟",
      answer: "H2O",
      sourceTitle: "المركبات الأساسية",
      intervalDays: 1,
      easeFactor: 2.5,
      repetitions: 1,
      dueDateMillis: Date.now() + 86400000,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    cardRef.update({
      intervalDays: 6,
      easeFactor: 2.6,
      repetitions: 2,
      dueDateMillis: Date.now() + 6 * 86400000,
      updatedAt: pastDate(1000),
    })
  );

  // StudyPlan
  const planRef = alice.collection("users").doc(ALICE_UID).collection("studyPlans").doc("plan_1");
  await assertSucceeds(
    planRef.set({
      title: "خطة المراجعة الأسبوعية",
      subjects: ["رياضيات", "علوم"],
      dailyMinutes: 60,
      currentLevel: "متوسط",
      examDateText: "2027-01-15",
      tasks: [{ id: "t1", dayLabel: "اليوم 1", subject: "رياضيات", title: "مراجعة الجبر", durationMinutes: 30, completed: false }],
      completedCount: 0,
      totalCount: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Activity
  const actRef = alice.collection("users").doc(ALICE_UID).collection("activities").doc("act_1");
  await assertSucceeds(
    actRef.set({
      kind: "quiz",
      title: "اختبار المعادلات الخطية",
      subtitle: "النتيجة 100%",
      createdAt: ts,
    })
  );
  await assertFails(actRef.update({ title: "Modified" }));
  await assertFails(bob.collection("users").doc(ALICE_UID).collection("activities").get());

  // Delete user profile
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(baseProfile()));
  await assertSucceeds(alice.collection("users").doc(ALICE_UID).delete());
});

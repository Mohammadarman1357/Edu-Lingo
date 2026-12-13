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
const SUPER_ADMIN_UID = "owner_arman";
const DICT_EDITOR_UID = "editor_tariq";
const VIEWER_UID = "viewer_sana";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

async function seedAdminRoles() {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("admin_roles").doc(SUPER_ADMIN_UID).set({
      uid: SUPER_ADMIN_UID,
      email: "armanhabib1357@gmail.com",
      role: "super_admin",
      active: true,
      updatedAt: new Date(Date.now() - 1000),
    });
    await db.collection("admin_roles").doc(DICT_EDITOR_UID).set({
      uid: DICT_EDITOR_UID,
      email: "editor@edulingo.org",
      role: "dictionary_editor",
      active: true,
      updatedAt: new Date(Date.now() - 1000),
    });
    await db.collection("admin_roles").doc(VIEWER_UID).set({
      uid: VIEWER_UID,
      email: "viewer@edulingo.org",
      role: "analytics_viewer",
      active: true,
      updatedAt: new Date(Date.now() - 1000),
    });
  });
}

test("Unauthenticated user cannot read or write user profile or leaderboard", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("leaderboard").where("optedIn", "==", true).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Intruder",
      nativeLanguage: "en",
      learningLanguage: "ar",
      dailyGoalXp: 20,
      totalXp: 0,
      gems: 150,
      currentStreak: 0,
      longestStreak: 0,
      completedLessons: 0,
      leaderboardOptIn: true,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and partially update profile, lessonProgress, savedWords, and create-once rewardClaims", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Mohammad Arman",
      nativeLanguage: "bn",
      learningLanguage: "ar",
      dailyGoalXp: 20,
      totalXp: 50,
      gems: 150,
      currentStreak: 1,
      longestStreak: 1,
      completedLessons: 2,
      leaderboardOptIn: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      totalXp: 75,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field, suspension self-override, or immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      suspended: false,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Subcollection: lessonProgress
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("lessonProgress").doc("bn_ar__w1_u1_l1").set({
      courseId: "bn_ar",
      lessonId: "w1_u1_l1",
      status: "PERFECT",
      bestAccuracy: 100,
      xpEarned: 25,
      attempts: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Subcollection: idempotent rewardClaims (create-once, cannot update or delete)
  const claimRef = aliceDb.collection("users").doc(ALICE_UID).collection("rewardClaims").doc("claim_1");
  await assertSucceeds(
    claimRef.set({
      claimId: "claim_1",
      courseId: "bn_ar",
      lessonId: "w1_u1_l1",
      xpEarned: 25,
      gemsEarned: 15,
      perfect: true,
      createdAt: created,
    })
  );
  await assertFails(claimRef.update({ xpEarned: 99 }));
  await assertFails(claimRef.delete());

  // Subcollection: savedWords
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedWords").doc("peace_greeting").set({
      wordId: "peace_greeting",
      englishWord: "Peace",
      collectionName: "Favorites",
      userNote: "Core greeting root",
      masteryLevel: 2,
      difficult: false,
      createdAt: created,
      updatedAt: created,
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      nativeLanguage: "en",
      learningLanguage: "bn",
      dailyGoalXp: 20,
      totalXp: 100,
      gems: 150,
      currentStreak: 3,
      longestStreak: 3,
      completedLessons: 4,
      leaderboardOptIn: true,
      createdAt: new Date(Date.now() - 10000),
      updatedAt: new Date(Date.now() - 10000),
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ totalXp: 9999 }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("lessonProgress").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("savedWords").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("rewardClaims").get());
});

test("Leaderboard enforces optedIn filter on list queries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      weeklyXp: 120,
      totalXp: 320,
      league: "Gold",
      activeCourse: "en_ar",
      optedIn: true,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("leaderboard").where("optedIn", "==", true).get()
  );
  await assertFails(aliceDb.collection("leaderboard").get());
});

test("RBAC rejects public admin self-elevation while allowing super_admin and verified owner bootstrap", async () => {
  await seedAdminRoles();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  await assertFails(
    bobDb.collection("admin_roles").doc(BOB_UID).set({
      uid: BOB_UID,
      email: "bob@example.com",
      role: "super_admin",
      active: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Analytics viewer cannot grant roles or write dictionary
  const viewerDb = testEnv.authenticatedContext(VIEWER_UID).firestore();
  await assertFails(
    viewerDb.collection("admin_roles").doc(BOB_UID).set({
      uid: BOB_UID,
      email: "bob@example.com",
      role: "admin",
      active: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    viewerDb.collection("dictionary_entries").doc("word_1").set({
      englishWord: "River",
      status: "published",
    })
  );

  // Verified owner bootstrap succeeds ONLY for armanhabib1357@gmail.com
  const bootstrapUid = "owner_bootstrap_uid";
  const ownerBootstrapDb = testEnv.authenticatedContext(bootstrapUid, {
    email: "armanhabib1357@gmail.com",
    email_verified: true,
  }).firestore();
  await assertSucceeds(
    ownerBootstrapDb.collection("admin_roles").doc(bootstrapUid).set({
      uid: bootstrapUid,
      email: "armanhabib1357@gmail.com",
      role: "super_admin",
      active: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Dictionary entries expose only published docs to learners and allow editor writes + immutable audit logs", async () => {
  await seedAdminRoles();
  const editorDb = testEnv.authenticatedContext(DICT_EDITOR_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  await assertSucceeds(
    editorDb.collection("dictionary_entries").doc("river_noun").set({
      englishWord: "River",
      banglaWord: "নদী",
      arabicWord: "نهر",
      urduWord: "دریا",
      status: "published",
    })
  );
  await assertSucceeds(
    editorDb.collection("dictionary_entries").doc("draft_word").set({
      englishWord: "Horizon",
      status: "draft",
    })
  );

  // Published query succeeds for learner, draft fails
  await assertSucceeds(
    aliceDb.collection("dictionary_entries").where("status", "==", "published").get()
  );
  await assertFails(aliceDb.collection("dictionary_entries").doc("draft_word").get());
  await assertFails(aliceDb.collection("dictionary_entries").get());

  // Audit log creation works for editor, update/delete fail (immutable)
  const auditRef = editorDb.collection("audit_logs").doc("log_1");
  await assertSucceeds(
    auditRef.set({
      actorUid: DICT_EDITOR_UID,
      actorEmail: "editor@edulingo.org",
      action: "CREATE_DICTIONARY_ENTRY",
      targetCollection: "dictionary_entries",
      targetId: "river_noun",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(auditRef.update({ action: "TAMPERED" }));
  await assertFails(auditRef.delete());
});

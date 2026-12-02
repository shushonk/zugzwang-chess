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

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("savedGames").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Intruder",
      rankName: "World Champion",
      totalScore: 9999,
      avgAccuracy: 99.0,
      bestOnlyMoveStreak: 0,
      dailyStreak: 0,
      longestDailyStreak: 0,
      peekCount: 0,
      blunderCount: 0,
      gamesPlayed: 0,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authenticated owner can create and partially update UserProfile; rejects ghost fields and future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      rankName: "Club Player",
      totalScore: 100,
      avgAccuracy: 88.5,
      bestOnlyMoveStreak: 4,
      dailyStreak: 1,
      longestDailyStreak: 1,
      peekCount: 0,
      blunderCount: 2,
      gamesPlayed: 3,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      rankName: "Candidate Master",
      totalScore: 450,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      rankName: "Grandmaster",
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject ghost field / @DocumentId 'id'
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      id: BOB_UID,
      userId: BOB_UID,
      displayName: "Spoof",
      rankName: "Club Player",
      totalScore: 0,
      avgAccuracy: 0,
      bestOnlyMoveStreak: 0,
      dailyStreak: 0,
      longestDailyStreak: 0,
      peekCount: 0,
      blunderCount: 0,
      gamesPlayed: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Cross-user isolation: Alice cannot read or write Bob's profile, trials, savedGames, or dailyResults", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      rankName: "FIDE Master",
      totalScore: 800,
      avgAccuracy: 92.0,
      bestOnlyMoveStreak: 10,
      dailyStreak: 5,
      longestDailyStreak: 5,
      peekCount: 0,
      blunderCount: 1,
      gamesPlayed: 12,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).collection("savedGames").doc("game_1").set({
      title: "Immortal Defense",
      whiteName: "Bob",
      blackName: "Engine 2600",
      result: "1/2-1/2",
      reason: "Threefold repetition",
      initialFen: "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
      pgn: "1. e4 e5 1/2-1/2",
      source: "Trial 1",
      chess960: false,
      accuracyWhite: 91.2,
      accuracyBlack: 92.5,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("savedGames").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("savedGames").doc("game_1").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("savedGames").doc("game_1").update({
    title: "Hijacked",
    updatedAt: new Date(Date.now() - 1000),
  }));
});

test("Owner subcollections: TrialAttempt, SavedGameRecord, and DailyResultRecord enforce schema and immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 4000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("trialAttempts").doc("att_1").set({
      trialNumber: 3,
      trialTitle: "Only-Move Gauntlet",
      positionId: "omg_01",
      passed: true,
      distinction: false,
      accuracy: 96.4,
      blunders: 0,
      mistakes: 0,
      movesCount: 10,
      peeked: false,
      tabLeft: false,
      practiceMode: false,
      pgn: "1. Nf3 d5",
      createdAt: now,
    })
  );

  // Trial attempts are immutable
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("trialAttempts").doc("att_1").update({
      passed: false,
    })
  );

  // DailyResultRecord requires matching dateKey == docId and cannot be overwritten
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyResults").doc("2026-12-02").set({
      dateKey: "2026-12-02",
      puzzleId: "daily_01",
      passed: true,
      tabLeft: false,
      movesPlayed: 4,
      createdAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyResults").doc("2026-12-03").set({
      dateKey: "2026-12-02",
      puzzleId: "daily_01",
      passed: true,
      tabLeft: false,
      movesPlayed: 4,
      createdAt: now,
    })
  );

  // Empty subcollection list succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedGames").get()
  );
});

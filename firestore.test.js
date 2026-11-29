const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_k53_123";
const BOB_UID = "bob_k53_456";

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

test("Unauthenticated user cannot read or write profile, testAttempts, or signMastery", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("testAttempts").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("signMastery").get());

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").set({
      userId: ALICE_UID,
      selectedCode: "CODE_2",
      displayName: "Alice",
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("UserProfile: owner can create, read, and partially update; cross-user and ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  const profileRef = aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("main");
  await assertSucceeds(
    profileRef.set({
      userId: ALICE_UID,
      selectedCode: "CODE_2",
      displayName: "Thabo M",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update on allowed mutable fields succeeds
  await assertSucceeds(
    profileRef.update({
      selectedCode: "CODE_3",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / invalid enum
  await assertFails(
    profileRef.update({
      selectedCode: "CODE_99",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user access
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").update({
      selectedCode: "CODE_1",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("TestAttempt: Kotlin-aligned create and list query succeed; @DocumentId 'id', out-of-range, and update fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 3000);

  const attemptRef = aliceDb.collection("users").doc(ALICE_UID).collection("testAttempts").doc("attempt_001");
  await assertSucceeds(
    attemptRef.set({
      userId: ALICE_UID,
      vehicleCode: "CODE_2",
      mode: "MOCK_EXAM_68",
      sectionFilter: "ALL",
      rulesCorrect: 25,
      rulesTotal: 30,
      signsCorrect: 26,
      signsTotal: 30,
      controlsCorrect: 7,
      controlsTotal: 8,
      totalCorrect: 58,
      totalQuestions: 68,
      passed: true,
      durationSeconds: 1240,
      createdAt: past,
      updatedAt: past,
    })
  );

  // List query matching Kotlin repository
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("testAttempts").orderBy("createdAt", "desc").get()
  );

  // Reject @DocumentId 'id' leakage
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("testAttempts").doc("attempt_002").set({
      id: "attempt_002",
      userId: ALICE_UID,
      vehicleCode: "CODE_2",
      mode: "QUICK_QUIZ",
      sectionFilter: "SIGNS",
      rulesCorrect: 0,
      rulesTotal: 0,
      signsCorrect: 12,
      signsTotal: 15,
      controlsCorrect: 0,
      controlsTotal: 0,
      totalCorrect: 12,
      totalQuestions: 15,
      passed: true,
      durationSeconds: 180,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("testAttempts").doc("attempt_003").set({
      userId: ALICE_UID,
      vehicleCode: "CODE_1",
      mode: "QUICK_QUIZ",
      sectionFilter: "CONTROLS",
      rulesCorrect: 0,
      rulesTotal: 0,
      signsCorrect: 0,
      signsTotal: 0,
      controlsCorrect: 6,
      controlsTotal: 8,
      totalCorrect: 6,
      totalQuestions: 8,
      passed: true,
      durationSeconds: 90,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: past,
    })
  );

  // Reject attempt mutation (immutable) and cross-user list
  await assertFails(attemptRef.update({ passed: false, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("testAttempts").get());
});

test("SignMastery: owner create, partial update, and list succeed; invalid category and cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  const signRef = aliceDb.collection("users").doc(ALICE_UID).collection("signMastery").doc("r1_stop");
  await assertSucceeds(
    signRef.set({
      userId: ALICE_UID,
      signId: "r1_stop",
      category: "REGULATORY",
      status: "LEARNING",
      reviewCount: 1,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    signRef.update({
      status: "MASTERED",
      reviewCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("signMastery").get()
  );

  // Reject category tampering on update
  await assertFails(
    signRef.update({
      category: "WARNING",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject cross-user write
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("signMastery").doc("r1_stop").update({
      status: "LEARNING",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("DrivingBooking: owner create, list query, and cancel update succeed; forged status, bad date, and cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const created = new Date(Date.now() - 4000);

  const bookingRef = aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("booking_001");
  await assertSucceeds(
    bookingRef.set({
      userId: ALICE_UID,
      learnerName: "Thabo Mokoena",
      phoneNumber: "0793010675",
      vehicleCode: "CODE_2",
      bookingType: "YARD_PRACTICE",
      transmission: "MANUAL",
      preferredDate: "2026-12-05",
      timeSlot: "08:00 - 09:30",
      pickupSuburb: "Soweto",
      notes: "Focus on alley docking",
      status: "REQUESTED",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List query matching Kotlin repository
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").orderBy("createdAt", "desc").get()
  );

  // Owner can cancel their booking
  await assertSucceeds(
    bookingRef.update({
      status: "CANCELLED",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject creating a booking pre-marked CONFIRMED
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("booking_002").set({
      userId: ALICE_UID,
      learnerName: "Thabo Mokoena",
      phoneNumber: "0793010675",
      vehicleCode: "CODE_2",
      bookingType: "ROAD_DRIVING",
      transmission: "MANUAL",
      preferredDate: "2026-12-06",
      timeSlot: "10:00 - 11:30",
      pickupSuburb: "Soweto",
      notes: "",
      status: "CONFIRMED",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject invalid date format
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("bookings").doc("booking_003").set({
      userId: ALICE_UID,
      learnerName: "Thabo Mokoena",
      phoneNumber: "0793010675",
      vehicleCode: "CODE_2",
      bookingType: "ROAD_DRIVING",
      transmission: "MANUAL",
      preferredDate: "05/12/2026",
      timeSlot: "10:00 - 11:30",
      pickupSuburb: "Soweto",
      notes: "",
      status: "REQUESTED",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Reject unauthenticated and cross-user access
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("bookings").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookings").doc("booking_001").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("bookings").doc("booking_001").delete()
  );
});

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

function validProfilePayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    displayName: "Engnr Fannyuy",
    email: "engnfannyuy@gmail.com",
    defaultAccentId: "nigerian",
    defaultVoiceId: "aisha",
    autoPlay: true,
    saveHistory: true,
    notificationsEnabled: false,
    language: "English",
    proUnlocked: false,
    createdAt: now,
    updatedAt: now,
  };
}

function validGenerationPayload(uid, now = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    text: "Hello! Welcome to Accent Voice Generator.",
    voiceId: "aisha",
    voiceName: "Aisha",
    accentId: "nigerian",
    accentName: "Nigerian Accent",
    durationSeconds: 8,
    favorite: false,
    audioFilePath: "/data/user/0/app/cache/gen_1.wav",
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot read or write user profiles or generations", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("generations").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("generations")
      .doc("gen_1")
      .set(validGenerationPayload(ALICE_UID))
  );
});

test("Owner can create and partially update own UserProfile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(profileRef.get());

  await assertSucceeds(
    profileRef.update({
      defaultAccentId: "british",
      autoPlay: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject ghost field
  await assertFails(
    profileRef.update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Cross-user access to profiles and generations is denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("generations")
      .doc("bob_gen_1")
      .set(validGenerationPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({
      displayName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("generations").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("generations")
      .doc("bob_gen_1")
      .delete()
  );
});

test("Owner can create, list, toggle favorite, and delete VoiceGeneration; invalid payloads rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const gensCol = aliceDb.collection("users").doc(ALICE_UID).collection("generations");

  // List on empty subcollection succeeds
  await assertSucceeds(gensCol.get());

  await assertSucceeds(gensCol.doc("gen_1").set(validGenerationPayload(ALICE_UID)));

  // Optional audioFilePath omitted succeeds
  const withoutPath = validGenerationPayload(ALICE_UID);
  delete withoutPath.audioFilePath;
  await assertSucceeds(gensCol.doc("gen_2").set(withoutPath));

  // Ordered query matching Kotlin repository succeeds
  await assertSucceeds(gensCol.orderBy("createdAt", "desc").get());

  // Partial update of favorite succeeds
  await assertSucceeds(
    gensCol.doc("gen_1").update({
      favorite: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId "id" field in payload
  const withId = validGenerationPayload(ALICE_UID);
  withId.id = "gen_3";
  await assertFails(gensCol.doc("gen_3").set(withId));

  // Reject future timestamp
  await assertFails(
    gensCol
      .doc("gen_4")
      .set(validGenerationPayload(ALICE_UID, new Date(Date.now() + 60000)))
  );

  // Reject oversized text > 1000 chars
  const oversized = validGenerationPayload(ALICE_UID);
  oversized.text = "a".repeat(1001);
  await assertFails(gensCol.doc("gen_5").set(oversized));

  // Owner can delete
  await assertSucceeds(gensCol.doc("gen_1").delete());
});

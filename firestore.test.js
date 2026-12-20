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

function validUserConfig(uid, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    activeTemplateId: "obsidian_studio",
    activeFontId: "small_caps",
    keyCornerRadius: 10,
    showBorders: true,
    showNumberRow: false,
    hapticsEnabled: true,
    soundEnabled: false,
    keyHeightScale: 100,
    displayName: "Alice",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validCustomTemplate(uid, ts = new Date(Date.now() - 2000)) {
  return {
    userId: uid,
    name: "Rose Quartz",
    category: "Custom",
    bgColorHex: "#1E1926",
    keyColorHex: "#2F263B",
    specialKeyColorHex: "#433452",
    textColorHex: "#F8EFFA",
    accentColorHex: "#FF7BA9",
    borderColorHex: "#4D3B5E",
    cornerRadiusDp: 12,
    borderEnabled: true,
    fontStyleId: "small_caps",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write user data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validUserConfig(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("custom_templates").get()
  );
});

test("Owner can create, partially update, and read their keyboard config", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserConfig(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeTemplateId: "sakura_mist",
      activeFontId: "superscript",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Reject immutable createdAt tamper
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Reject out-of-range keyCornerRadius
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      keyCornerRadius: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can CRUD custom templates; ghost fields and cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("custom_templates")
      .doc("tpl_1")
      .set(validCustomTemplate(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("custom_templates").get()
  );
  // Cross-user read & write denied
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("custom_templates")
      .doc("tpl_1")
      .get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("custom_templates").get()
  );
  // Extra @DocumentId "id" field denied
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("custom_templates")
      .doc("tpl_2")
      .set({ ...validCustomTemplate(ALICE_UID), id: "tpl_2" })
  );
  // Invalid hex color denied
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("custom_templates")
      .doc("tpl_3")
      .set({ ...validCustomTemplate(ALICE_UID), bgColorHex: "not-a-color" })
  );
  // Future timestamp denied
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("custom_templates")
      .doc("tpl_4")
      .set(validCustomTemplate(ALICE_UID, new Date(Date.now() + 120000)))
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("custom_templates")
      .doc("tpl_1")
      .delete()
  );
});

test("Favorites and saved snippets enforce ownership and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("favorites")
      .doc("aurora_silk")
      .set({
        userId: ALICE_UID,
        templateId: "aurora_silk",
        createdAt: now,
        updatedAt: now,
      })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("favorites")
      .doc("aurora_silk")
      .set({
        userId: ALICE_UID,
        templateId: "mismatch_id",
        createdAt: now,
        updatedAt: now,
      })
  );
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_snippets")
      .doc("snip_1")
      .set({
        userId: ALICE_UID,
        text: "ʰᵉˡˡᵒ ʷᵒʳˡᵈ ♡",
        fontId: "superscript",
        createdAt: now,
        updatedAt: now,
      })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("saved_snippets")
      .doc("snip_1")
      .get()
  );
});

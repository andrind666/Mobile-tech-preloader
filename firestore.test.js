const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_tech_123";
const BOB_UID = "bob_tech_456";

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

test("Unauthenticated users cannot read or write any user subcollection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("analyses").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("analyses")
      .doc("a1")
      .set({
        userId: ALICE_UID,
        fileName: "preloader.bin",
        fileType: "PRELOADER_BIN",
        fileSizeBytes: 245760,
        sha256Checksum: "abc123",
        parserStatus: "METADATA_INSPECTED",
        compatibilityStatus: "INSUFFICIENT_DATA",
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("Owner can create, list, partially update, and delete analysis records", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("analyses")
    .doc("analysis_01");

  await assertSucceeds(
    ref.set({
      userId: ALICE_UID,
      fileName: "preloader_mt6765.bin",
      fileType: "PRELOADER_BIN",
      fileSizeBytes: 262144,
      sha256Checksum:
        "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
      mimeType: "application/octet-stream",
      headerHexPreview: "4D 4D 4D 01 38 00",
      detectedSignature: "MTK MMM header present (parser pending)",
      parserStatus: "METADATA_INSPECTED",
      compatibilityStatus: "INSUFFICIENT_DATA",
      notes: "Imported on bench #2",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("analyses").get()
  );

  await assertSucceeds(
    ref.update({
      notes: "Updated bench inspection note",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cannot mutate immutable createdAt
  await assertFails(
    ref.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cannot inject extra ghost field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("analyses")
      .doc("analysis_02")
      .set({
        id: "analysis_02",
        userId: ALICE_UID,
        fileName: "scatter.txt",
        fileType: "SCATTER_TXT",
        fileSizeBytes: 12000,
        sha256Checksum: "deadbeef",
        parserStatus: "METADATA_INSPECTED",
        compatibilityStatus: "INSUFFICIENT_DATA",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Cannot write future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("analyses")
      .doc("analysis_03")
      .set({
        userId: ALICE_UID,
        fileName: "fw.zip",
        fileType: "FIRMWARE_ZIP",
        fileSizeBytes: 12000,
        sha256Checksum: "deadbeef",
        parserStatus: "METADATA_INSPECTED",
        compatibilityStatus: "INSUFFICIENT_DATA",
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );

  await assertSucceeds(ref.delete());
});

test("Cross-user access is strictly denied across analyses, bookmarks, and notes", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("analyses")
      .doc("bob_a1")
      .set({
        userId: BOB_UID,
        fileName: "bob.bin",
        fileType: "PRELOADER_BIN",
        fileSizeBytes: 100,
        sha256Checksum: "1111",
        parserStatus: "METADATA_INSPECTED",
        compatibilityStatus: "INSUFFICIENT_DATA",
        createdAt: now,
        updatedAt: now,
      });
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("bookmarks")
      .doc("ds_1")
      .set({
        userId: BOB_UID,
        datasheetId: "ds_1",
        partNumber: "KMRX1000BM-B614",
        category: "EMMC",
        createdAt: now,
        updatedAt: now,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("analyses")
      .doc("bob_a1")
      .get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("analyses").get()
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(BOB_UID)
      .collection("bookmarks")
      .doc("ds_1")
      .delete()
  );
});

test("Owner can manage datasheet bookmarks and compatibility notes with valid schema", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 3000);

  const bmRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("bookmarks")
    .doc("ds_kmrx");
  await assertSucceeds(
    bmRef.set({
      userId: ALICE_UID,
      datasheetId: "ds_kmrx",
      partNumber: "KMRX1000BM-B614",
      category: "EMMC",
      note: "Check BGA221 pinout",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bmRef.update({
      note: "Verified VCC/VCCQ rails",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  const noteRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("compatibility_notes")
    .doc("note_1");
  await assertSucceeds(
    noteRef.set({
      userId: ALICE_UID,
      recordId: "comp_001",
      targetIcPart: "KMDP6001DA-B425",
      deviceModel: "Redmi 9",
      status: "VERIFIED_COMPATIBLE",
      evidenceSummary: "Booted cleanly after RPMB clean & EMI check.",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invalid compatibility status enum rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("compatibility_notes")
      .doc("note_bad")
      .set({
        userId: ALICE_UID,
        recordId: "comp_001",
        targetIcPart: "KMDP6001DA-B425",
        status: "PROBABLY_FINE",
        evidenceSummary: "Guessed",
        createdAt: now,
        updatedAt: now,
      })
  );
});

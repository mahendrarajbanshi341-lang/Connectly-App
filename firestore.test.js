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
const CHARLIE_UID = "charlie_789";

const ALICE_FID = "CONN-ALICE1";
const BOB_FID = "CONN-BOB456";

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

test("Unauthenticated users are denied across all Connectly collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("friend_directory").doc(ALICE_FID).get());
  await assertFails(unauthDb.collection("friend_requests").where("participantUids", "array-contains", ALICE_UID).get());
  await assertFails(unauthDb.collection("conversations").where("participantUids", "array-contains", ALICE_UID).get());
});

test("User private profile & friend directory creation and PII isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      uid: ALICE_UID,
      displayName: "Alice",
      friendId: ALICE_FID,
      inviteCode: "ALICE1",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("friend_directory").doc(ALICE_FID).set({
      uid: ALICE_UID,
      friendId: ALICE_FID,
      displayName: "Alice",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read Alice's private user document
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Bob can look up Alice by exact Friend ID, but cannot list/scrape directory
  await assertSucceeds(bobDb.collection("friend_directory").doc(ALICE_FID).get());
  await assertFails(bobDb.collection("friend_directory").get());

  // Shadow field / ghost field is rejected
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      uid: BOB_UID,
      displayName: "Bob",
      friendId: BOB_FID,
      inviteCode: "BOB456",
      isVerified: true,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Friend request lifecycle and atomic conversation creation for accepted friends only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const pairId = `${ALICE_UID}_${BOB_UID}`;

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("friend_directory").doc(BOB_FID).set({
      uid: BOB_UID,
      friendId: BOB_FID,
      displayName: "Bob",
      createdAt: now,
      updatedAt: now,
    });
  });

  // Alice sends a valid friend request to Bob
  await assertSucceeds(
    aliceDb.collection("friend_requests").doc(pairId).set({
      fromUid: ALICE_UID,
      fromName: "Alice",
      fromFriendId: ALICE_FID,
      toUid: BOB_UID,
      toName: "Bob",
      toFriendId: BOB_FID,
      participantUids: [ALICE_UID, BOB_UID],
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice cannot self-accept her own outgoing request
  await assertFails(
    aliceDb.collection("friend_requests").doc(pairId).update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Charlie cannot read or create conversation without accepted friendship
  await assertFails(
    charlieDb.collection("friend_requests").doc(pairId).get()
  );
  await assertFails(
    aliceDb.collection("conversations").doc(pairId).set({
      participantUids: [ALICE_UID, BOB_UID],
      participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      participantFriendIds: { [ALICE_UID]: ALICE_FID, [BOB_UID]: BOB_FID },
      participantAvatars: { [ALICE_UID]: "", [BOB_UID]: "" },
      friendRequestId: pairId,
      lastMessageText: "Bypassing acceptance",
      lastMessageSenderUid: ALICE_UID,
      lastMessageAt: now,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob atomically accepts friend request and creates private conversation
  const batch = bobDb.batch();
  batch.update(bobDb.collection("friend_requests").doc(pairId), {
    status: "accepted",
    updatedAt: new Date(Date.now() - 1000),
  });
  batch.set(bobDb.collection("conversations").doc(pairId), {
    participantUids: [ALICE_UID, BOB_UID],
    participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
    participantFriendIds: { [ALICE_UID]: ALICE_FID, [BOB_UID]: BOB_FID },
    participantAvatars: { [ALICE_UID]: "", [BOB_UID]: "" },
    friendRequestId: pairId,
    lastMessageText: "You are now connected! Say hello.",
    lastMessageSenderUid: BOB_UID,
    lastMessageAt: new Date(Date.now() - 1000),
    createdAt: new Date(Date.now() - 1000),
    updatedAt: new Date(Date.now() - 1000),
  });
  await assertSucceeds(batch.commit());

  // Terminal state lock: Bob cannot mutate an accepted request back to rejected
  await assertFails(
    bobDb.collection("friend_requests").doc(pairId).update({
      status: "rejected",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Filtered participant queries succeed; unfiltered list fails
  await assertSucceeds(
    aliceDb.collection("friend_requests").where("participantUids", "array-contains", ALICE_UID).get()
  );
  await assertSucceeds(
    aliceDb.collection("conversations").where("participantUids", "array-contains", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("conversations").get());

  // Charlie cannot read Alice & Bob's conversation
  await assertFails(charlieDb.collection("conversations").doc(pairId).get());
});

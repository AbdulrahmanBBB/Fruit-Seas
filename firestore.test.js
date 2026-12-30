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

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Captain Luffy",
    faction: "PIRATE",
    level: 1,
    xp: 0,
    beli: 2500,
    bounty: 1000,
    statPoints: 3,
    meleeStat: 1,
    defenseStat: 1,
    swordStat: 1,
    fruitStat: 1,
    equippedFruitId: "",
    equippedSwordId: "cutlass",
    activeFightingStyle: "combat",
    ownedFruitIds: [],
    ownedSwordIds: ["cutlass"],
    fruitMastery: {},
    swordMastery: { cutlass: 1 },
    currentIslandId: "starter_isle",
    activeQuestId: "",
    activeQuestProgress: 0,
    enemiesDefeated: 0,
    bossesDefeated: 0,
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

test("Unauthenticated user cannot read or write players or rolls", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("players").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("players").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauthDb.collection("players").doc(ALICE_UID).collection("rolls").get());
});

test("Owner can create, read, and partially update player profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("players").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).update({
      level: 5,
      beli: 6500,
      bounty: 12000,
      equippedFruitId: "blaze",
      ownedFruitIds: ["blaze"],
      fruitMastery: { blaze: 12 },
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Cross-user access and listing players collection are denied", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 10000);
  await assertSucceeds(bobDb.collection("players").doc(BOB_UID).set(validProfile(BOB_UID, ts)));

  await assertFails(aliceDb.collection("players").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("players").doc(BOB_UID).update({ beli: 999999, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("players").get());
});

test("Shadow fields, immutable mutations, future timestamps, and out-of-range values fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).set(validProfile(ALICE_UID, created))
  );

  // Shadow ghost field
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Immutable createdAt change
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Future timestamp
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );
  // Invalid faction enum
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      faction: "EMPEROR",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // DocumentId key injected on create
  await assertFails(
    aliceDb.collection("players").doc("bob_spoof").set({
      ...validProfile("bob_spoof", created),
      id: "bob_spoof",
    })
  );
});

test("Owner can create and list rolls subcollection; updates and cross-user reads fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  // Empty list query matches repository behavior
  await assertSucceeds(aliceDb.collection("players").doc(ALICE_UID).collection("rolls").get());

  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).collection("rolls").doc("roll_1").set({
      fruitId: "photon",
      rarity: "LEGENDARY",
      costBeli: 15000,
      createdAt: ts,
    })
  );

  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).collection("rolls").orderBy("createdAt", "desc").limit(20).get()
  );

  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).collection("rolls").doc("roll_1").update({
      rarity: "MYTHICAL",
    })
  );

  await assertFails(bobDb.collection("players").doc(ALICE_UID).collection("rolls").get());
});

test("Full extended account progression (race, fragments, shards, awakened fruits, guns, styles) saves and rejects invalid enums", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ts = new Date(Date.now() - 8000);
  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).set({
      ...validProfile(ALICE_UID, ts),
      fragments: 1200,
      shards: 14,
      auraStage: 3,
      auraXp: 240,
      instinctXp: 18,
      race: "SHARK",
      awakenedFruitIds: ["blaze", "venom"],
      fruitShardUpgrades: { venom: 2 },
      venomForm: 1,
      equippedGunId: "soul_guitar",
      ownedGunIds: ["flintlock", "soul_guitar"],
      gunMastery: { flintlock: 5, soul_guitar: 22 },
      ownedStyleIds: ["combat", "godhuman"],
    })
  );

  // Valid update to extended progression
  await assertSucceeds(
    aliceDb.collection("players").doc(ALICE_UID).update({
      race: "CYBORG",
      fragments: 1500,
      shards: 20,
      venomForm: 0,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid race enum fails
  await assertFails(
    aliceDb.collection("players").doc(ALICE_UID).update({
      race: "DRAGON_RACE",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

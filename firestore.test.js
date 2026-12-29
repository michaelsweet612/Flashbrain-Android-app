const test = require('node:test');
const fs = require('node:fs');
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} = require('@firebase/rules-unit-testing');

const PROJECT_ID = 'gen-lang-client-0987761362';
const DATABASE_ID = 'ai-studio-android-skibidit-b9603307-5439-4b05-8632-0e8d27c23950';

let testEnv;

function buildValidProfile(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    displayName: 'CaptainFlush',
    motto: 'Two-ply or bust',
    avatarId: 'crown',
    level: 4,
    totalXp: 520,
    lifetimeFlushes: 18420,
    bestToiletIq: 128,
    listedOnBoard: true,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

test.before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host: '127.0.0.1',
      port: 8085,
      rules: fs.readFileSync('firestore.rules', 'utf8'),
    },
  });
});

test.afterEach(async () => {
  await testEnv.clearFirestore();
});

test.after(async () => {
  await testEnv.cleanup();
});

test('1. Unauthenticated users cannot read or write leaderboard profiles', async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
  await assertFails(unauthDb.collection('leaderboard').doc('alice').get());
  await assertFails(
    unauthDb.collection('leaderboard').where('listedOnBoard', '==', true).get()
  );
  await assertFails(
    unauthDb.collection('leaderboard').doc('alice').set(buildValidProfile('alice'))
  );
});

test('2. Owner can create, read, partially update, and delete their own leaderboard profile', async () => {
  const aliceDb = testEnv.authenticatedContext('alice').firestore(DATABASE_ID);
  const docRef = aliceDb.collection('leaderboard').doc('alice');

  await assertSucceeds(docRef.set(buildValidProfile('alice')));
  await assertSucceeds(docRef.get());
  await assertSucceeds(
    docRef.update({
      displayName: 'SirPlunger',
      level: 6,
      totalXp: 1250,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(docRef.delete());
});

test('3. Cross-user writes and hidden-profile reads are rejected', async () => {
  const aliceDb = testEnv.authenticatedContext('alice').firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext('bob').firestore(DATABASE_ID);

  await assertSucceeds(
    aliceDb.collection('leaderboard').doc('alice').set(
      buildValidProfile('alice', { listedOnBoard: false })
    )
  );

  // Bob cannot write Alice's document
  await assertFails(
    bobDb.collection('leaderboard').doc('alice').update({ displayName: 'Hacked' })
  );
  await assertFails(
    bobDb.collection('leaderboard').doc('alice').delete()
  );
  // Bob cannot read Alice's private (unlisted) profile
  await assertFails(bobDb.collection('leaderboard').doc('alice').get());
  // Alice CAN read her own unlisted profile
  await assertSucceeds(aliceDb.collection('leaderboard').doc('alice').get());
});

test('4. Query Trust: filtered listedOnBoard list succeeds while unfiltered list fails', async () => {
  const aliceDb = testEnv.authenticatedContext('alice').firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext('bob').firestore(DATABASE_ID);

  await assertSucceeds(
    aliceDb.collection('leaderboard').doc('alice').set(
      buildValidProfile('alice', { listedOnBoard: true })
    )
  );

  // Filtered query matching rule succeeds
  await assertSucceeds(
    bobDb.collection('leaderboard').where('listedOnBoard', '==', true).limit(100).get()
  );
  // Unfiltered collection scan fails
  await assertFails(bobDb.collection('leaderboard').get());
});

test('5. Schema validation rejects ghost fields, id field, future timestamps, and immutable createdAt edits', async () => {
  const aliceDb = testEnv.authenticatedContext('alice').firestore(DATABASE_ID);
  const docRef = aliceDb.collection('leaderboard').doc('alice');

  // Ghost field rejected
  await assertFails(
    docRef.set(buildValidProfile('alice', { email: 'alice@example.com' }))
  );
  // Redundant id field rejected
  await assertFails(
    docRef.set(buildValidProfile('alice', { id: 'alice' }))
  );
  // Future timestamp rejected
  await assertFails(
    docRef.set(buildValidProfile('alice', { updatedAt: new Date(Date.now() + 600000) }))
  );
  // Too-short displayName rejected
  await assertFails(
    docRef.set(buildValidProfile('alice', { displayName: 'A' }))
  );

  // Create valid doc then attempt to mutate createdAt or userId
  await assertSucceeds(docRef.set(buildValidProfile('alice')));
  await assertFails(
    docRef.update({ createdAt: new Date(Date.now() - 1000) })
  );
  await assertFails(
    docRef.update({ userId: 'bob' })
  );
});

import { describe, it, before, after, afterEach } from 'node:test';
import { readFileSync } from 'node:fs';
import {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails,
} from '@firebase/rules-unit-testing';
import {
  doc,
  getDoc,
  setDoc,
  deleteDoc,
  serverTimestamp,
} from 'firebase/firestore';

const PROJECT_ID = 'divya-kathalu-rules-test';
let testEnv;

describe('Divya Kathalu Firestore Security Rules', () => {
  before(async () => {
    const rules = readFileSync('./firestore.rules', 'utf8');
    testEnv = await initializeTestEnvironment({
      projectId: PROJECT_ID,
      firestore: {
        rules,
        host: '127.0.0.1',
        port: 8085,
      },
    });
  });

  afterEach(async () => {
    await testEnv.clearFirestore();
  });

  after(async () => {
    await testEnv.cleanup();
  });

  it('denies unauthenticated access to ai_chats and user profiles', async () => {
    const unauthDb = testEnv.unauthenticatedContext().firestore();
    await assertFails(getDoc(doc(unauthDb, 'users/alice')));
    await assertFails(getDoc(doc(unauthDb, 'users/alice/ai_chats/msg1')));
  });

  it('allows owner to create, read, and delete their own ai_chats messages', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore();
    const ref = doc(aliceDb, 'users/alice/ai_chats/msg_1');
    await assertSucceeds(
      setDoc(ref, {
        userId: 'alice',
        role: 'user',
        text: 'శ్రీరాముడు ఎవరు?',
        languageCode: 'te',
        createdAt: serverTimestamp(),
      })
    );
    await assertSucceeds(getDoc(ref));
    await assertSucceeds(deleteDoc(ref));
  });

  it('blocks cross-user read/write and invalid role/payload in ai_chats', async () => {
    const aliceDb = testEnv.authenticatedContext('alice').firestore();
    const bobDb = testEnv.authenticatedContext('bob').firestore();
    const ref = doc(aliceDb, 'users/alice/ai_chats/msg_2');

    await assertSucceeds(
      setDoc(ref, {
        userId: 'alice',
        role: 'model',
        text: 'Sri Rama is the seventh avatar of Lord Vishnu.',
        languageCode: 'en',
        createdAt: serverTimestamp(),
      })
    );

    // Bob cannot read or delete Alice's chat messages
    await assertFails(getDoc(doc(bobDb, 'users/alice/ai_chats/msg_2')));
    await assertFails(deleteDoc(doc(bobDb, 'users/alice/ai_chats/msg_2')));

    // Owner cannot inject invalid role or extra fields
    await assertFails(
      setDoc(doc(aliceDb, 'users/alice/ai_chats/msg_bad'), {
        userId: 'alice',
        role: 'admin',
        text: 'invalid role',
        languageCode: 'en',
        createdAt: serverTimestamp(),
      })
    );
  });
});

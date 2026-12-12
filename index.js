const { onCall, HttpsError } = require('firebase-functions/v2/https');
const { initializeApp } = require('firebase-admin/app');
const { getFirestore, FieldValue } = require('firebase-admin/firestore');

initializeApp();
const db = getFirestore();

// Starter credits are fictional demo points. This endpoint cannot handle money.
exports.createDemoProfile = onCall(async (request) => {
  if (!request.auth) throw new HttpsError('unauthenticated', 'Sign in first.');
  const uid = request.auth.uid;
  const ref = db.collection('users').doc(uid);
  await db.runTransaction(async (tx) => {
    const snap = await tx.get(ref);
    if (!snap.exists) {
      tx.set(ref, {
        displayName: request.auth.token.name || 'FRG Player',
        demoCredits: 1000,
        createdAt: FieldValue.serverTimestamp()
      });
      tx.set(ref.collection('transactions').doc(), {
        type: 'WELCOME_DEMO_CREDITS',
        amount: 1000,
        createdAt: FieldValue.serverTimestamp()
      });
    }
  });
  return { ok: true };
});

// Sample non-wagering game action: no stake, purchase, cash prize or redemption.
exports.playDemoRound = onCall(async (request) => {
  if (!request.auth) throw new HttpsError('unauthenticated', 'Sign in first.');
  const uid = request.auth.uid;
  const award = Math.floor(Math.random() * 91) + 10;
  const userRef = db.collection('users').doc(uid);
  await db.runTransaction(async (tx) => {
    const snap = await tx.get(userRef);
    if (!snap.exists) throw new HttpsError('failed-precondition', 'Create demo profile first.');
    tx.update(userRef, { demoCredits: (snap.data().demoCredits || 0) + award });
    tx.set(userRef.collection('transactions').doc(), {
      type: 'DEMO_GAME_AWARD',
      amount: award,
      createdAt: FieldValue.serverTimestamp()
    });
  });
  return { awardedDemoCredits: award };
});

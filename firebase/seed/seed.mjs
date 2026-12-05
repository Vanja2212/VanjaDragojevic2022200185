// Upisuje primer podataka u Firestore EMULATOR i pravi test korisnika u Auth emulatoru.
// Pokretanje: FIRESTORE_EMULATOR_HOST=localhost:8080 FIREBASE_AUTH_EMULATOR_HOST=localhost:9099 npm run seed
import { initializeApp } from 'firebase-admin/app';
import { getFirestore } from 'firebase-admin/firestore';
import { getAuth } from 'firebase-admin/auth';
import { category, sections, songs } from './data.mjs';

if (!process.env.FIRESTORE_EMULATOR_HOST) {
  console.error('FIRESTORE_EMULATOR_HOST nije podesen - odbijam da pisem u pravu bazu.');
  process.exit(1);
}

const app = initializeApp({ projectId: process.env.GCLOUD_PROJECT ?? 'demo-vanja' });
const db = getFirestore(app);

const batch = db.batch();
for (const [id, data] of Object.entries(songs)) batch.set(db.collection('songs').doc(id), data);
for (const [id, data] of Object.entries(category)) batch.set(db.collection('category').doc(id), data);
for (const [id, data] of Object.entries(sections)) batch.set(db.collection('sections').doc(id), data);
await batch.commit();

try {
  await getAuth(app).createUser({ email: 'test@example.com', password: 'test1234' });
} catch (e) {
  if (e.code !== 'auth/email-already-exists') throw e;
}

console.log('Seed gotov: songs, category, sections + korisnik test@example.com / test1234');

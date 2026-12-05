import { after, before, beforeEach, describe, it } from 'node:test';
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import { dirname, join } from 'node:path';
import {
  assertFails,
  assertSucceeds,
  initializeTestEnvironment,
} from '@firebase/rules-unit-testing';
import { doc, getDoc, getDocs, collection, setDoc, deleteDoc, updateDoc, increment } from 'firebase/firestore';

const here = dirname(fileURLToPath(import.meta.url));
const [host, port] = (process.env.FIRESTORE_EMULATOR_HOST ?? 'localhost:8080').split(':');

let env;

before(async () => {
  env = await initializeTestEnvironment({
    projectId: 'demo-vanja-rules',
    firestore: { host, port: Number(port), rules: readFileSync(join(here, '../firestore.rules'), 'utf8') },
  });
});

after(async () => {
  await env.cleanup();
});

beforeEach(async () => {
  await env.clearFirestore();
  await env.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await setDoc(doc(db, 'songs/s1'), { id: 's1', title: 'T', subtitle: 'S', url: 'u', coverUrl: 'c', count: 5 });
    await setDoc(doc(db, 'songs/nocount'), { id: 'nocount', title: 'T', subtitle: 'S', url: 'u', coverUrl: 'c' });
    await setDoc(doc(db, 'category/c1'), { name: 'Rock', coverUrl: 'c', songs: ['s1'] });
    await setDoc(doc(db, 'sections/section_1'), { name: 'Trending', coverUrl: 'c', songs: ['s1'] });
  });
});

const anon = () => env.unauthenticatedContext().firestore();
const user = () => env.authenticatedContext('u1').firestore();

describe('citanje', () => {
  it('neprijavljen korisnik ne moze da cita pesme, kategorije ni sekcije', async () => {
    await assertFails(getDoc(doc(anon(), 'songs/s1')));
    await assertFails(getDocs(collection(anon(), 'category')));
    await assertFails(getDoc(doc(anon(), 'sections/section_1')));
  });

  it('prijavljen korisnik cita pesme, kategorije i sekcije', async () => {
    await assertSucceeds(getDoc(doc(user(), 'songs/s1')));
    await assertSucceeds(getDocs(collection(user(), 'category')));
    await assertSucceeds(getDoc(doc(user(), 'sections/section_1')));
  });

  it('nepoznate kolekcije su zabranjene cak i prijavljenom korisniku', async () => {
    await assertFails(getDocs(collection(user(), 'secrets')));
  });
});

describe('brojac slusanja (count)', () => {
  it('prijavljen korisnik moze da uveca count za 1 pomocu increment(1)', async () => {
    await assertSucceeds(updateDoc(doc(user(), 'songs/s1'), { count: increment(1) }));
        let count;
        await env.withSecurityRulesDisabled(async (ctx) => {
          const snap = await getDoc(doc(ctx.firestore(), 'songs/s1'));
          count = snap.data().count;
        });
        if (count !== 6) throw new Error(`ocekivano 6, dobijeno ${count}`);
  });

  it('increment radi i kada polje count jos ne postoji', async () => {
    await assertSucceeds(updateDoc(doc(user(), 'songs/nocount'), { count: increment(1) }));
  });

  it('neprijavljen korisnik ne moze da uveca count', async () => {
    await assertFails(updateDoc(doc(anon(), 'songs/s1'), { count: increment(1) }));
  });

  it('ne moze se uvecati za vise od 1', async () => {
    await assertFails(updateDoc(doc(user(), 'songs/s1'), { count: increment(100) }));
  });

  it('count se ne moze smanjiti ni postaviti na proizvoljnu vrednost', async () => {
    await assertFails(updateDoc(doc(user(), 'songs/s1'), { count: increment(-1) }));
    await assertFails(updateDoc(doc(user(), 'songs/s1'), { count: 999999 }));
  });

  it('ne mogu se menjati ostala polja pesme', async () => {
    await assertFails(updateDoc(doc(user(), 'songs/s1'), { title: 'Hacked' }));
    await assertFails(updateDoc(doc(user(), 'songs/s1'), { count: increment(1), url: 'http://evil' }));
  });
});

describe('administracija kataloga', () => {
  it('klijent ne moze da pravi ni brise pesme', async () => {
    await assertFails(setDoc(doc(user(), 'songs/new'), { id: 'new', count: 0 }));
    await assertFails(deleteDoc(doc(user(), 'songs/s1')));
  });

  it('klijent ne moze da menja kategorije i sekcije', async () => {
    await assertFails(setDoc(doc(user(), 'category/c1'), { name: 'X' }));
    await assertFails(deleteDoc(doc(user(), 'sections/section_1')));
  });
});

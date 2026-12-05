# Music Player (Android + Firebase) – napredna softverska infrastruktura

Android muzički plejer (Kotlin, Media3 ExoPlayer, Firebase Auth + Firestore) kome je dodata
**infrastruktura za automatsku proveru i isporuku**: unit testovi, CI/CD u GitHub Actions,
Firebase emulatori u Docker-u, testovi pravila pristupa i dokumentacija.

## Šta aplikacija radi
Prijava/registracija (Firebase Auth), kategorije i sekcije pesama iz Firestore-a, lista pesama,
plejer i brojač slušanja po pesmi.

## Arhitektura

```mermaid
flowchart LR
    UI[Activities + Adapters] --> V[domain/InputValidator, ImageUrl]
    UI --> M[MyExoplayer fasada]
    M --> PC[PlaybackController]
    PC --> AE[AudioEngine -> ExoPlayerEngine]
    PC --> CNT[PlayCounter -> FirestorePlayCounter]
    UI --> IL[util/ImageLoader -> Glide]
    CNT --> FS[(Firestore)]
    UI --> AU[(Firebase Auth)]
```

Logika je izdvojena iz aktivnosti u klase bez Android zavisnosti (`domain/`, `playback/PlaybackController`),
pa se testira običnim JUnit testovima, bez emulatora i telefona.

## Tok isporuke (CI/CD)

```mermaid
flowchart LR
    DEV[git push / pull request] --> GH[GitHub Actions]
    GH --> B[build: lint + unit testovi + debug APK]
    GH --> R[firebase-rules: Docker emulatori + testovi pravila]
    B --> ART[(artefakti: APK, izvestaji)]
    B & R --> REL{tag v*?}
    REL -- da --> GR[GitHub Release sa APK-om]
```

## Pokretanje

### Unit testovi i gradnja
```bash
./gradlew testDebugUnitTest      # 20 testova (validacija, URL slika, PlaybackController)
./gradlew lintDebug assembleDebug
```
Potreban je `app/google-services.json` (u `.gitignore`, ne ide na GitHub). Bez njega kopiraj
`app/google-services.json.example` pod tim imenom – gradnja i testovi rade, ali aplikacija neće da se poveže na pravu bazu.

### Firebase emulatori u Docker-u
```bash
docker compose up -d --build --wait emulators     # Auth :9099, Firestore :8080, UI http://localhost:4000
docker compose --profile tools run --rm seed      # primer podataka + test@example.com / test1234
docker compose --profile tools run --rm rules-tests   # testovi pravila pristupa
docker compose down -v
```
Aplikacija na emulatorima (Android emulator vidi računar kao `10.0.2.2`):
```bash
./gradlew installDebug -PuseEmulator=true
```
Release gradnja nikada ne koristi emulatore.

### CI/CD – podešavanje
1. Napravi GitHub repozitorijum i pushuj projekat (`app/google-services.json` je ignorisan).
2. *Settings → Secrets and variables → Actions → New secret*: `GOOGLE_SERVICES_JSON` = ceo sadržaj fajla `google-services.json`.
   Bez Secret-a pipeline koristi lažni fajl i svejedno prolazi.
3. Tag `v1.0.0` pokreće objavu APK-a u *Releases*.

## Šta je izmenjeno u odnosu na originalni projekat
| Oblast | Pre | Posle |
|---|---|---|
| Greška pri odjavi | `release()` plejera, ali objekat ostaje u `MyExoplayer` | `PlaybackController.release()` briše plejer i pesmu; pokriveno testom |
| Brojač slušanja | čitaj pa upiši (gubi uvećanja kod istovremenih korisnika) | atomski `FieldValue.increment(1)` + pravilo koje dozvoljava samo +1 |
| Zavisnosti | Media3 dvaput (1.8.0 i 1.4.1), nekorišćen `ui-compose` | jedna verzija u `libs.versions.toml`, bez duplikata |
| Slike (ikonice) | Glide bez placeholder-a i bez greške, `http://` tiho blokiran | `ImageLoader`: placeholder, ikonica greške, https, zapis u Logcat (tag `ImageLoader`) |
| Greške Firestore-a | tihe | Logcat + Toast |
| Testovi | `2 + 2 = 4` | 20 unit testova + testovi pravila pristupa |
| Pravila pristupa | nisu u projektu | `firebase/firestore.rules` pod kontrolom verzija |
| Automatizacija | nema | GitHub Actions, Dependabot, Docker Compose |

Više u [docs/ODBRANA.md](docs/ODBRANA.md).

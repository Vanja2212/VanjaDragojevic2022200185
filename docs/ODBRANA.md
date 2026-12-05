# Beleške za odbranu

## Teza
Postojeća aplikacija je dobila infrastrukturu koja omogućava da se svaka izmena automatski
izgradi, proveri i isporuči, i da se rad sa bazom proverava bez prave Firebase baze.

## Šta je moj doprinos (naglasiti na odbrani)
Aplikacija je osnova (rađena po uputstvu/kursu); moj doprinos su:
1. Refaktor logike u testabilne klase (`InputValidator`, `PlaybackController`, `ImageUrl`).
2. Unit testovi, uključujući regresioni test greške pri odjavi.
3. GitHub Actions pipeline (build, lint, testovi, APK artefakt, release na tag).
4. Docker Compose sa Firebase emulatorima, seed skripta i testovi `firestore.rules`.
5. Bezbednosna pravila, upravljanje tajnama (`google-services.json` u Secrets), Dependabot.

## Zašto Docker emulatori
- Testovi ne diraju produkcionu bazu i ne koštaju.
- Isto okruženje lokalno i u CI-ju (reproduktivnost).
- Pravila pristupa se proveravaju kodom, ne ručno u konzoli.

## Moguća pitanja
- **Zašto atomski increment?** Čitaj-pa-upiši gubi uvećanja kad dva korisnika slušaju istovremeno; increment radi server.
- **Zašto lazni google-services.json u CI-ju?** Da pipeline radi i bez tajne (fork, ocenjivač); pravi ključ ide u Secret.
- **Da li je google-services.json tajna?** Nije najosetljiviji podatak, ali ne ide u javni repozitorijum; zaštitu čine Firestore pravila.
- **Šta nije pokriveno?** UI (Espresso) testovi i ExoPlayer integracija; lint ne obara gradnju.

## Poznata ograničenja
- Docker i Node deo (emulatori, testovi pravila) pisani su bez mogućnosti pokretanja tamo gde je projekat pripremljen – prvi put ih pokreće student. Ako nešto padne, tekst greške je dovoljan za ispravku.
- Gradnja Android aplikacije nije proveravana tamo gde je projekat pripremljen (nema Android SDK-a); logika u `domain/` i `playback/PlaybackController` jeste kompajlirana i testirana na JVM-u.

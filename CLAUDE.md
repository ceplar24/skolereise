# CLAUDE.md

Kontekst for AI-agenten i dette prosjektet. Les hele før du gjør noe.

## Prosjektet

**Ett barns behov, fra plan til bil.**

En prototype for **tilrettelagt skoleskyss** som utforsker hvordan ett barns behov kan
følge med hele veien: fra planleggingen, via sjåføren, til familien og barnet selv.
Målet er forutsigbarhet for barn med særskilte behov: at barnet og foresatte vet hvem
som henter, og at sjåføren vet hva som hjelper barnet.

Utgangspunktet er innspill fra en familie som bruker tilrettelagt skoleskyss, og min
bakgrunn i spesialpedagogikk. Prosjektet er et selvstendig porteføljeprosjekt, ikke
knyttet til noe selskap.

## Hvor prosjektet hører hjemme

Prosjektet bygger **ikke** selve planleggingen (hvilke elever som kjører sammen, ruter,
kapasitet). Det er et stort optimeringsproblem og ligger utenfor.

Prosjektet ser på hva som skjer med **én elevs behov** på veien fra plan til bil:
behovene blir betingelser i planen, betingelsene styrer hvem som får turen, og alle
får riktig informasjon. Ruteplanlegging, avtaler med transportører og andre
driftsmessige hensyn ligger utenfor.

## Behovene vi bygger for

1. **Forutsigbarhet:** barnet har en fast sjåfør. Hvis en annen må kjøre, får foresatte
   og barnet forvarsel slik at barnet kan forberedes.
2. **Riktig sjåfør:** bare sjåfører som har huket av for at de tar elever med særskilte
   behov kan få tilbud om turen. Ingen andre.
3. **Sjåføren er forberedt:** det barnet er sensitivt for vises som korte stikkord
   **øverst** når sjåføren godtar turen, ikke i et langt notat.
4. **Foresatte vet hvem som kommer:** navn, skiltnummer og telefonnummer (med ringeknapp)
   til sjåføren.

## De fire rollene

Alle vises side om side, slik at hele flyten kan ses på én skjerm.

- **Planlegger:** ser elevens behov som betingelser (f.eks. «Fast sjåfør: Ola»,
  «Krever sjåfør som tar elever med behov»). Får en tydelig advarsel hvis en tur
  tildeles en sjåfør som ikke oppfyller betingelsene. Ingen optimering, bare regelsjekk.
- **Foresatt:** ser elevens profil med stikkord, og hvem som kommer: navn, skiltnummer,
  telefonnummer. Får forvarsel når det kommer en annen sjåfør enn den faste.
- **Sjåfør:** har huket av for hvilke grupper hen tar. Når hen godtar turen, ligger
  stikkordene øverst.
- **Elev:** får et enkelt forvarselkort i stil med en sosial historie når det kommer en
  ny sjåfør, f.eks. «I dag kjører Ali. Han kjører en hvit bil. Han henter deg klokka
  07.45.» Korte setninger, enkle ikoner, ingen bilder av personer.

## Demoen (30 sekunder)

1. Planleggeren prøver å tildele en tur til en sjåfør uten riktig avkrysning → advarsel.
2. Klikk på **«Fast sjåfør er syk i dag»** → systemet finner en sjåfør som oppfyller
   betingelsene.
3. Foresatte får forvarsel med navn, skiltnummer og telefonnummer.
4. Sjåføren ser stikkordene øverst.
5. Eleven får forvarselkortet.

## Omfang

**Fase 1 (uke 1) – demoen**
- Profil for elev med stikkord (f.eks. «Tåler ikke: musikk, telefonsamtaler» /
  «Hjelper: rolig stemme, si hva som skjer»)
- Sjåfører med avkrysning for hvilke grupper de tar
- Kjerneregelen (under), brukt både av systemet og av planleggerens regelsjekk
- De fire rollene og demoknappen
- Testdata: 2–3 elever og 4–5 sjåfører, der noen har huket av og noen ikke, og én er
  fast sjåfør, slik at regelen har noe å velge mellom
- Live på nett

**Fase 2 (uke 2–3)**
- Tester og CI/CD med GitHub Actions
- Sanntidsoppdatering mellom skjermene
- Gjennomgang av universell utforming (WCAG)

**Bonus, bare hvis det er tid:** bestill ny tur / endre tid, med bekreftelse fra sjåfør
(bruker samme regel).

**Bevisst utenfor omfang:** ruteplanlegging og optimering, innlogging, live-sporing på
kart, chat, ekte varsler (SMS/push). Ikke foreslå disse med mindre jeg ber om det.

## Kjerneregelen: hvem får turen?

Det finnes to typer krav, og de holdes adskilt i modellen:
- **Elevgrupper** (`Elevgruppe`): hva sjåføren har valgt å ta, f.eks. særskilte behov.
  Et valg sjåføren gjør.
- **Kjøretøykrav** (`Kjoretoykrav`): fysiske egenskaper ved bilen, f.eks. rullestolplass.
  Har ingenting med sjåførens vilje å gjøre.

En sjåfør **oppfyller kravene** når hen har krysset av for **alle** elevens grupper **og**
bilen har **alle** elevens kjøretøykrav. Hvert krav er absolutt; det holder ikke med ett.

1. Elevens faste sjåfør, hvis tilgjengelig og hen oppfyller kravene.
2. Ellers: en annen tilgjengelig sjåfør som oppfyller kravene.
3. Aldri en sjåfør som ikke oppfyller kravene.

Hvis ingen sjåfør passer, settes turen til `INGEN_PASSENDE_SJAFOR`. Systemet skal aldri
tildele en tilfeldig sjåfør. Når sjåføren på en tur byttes, lages en `Endring`.
Planleggerens regelsjekk bruker samme regel for å gi advarsel ved manuell tildeling.

Viktige testtilfeller (blant annet): fast sjåfør tilgjengelig → får turen; fast sjåfør syk →
annen sjåfør som oppfyller kravene; sjåfør med riktig gruppe men uten rullestolplass → får
ikke turen når eleven trenger det; ingen passer → `INGEN_PASSENDE_SJAFOR`.

## Status og neste steg

Dette er mitt første egne prosjekt utenfor skolen. Forklar gjerne kort hvorfor vi gjør
ting, ikke bare hva.

- [x] Idé, omfang og datamodell (`Domene.kt`)
- [x] Prosjektoppsett (backend og frontend). Begge bygger. Backend krever Java 21
      (Gradle 8.14 og Kotlin 1.9 støtter ikke nyere).
- [ ] Fiktive testdata ved oppstart (2–3 elever, 4–5 sjåfører)
- [ ] Kjerneregelen med tester (jeg skriver den selv; du går gjennom)
- [ ] API-endepunkter for de fire rollene og demoknappen
- [ ] De fire skjermene i React
- [ ] Legge ut på nett og skrive README

Repoet er privat til prosjektet er ferdig.

## Arbeidsform (viktig)

- **Jeg skriver selv:** kjerneregelen over, med tester. Ikke skriv den for meg. Gå gjennom
  koden min, påpek feil og still spørsmål i stedet.
- Datamodellen ligger i `Domene.kt`. Hold deg til den; foreslå endringer i stedet for å
  endre den uten å spørre.
- Du kan gjerne skrive oppsett, konfigurasjon, frontend-komponenter, styling og
  standardkode, men forklar kort hva du har gjort, slik at jeg kan vurdere det.
- Små steg. Én ting om gangen, og la meg teste før vi går videre.
- Jeg jobber med branches og pull requests, også alene.
- README-en skal ha en seksjon om hvordan AI ble brukt: hva jeg lot AI gjøre, hva jeg
  sjekket og hva jeg endret.

## Prosjektstruktur

```
skolereise/
├── CLAUDE.md
├── README.md
├── backend/      Kotlin + Spring Boot (Gradle). Pakke: skolereise
│   └── src/main/kotlin/skolereise/domain/Domene.kt   datamodellen
└── frontend/     React + TypeScript (Vite). /api sendes videre til localhost:8080
```

Kjør backend: `cd backend && ./gradlew bootRun`. Kjør tester: `./gradlew test`.
Kjør frontend: `cd frontend && npm install && npm run dev`.

Backend-oppsettet er skrevet uten å ha blitt bygget ennå. Hvis første bygg feiler
(f.eks. på versjoner), fiks det og forklar hva som var galt.

## Teknologi

- **Backend:** Kotlin, Spring Boot, Spring Data JPA, H2 i minnet (fylles med fiktive data ved
  oppstart; kan byttes til PostgreSQL senere)
- **Frontend:** React, TypeScript, Vite
- **Tester:** JUnit 5 og MockK (backend)
- Hold avhengighetene få.

## Data og personvern

- **Bare fiktive data.** Ingen ekte navn, selskaper, app-navn eller personopplysninger, verken
  i kode, testdata, README eller commit-meldinger.
- Stikkord om hva et barn er sensitivt for er sensitiv informasjon. Behandle det slik:
  - bare synlig for sjåføren som er tildelt turen, og bare mens turen er aktuell
  - lagre bare det som trengs (dataminimering)
- Dette er en del av designet, ikke en ettertanke. Det skal også forklares i README-en.

## Design og språk

- Brukergrensesnittet er på norsk.
- Klart språk, én beskjed om gangen, viktigst informasjon øverst.
- Rolig og forutsigbart: fast plassering av informasjon, ingen overraskende animasjoner.
- God kontrast, tydelig tastaturnavigasjon og semantisk HTML.
- Elevens forvarselkort følger prinsipper fra sosiale historier: korte, konkrete setninger
  i presens, beskriver hva som skal skje, rolig tone.

## Tone i README og tekster

Skriv om behov og forslag, ikke om feil i eksisterende systemer. Bruk «utforsker» og «én
mulig løsning er», ikke «i dag fungerer ikke». Ikke nevn eller antyd noe om konkrete
selskapers løsninger.

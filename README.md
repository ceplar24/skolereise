# Skolereise

**Ett barns behov, fra plan til bil.**

En prototype som utforsker hvordan tilrettelagt skoleskyss kan gi forutsigbarhet for barn
med særskilte behov: at barnet og foresatte vet hvem som henter, og at sjåføren vet hva som
hjelper barnet.

> 🚧 Under arbeid. Denne README-en fylles ut etter hvert.

## Kjør lokalt

Du trenger Java 21 og Node.js 20 eller nyere.

**Backend** (Kotlin og Spring Boot), i én terminal:

```bash
cd backend
./gradlew bootRun        # Windows: gradlew.bat bootRun
```

Backenden kjører på http://localhost:8080.

**Frontend** (React og TypeScript), i en annen terminal:

```bash
cd frontend
npm install
npm run dev
```

Åpne adressen som vises (vanligvis http://localhost:5173).

## Teknologi

- Backend: Kotlin, Spring Boot, Spring Data JPA, H2
- Frontend: React, TypeScript, Vite

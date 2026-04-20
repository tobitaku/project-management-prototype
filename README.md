# Projekt- und Aufgabenmanagementsystem — Prototyp

Prototyp zur IU-Fallstudie im Modul *DLBITOWAWBI01 — Programmierung von Web-Anwendungen*.

Die ausführliche Spezifikation (Stack, Architektur, Domänenmodell, API) steht in [`CLAUDE.md`](CLAUDE.md).

## Stack

- **Backend**: Java 21, Spring Boot 3.4, Spring Security (JWT), Spring Data JPA, Flyway, PostgreSQL 16, Gradle (Kotlin DSL), MapStruct
- **Frontend**: React 19 + TypeScript, Vite, TanStack Query, React Router, Tailwind, React Hook Form + Zod
- **Tests**: JUnit 5, Mockito, Testcontainers (PostgreSQL), Vitest, Testing Library
- **Infrastruktur**: Docker Compose für PostgreSQL

## Projektstruktur

```
project-management-prototype/
├── backend/                  # Spring Boot Anwendung (Gradle Kotlin DSL)
│   └── src/main/java/com/iufallstudie/pm/{common,user,project,task,auth}
├── frontend/                 # Vite + React + TS
│   └── src/{features,routes,shared}
├── docker-compose.yml        # PostgreSQL für lokale Entwicklung
├── docs/
│   ├── screenshots/          # Screenshots für die Fallstudie
│   ├── uml/class-diagram.puml
│   ├── http/api.http         # Beispielaufrufe (IntelliJ HTTP-Client)
│   └── ai-log.md             # Protokoll des Claude-Code-Einsatzes
├── CLAUDE.md                 # Verbindliche Prototyp-Spezifikation
└── README.md
```

## Voraussetzungen

- Java 21 (z. B. `brew install openjdk@21`)
- Node.js 20+ und npm
- Docker Desktop

## Lokal starten

### 1. Datenbank starten

```bash
docker compose up -d
```

Postgres läuft unter `localhost:5432` (DB `pm`, Nutzer `pm`, Passwort `pm`, Container `pm-postgres`).

### 2. Backend starten

```bash
cd backend
./gradlew bootRun
```

Flyway führt beim ersten Start `V1__init_schema.sql` aus. Das Backend lauscht auf `http://localhost:8080`, Swagger-UI auf `http://localhost:8080/swagger-ui.html`, OpenAPI-JSON auf `http://localhost:8080/v3/api-docs`.

Initialer Admin wird beim Boot angelegt (siehe `application.yml` bzw. das Seed-Log). Mit `docs/http/api.http` lässt sich ein Admin anlegen oder direkt Login + Folge-Requests gegen die API testen.

### 3. Frontend starten

```bash
cd frontend
npm install
npm run dev
```

Vite serviert die App auf `http://localhost:5173` und proxied `/api` zum Backend.

## Tests

### Backend

```bash
cd backend
./gradlew test
```

- Unit-Tests: `ProjectServiceTest`, `TaskServiceTest`, `ProjectSecurityTest`
- Integrationstest: `ApiIntegrationTest` (Spring Boot + Testcontainers Postgres 16, MockMvc) — prüft Login-Flow, 401 ohne Token, `POST /projects` mit gültigen/ungültigen Daten, 403 für EMPLOYEE auf fremdes Projekt

Die Testcontainer-Tests starten automatisch eine Postgres-Instanz via Docker — Docker Desktop muss laufen.

### Frontend

```bash
cd frontend
npm run test       # Einmalläufe (Vitest)
npm run typecheck  # TypeScript-Prüfung
npm run build      # Produktionsbuild
```

Abgedeckt: `LoginPage`, `ProjectsListPage` (Rendering, Validierung, Erfolgsflows).

## API-Dokumentation

- Swagger-UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI-JSON: `http://localhost:8080/v3/api-docs`
- Beispielaufrufe: [`docs/http/api.http`](docs/http/api.http)

## Sessions (siehe CLAUDE.md §8)

- [x] **Session 1** — Setup, Domänenmodell, Flyway-V1-Migration
- [x] **Session 2** — REST-API (Repositories, Services, Controller, DTOs, OpenAPI)
- [x] **Session 3** — Security (JWT, Authentifizierung, Autorisierung)
- [x] **Session 4** — Frontend (Vite, React, Routing, Formulare, Auth)
- [x] **Session 5** — Tests, README, UML, Screenshots, AI-Log

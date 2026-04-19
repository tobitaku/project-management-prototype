# Projekt- und Aufgabenmanagementsystem — Prototyp

Prototyp zur IU-Fallstudie im Modul *DLBITOWAWBI01 — Programmierung von Web-Anwendungen*.

Die ausführliche Spezifikation (Stack, Architektur, Domänenmodell, API) steht in [`CLAUDE.md`](CLAUDE.md).

## Stack

- **Backend**: Java 21, Spring Boot 3.4, Spring Security (JWT), Spring Data JPA, Flyway, PostgreSQL 16, Gradle (Kotlin DSL)
- **Frontend**: React 18 + TypeScript, Vite, TanStack Query, Tailwind (folgt in Session 4)
- **Infrastruktur**: Docker Compose für PostgreSQL

## Projektstruktur

```
project-management-prototype/
├── backend/               # Spring Boot Anwendung
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   └── src/main/...
├── docker-compose.yml     # PostgreSQL für lokale Entwicklung
├── CLAUDE.md              # Verbindliche Prototyp-Spezifikation
└── README.md
```

## Voraussetzungen

- Java 21
- Docker Desktop (für PostgreSQL)
- Optional: Gradle (sonst `./gradlew`)

## Setup — Session 1

### 1. Datenbank starten

```bash
docker compose up -d
```

Die Datenbank ist unter `localhost:5432` erreichbar (Datenbank `pm`, Nutzer `pm`, Passwort `pm`).

### 2. Backend starten

```bash
cd backend
./gradlew bootRun
```

Beim Start führt Flyway die Migration `V1__init_schema.sql` aus und legt die Tabellen `users`, `projects`, `project_members` und `tasks` an.

### 3. Verifikation

Schema gegen die laufende Datenbank prüfen:

```bash
docker exec -it pm-postgres psql -U pm -d pm -c "\dt"
```

Erwartete Ausgabe enthält `users`, `projects`, `project_members`, `tasks`, `flyway_schema_history`.

## Sessions (siehe CLAUDE.md §8)

- [x] **Session 1** — Setup, Domänenmodell, Flyway-V1-Migration
- [ ] **Session 2** — REST-API (Repositories, Services, Controller, DTOs, OpenAPI)
- [ ] **Session 3** — Security (JWT, Authentifizierung, Autorisierung)
- [ ] **Session 4** — Frontend (Vite, React, Routing, Formulare, Auth)
- [ ] **Session 5** — Tests und Politur

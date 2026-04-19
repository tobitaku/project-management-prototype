# Prototyp-Spezifikation: Projekt- und Aufgabenmanagementsystem

Dieses Dokument ist die verbindliche Grundlage für die Umsetzung des Prototyps. Abweichungen davon bitte vor der Umsetzung diskutieren, nicht stillschweigend vornehmen.

---

## 1. Kontext

Der Prototyp ist Teil einer IU-Fallstudie im Modul DLBITOWAWBI01 ("Programmierung von Web-Anwendungen – webbasierte betriebliche Informationssysteme"). Er dient der Demonstration eines Projekt- und Aufgabenmanagementsystems für ein mittelständisches IT-Dienstleistungsunternehmen, das bisher mit Excel-Tabellen arbeitet.

Der Prototyp muss **funktional lauffähig** sein, aber nicht produktionsreif. Maßgabe: sauberes Konzept, demonstrierbare Kernfunktionen, nachvollziehbare Code-Struktur.

---

## 2. Technologiestack (verbindlich)

### Backend
- **Java 21** (LTS)
- **Spring Boot 3.x** (aktuellste stable)
- **Spring Web** (REST-API)
- **Spring Data JPA** + **Hibernate**
- **Spring Security** mit JWT
- **Spring Validation** (Jakarta Bean Validation)
- **PostgreSQL 16** als Datenbank
- **Flyway** für Schema-Migrationen (NICHT `hibernate.ddl-auto=update`)
- **Gradle** mit Kotlin DSL (build.gradle.kts)
- **JUnit 5** + **Mockito** für Unit-Tests
- **Testcontainers** (PostgreSQL) für Integrationstests
- **MapStruct** für DTO-Mapping (kein manuelles Mapping in Controllern)

### Frontend
- **React 18** mit **TypeScript**
- **Vite** als Build-Tool
- **React Router** für Navigation
- **TanStack Query** (React Query) für Server-State
- **Axios** für HTTP-Calls
- **Tailwind CSS** für Styling
- **React Hook Form** + **Zod** für Formulare und Validierung
- **Vitest** + **Testing Library** für Tests

### Sonstiges
- **Docker Compose** für lokalen Datenbank-Stack (Postgres)
- **OpenAPI/Swagger** über springdoc-openapi für API-Dokumentation

---

## 3. Architektur

### 3.1 Gesamtarchitektur
- **Client-Server-Modell** mit klarer Trennung
- Backend und Frontend sind **getrennte Deployments**
- Kommunikation ausschließlich über die REST-API
- **Drei-Schichten-Architektur** im Backend:
  - Präsentationsschicht: REST-Controller
  - Geschäftslogikschicht: Services
  - Datenhaltungsschicht: JPA-Repositories
- **Modularer Monolith**, keine Microservices. Interne Modulstruktur nach fachlichen Bounded Contexts (siehe 3.2)

### 3.2 Backend-Paketstruktur

```
com.iufallstudie.pm
├── PmApplication.java
├── common                    # Querschnittsfunktionen
│   ├── config                # Spring-Konfigurationen
│   ├── exception             # Zentrale Fehlerbehandlung
│   └── security              # JWT, Authentifizierung, Autorisierung
├── user                      # Modul: Nutzerverwaltung
│   ├── api                   # Controller + DTOs
│   ├── domain                # Entity, Repository
│   └── service               # Service-Layer
├── project                   # Modul: Projektverwaltung
│   ├── api
│   ├── domain
│   └── service
└── task                      # Modul: Aufgabenverwaltung
    ├── api
    ├── domain
    └── service
```

Kein Zugriff von außen auf `domain`-Pakete – Services sind der einzige Eintrittspunkt. Das entspricht dem Prinzip eines modularen Monolithen, der sich später in Microservices zerlegen ließe.

### 3.3 Frontend-Struktur

```
src/
├── main.tsx
├── App.tsx
├── routes/                   # Routen-Definitionen, Guards
├── features/
│   ├── auth/                 # Login, JWT-Handling
│   ├── projects/             # Projektübersicht, -detail
│   ├── tasks/                # Aufgabenkomponenten
│   └── users/                # Admin: Nutzerverwaltung
├── shared/
│   ├── api/                  # Axios-Client, React-Query-Hooks
│   ├── ui/                   # Wiederverwendbare UI-Komponenten
│   └── lib/                  # Utilities
└── styles/
```

---

## 4. Domänenmodell

### Entitäten

**User**
- `id: UUID`
- `email: String` (unique, Login-Identifier)
- `passwordHash: String` (BCrypt)
- `firstName: String`
- `lastName: String`
- `role: UserRole` enum: `ADMIN`, `PROJECT_LEAD`, `EMPLOYEE`
- `createdAt: Instant`
- `active: boolean`

**Project**
- `id: UUID`
- `name: String`
- `description: String` (nullable)
- `status: ProjectStatus` enum: `ACTIVE`, `ARCHIVED`
- `createdAt: Instant`
- `createdBy: User` (manyToOne)
- `members: Set<ProjectMember>`
- `tasks: Set<Task>`

**ProjectMember** (Assoziationsentität)
- `id: UUID`
- `project: Project` (manyToOne)
- `user: User` (manyToOne)
- `projectRole: ProjectRole` enum: `LEAD`, `MEMBER`
- Unique-Constraint auf (project_id, user_id)

**Task**
- `id: UUID`
- `project: Project` (manyToOne)
- `title: String`
- `description: String` (nullable)
- `status: TaskStatus` enum: `OPEN`, `IN_PROGRESS`, `DONE`
- `assignee: User` (manyToOne, nullable)
- `createdAt: Instant`
- `updatedAt: Instant`

### Wichtige Regeln

- Ein `ADMIN` hat systemweit alle Rechte, auch ohne Projektmitgliedschaft.
- Ein `PROJECT_LEAD` kann Projekte anlegen. Die Person wird automatisch `ProjectMember` mit `projectRole=LEAD`.
- Ein `PROJECT_LEAD` kann nur Projekte bearbeiten/archivieren, in denen sie selbst `LEAD` ist.
- Ein `EMPLOYEE` sieht nur Projekte, in denen er/sie `ProjectMember` ist.
- Aufgaben können nur von Projektmitgliedern gesehen und bearbeitet werden.
- Statuswechsel einer Aufgabe: beliebig zwischen OPEN/IN_PROGRESS/DONE durch jeden Projektmitglied.

---

## 5. REST-API

Basis-Pfad: `/api/v1`. Alle Antworten und Anfragen: JSON.

### Auth
| Methode | Pfad | Beschreibung |
|---|---|---|
| POST | `/auth/login` | Login mit `{email, password}`, gibt JWT zurück |
| POST | `/auth/logout` | Client-seitiges Verwerfen des Tokens (Server zustandslos) |
| GET | `/auth/me` | Gibt den aktuellen Nutzer zurück |

### Nutzer (ADMIN only)
| Methode | Pfad | Beschreibung |
|---|---|---|
| GET | `/users` | Nutzerliste |
| POST | `/users` | Nutzer anlegen |
| GET | `/users/{id}` | Einzelner Nutzer |
| PUT | `/users/{id}` | Nutzer aktualisieren |
| DELETE | `/users/{id}` | Nutzer deaktivieren (Soft Delete: `active=false`) |

### Projekte
| Methode | Pfad | Beschreibung | Rollen |
|---|---|---|---|
| GET | `/projects` | Sichtbare Projekte | alle |
| POST | `/projects` | Projekt anlegen | PROJECT_LEAD, ADMIN |
| GET | `/projects/{id}` | Projektdetails | Mitglieder, ADMIN |
| PUT | `/projects/{id}` | Projekt aktualisieren | LEAD dieses Projekts, ADMIN |
| POST | `/projects/{id}/archive` | Archivieren | LEAD dieses Projekts, ADMIN |
| GET | `/projects/{id}/members` | Mitglieder | Mitglieder, ADMIN |
| POST | `/projects/{id}/members` | Mitglied zuweisen | LEAD dieses Projekts, ADMIN |
| DELETE | `/projects/{id}/members/{userId}` | Mitglied entfernen | LEAD dieses Projekts, ADMIN |

### Aufgaben
| Methode | Pfad | Beschreibung | Rollen |
|---|---|---|---|
| GET | `/projects/{projectId}/tasks` | Aufgabenliste | Mitglieder, ADMIN |
| POST | `/projects/{projectId}/tasks` | Aufgabe anlegen | Mitglieder, ADMIN |
| GET | `/projects/{projectId}/tasks/{id}` | Aufgabendetails | Mitglieder, ADMIN |
| PUT | `/projects/{projectId}/tasks/{id}` | Aufgabe aktualisieren | Mitglieder, ADMIN |
| PATCH | `/projects/{projectId}/tasks/{id}/status` | Status ändern | Mitglieder, ADMIN |
| DELETE | `/projects/{projectId}/tasks/{id}` | Aufgabe löschen | LEAD, ADMIN |

### Fehlerformat

Zentrale Fehlerbehandlung via `@RestControllerAdvice`. Antwortstruktur:

```json
{
  "timestamp": "2026-04-19T14:22:10Z",
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Validation failed",
  "path": "/api/v1/projects",
  "fieldErrors": [
    {"field": "name", "message": "must not be blank"}
  ]
}
```

Statuscodes:
- 400: Validierungsfehler, malformed request
- 401: kein/ungültiges Token
- 403: authentifiziert, aber nicht berechtigt
- 404: Ressource nicht gefunden
- 409: Konflikt (z. B. Duplicate-Constraint)
- 500: Unerwarteter Serverfehler

---

## 6. Sicherheit

- **Passwörter:** BCrypt mit Kostenfaktor 12
- **JWT:** HMAC-SHA256-signiert, Ablauf nach 1 Stunde, kein Refresh-Token im Prototyp
- **Token-Übermittlung:** `Authorization: Bearer <token>`
- **CORS:** Nur `http://localhost:5173` im Dev, konfigurierbar via `application.yml`
- **Autorisierung:** Zweistufig
  - Rollenprüfung via `@PreAuthorize("hasRole('ADMIN')")` auf Endpunktebene
  - Projektmitgliedschaftsprüfung via Custom Security-Expression (`@PreAuthorize("@projectSecurity.isMember(#id)")`)
- **Keine Speicherung sensibler Daten im Frontend** außer dem JWT in `httpOnly` wäre ideal – im Prototyp akzeptabel: `localStorage`. Diese Einschränkung explizit in Kapitel 5 der Fallstudie reflektieren.

---

## 7. Tests

### Pflicht (werden in Kapitel 4.3 der Fallstudie dokumentiert)

**Backend:**
- Unit-Tests für mindestens:
  - `ProjectService.createProject` (Happy Path + fehlende Berechtigung)
  - `ProjectService.archiveProject` (nur LEAD darf)
  - `TaskService.changeStatus` (Happy Path + non-member darf nicht)
  - `ProjectSecurityEvaluator.isMember` (verschiedene Rollen)
- Integrationstests mit `@SpringBootTest` + Testcontainers:
  - Login-Flow (Token erhalten, mit Token geschützten Endpunkt aufrufen)
  - `POST /projects` mit gültigen/ungültigen Daten
  - Autorisierungsfehler: EMPLOYEE versucht, fremdes Projekt zu sehen → 403

**Frontend:**
- 2–3 Component-Tests für kritische Formulare (Login, Projekt anlegen)
- Keine E2E-Suite nötig

### Optional (nicht notwendig für Bestehen)
- Vollständige Coverage-Messung
- E2E-Tests mit Playwright

---

## 8. Entwicklungs-Sessions (Empfehlung)

Für Claude Code empfohlene Aufteilung:

**Session 1: Setup & Domänenmodell**
- Repo-Struktur, Gradle-Setup, Spring Boot-Skeleton
- Docker-Compose mit Postgres
- JPA-Entities + Flyway-V1-Migration
- Abschluss: `./gradlew bootRun` läuft, Tabellen existieren

**Session 2: Backend-API**
- Repositories, Services, Controller, DTOs, MapStruct-Mapper
- Validation, zentrale Fehlerbehandlung
- OpenAPI einbinden
- Abschluss: Alle Endpunkte funktionieren gegen IntelliJ HTTP-Client, ohne Security

**Session 3: Security**
- Spring Security Config, JWT-Filter, UserDetailsService
- BCrypt, Login-Endpunkt
- `@PreAuthorize` und Custom Security-Expression für Projektmitgliedschaft
- Abschluss: Login-Flow End-to-End, geschützte Endpunkte geben 401/403

**Session 4: Frontend**
- Vite-Projekt, Routing, Auth-Context
- Login-Seite, Dashboard, Projektdetail, Tasks, Nutzerverwaltung
- TanStack Query, Axios-Interceptor für JWT
- Tailwind-Grundstyling
- Abschluss: End-to-End-Nutzung möglich, Screenshots können gezogen werden

**Session 5: Tests & Politur**
- Unit- und Integrationstests schreiben
- README.md, Screenshots sammeln, UML-Diagramm generieren (PlantUML)
- Abschluss: Repo public auf GitHub, Screenshots in `/docs/screenshots`

---

## 9. Nicht umzusetzen (bewusst ausgegrenzt)

Diese Punkte werden in Kapitel 2.3 und Kapitel 5 der Fallstudie ausdrücklich als Ausblick behandelt:

- Vollständige Mandantenfähigkeit (Datentrennung über mehrere Unternehmen)
- Zwei-Faktor-Authentifizierung
- Föderierte Identität (OAuth2-Provider wie Keycloak)
- Refresh-Tokens, Token-Revocation
- Benachrichtigungen (E-Mail, Push)
- Reporting, Export als PDF/CSV
- Zeiterfassung an Aufgaben
- Kommentare/Aktivitätshistorie an Aufgaben
- Logging-Infrastruktur, Monitoring
- CI/CD-Pipeline

---

## 10. Lieferumfang für die Fallstudie

Am Ende sollen vorhanden sein:

1. **Öffentliches GitHub-Repo** mit Backend + Frontend
2. **README.md** mit Setup-Anleitung (Docker Compose, Gradle, npm-Commands)
3. **`/docs/screenshots/`**: Login, Dashboard, Projektdetail, Tasks, Admin-Nutzerverwaltung, 403-Fall
4. **`/docs/uml/class-diagram.puml`** oder exportierte PNG: Klassendiagramm der Kernentitäten + einer Beispielschicht (Controller/Service/Repository)
5. **OpenAPI-JSON** unter `/v3/api-docs` erreichbar, Swagger-UI unter `/swagger-ui.html`
6. **`/docs/ai-log.md`**: Kurzes Protokoll des Claude-Code-Einsatzes pro Session (Prompt-Auszug, Ergebnis, Korrekturen). Grundlage für Kapitel 4.4 der Fallstudie.

---

## 11. Stil-Leitplanken für Claude Code

- **Keine Abkürzungen in der Architektur.** DTOs sind Pflicht, kein direktes Durchreichen von Entities in Controller.
- **Keine `Optional<T>` als Feld in Entities.** Nur als Rückgabewert.
- **Keine Lombok-Magie für Entities.** `@Data` bei JPA-Entities ist Anti-Pattern (equals/hashCode-Falle). Stattdessen Records für DTOs und explizite Getter/Setter oder `@Getter`/`@Setter` separat.
- **Constructor-Injection.** Keine Field-Injection.
- **Slices testen, nicht alles.** `@WebMvcTest` für Controller, `@DataJpaTest` für Repositories, `@SpringBootTest` sparsam.
- **Fail fast.** Validierung am Rand (Controller), nicht tief in Services.
- **Keine `System.out.println`.** SLF4J-Logger.

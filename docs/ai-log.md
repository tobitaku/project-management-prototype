# AI-Log: Einsatz von Claude Code

Grundlage für Kapitel 4.4 der Fallstudie. Pro Session ein Kurzprotokoll mit Prompt-Auszügen, Ergebnissen und manuellen Korrekturen. Detailvorgabe stammt aus [`CLAUDE.md`](../CLAUDE.md).

---

## Session 1 — Setup & Domänenmodell

**Prompt-Auszug**: "Setze das Repo auf: Gradle Kotlin DSL, Spring Boot 3.x, Java 21, Docker-Compose mit Postgres 16, Flyway V1 mit Tabellen users/projects/project_members/tasks, JPA-Entities nach Kapitel 4 der Spezifikation."

**Ergebnis**: `backend/`-Skeleton mit `PmApplication`, paketierter Domänenmodell-Struktur (`user/project/task/common`), `V1__init_schema.sql`, `docker-compose.yml`, `application.yml`. `./gradlew bootRun` startet, Flyway legt Tabellen an.

**Korrekturen**: Entity-Equals/Hashcode explizit auf `id` umgestellt (Lombok-`@Data` vermieden — vgl. CLAUDE.md §11). `ddl-auto=validate` statt `update`.

---

## Session 2 — Backend-API

**Prompt-Auszug**: "Implementiere REST-Controller + Services + Repositories + DTOs (Records) für User, Project, ProjectMember, Task. MapStruct für Mapping, globale Fehlerbehandlung via `@RestControllerAdvice`, Validierung am Controller-Rand. OpenAPI via springdoc."

**Ergebnis**: Controller für `/api/v1/{users,projects,tasks}`, Services mit `@Transactional`, Repositories (Spring Data JPA), MapStruct-Mapper (`componentModel="spring"`), zentrale `ErrorResponse` mit `fieldErrors`, Swagger-UI unter `/swagger-ui.html`.

**Korrekturen**: `ProjectResponse` erhielt `taskCount`/`doneTaskCount`-Aggregate, um das Frontend-Dashboard ohne zweiten Call zu speisen. `UserSummary` als Nested-DTO eingeführt, damit Entities nie direkt durchgereicht werden.

---

## Session 3 — Security

**Prompt-Auszug**: "Spring Security mit JWT (HS256, 60 min), BCrypt (Kostenfaktor 12), `@PreAuthorize` für Rollen, Custom-SpEL-Bean `projectSecurity` für Projektmitgliedschaft, CORS nur `localhost:5173`."

**Ergebnis**: `JwtService`, `JwtAuthenticationFilter`, `PmUserDetails`, `CurrentUser`-Accessor, `ProjectSecurity` mit `isMember`/`isLead`, `SecurityConfig`, `AuthController` (`/login`, `/logout`, `/me`). Admin-Seed über `ApplicationRunner`.

**Korrekturen**: Smoke-Test zeigte, dass `AuthorizationDeniedException` (Method-Security) innerhalb des Controller-Invokes vom globalen `Exception`-Handler abgefangen wurde → 500 statt 403. Fix: expliziter `@ExceptionHandler(AccessDeniedException.class)` in `GlobalExceptionHandler` (gibt 403), zusätzlich `AuthenticationCredentialsNotFoundException` → 401.

---

## Session 4 — Frontend

**Prompt-Auszug**: "Baue das Frontend: Vite + React 19 + TS, React Router, TanStack Query, Axios mit JWT-Interceptor, React Hook Form + Zod, Tailwind. Seiten: Login, ProjectsList, ProjectDetail (Tasks + Members), Users (Admin). Rollenabhängige UI."

**Ergebnis**: `frontend/` mit 38 Dateien, strikt getypte API-Clients (`shared/api/*`), `AuthContext` mit `/auth/me`-Load, `ProtectedRoute` (Loading, Redirect, Rollenfilter), rollenabhängige Buttons (Projekt anlegen, Archivieren, Mitglied zuweisen, Task löschen). 4 Vitest-Tests grün. Typecheck und Produktionsbuild (418 KB / 129 KB gzipped) sauber.

**Korrekturen**: `tsconfig.app.json` `baseUrl` entfernt (TS 6 Deprecation), Vitest-Config auf `vitest/config` umgestellt, Formular-Labels mit `htmlFor`/`id` verknüpft, damit `getByLabelText` in Tests funktioniert.

---

## Session 5 — Tests & Politur

**Prompt-Auszug**: "Schreibe Unit-Tests (ProjectService.create/archive, TaskService.changeStatus, ProjectSecurity.isMember/isLead) und einen Integrationstest mit Testcontainers + MockMvc für Login-Flow, Validierung und 403-Fall. README, UML-Klassendiagramm, AI-Log."

**Ergebnis**:

- `ProjectServiceTest` (5 Tests), `TaskServiceTest` (3 Tests), `ProjectSecurityTest` (6 Tests) — reine Mockito-Tests mit `@InjectMocks` und `SecurityContext`-Setup.
- `ApiIntegrationTest` mit `@SpringBootTest` + `@Testcontainers` + Postgres 16 + MockMvc (6 Szenarien: Login, 401 ohne Token, POST /projects valide, POST /projects Validierungsfehler, 403 für EMPLOYEE beim Anlegen, 403 für EMPLOYEE auf fremdes Projekt).
- Gesamtergebnis `./gradlew test`: **20 Tests, 0 Failures**.
- README modernisiert (Tests-Sektion, API-Dokumentations-Links, vollständige Projektstruktur), PlantUML-Klassendiagramm unter `docs/uml/class-diagram.puml`, Screenshots-README als Checkliste, dieses Log.

**Korrekturen**: Integrationstest räumt vor jedem Test Mitglieder/Projekte/Nutzer ab, damit der Admin-Seed aus dem Boot-Runner nicht mit Test-Fixtures kollidiert.

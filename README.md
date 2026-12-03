# University Internship Management (Java EE / Jakarta EE 10)

Two applications share one PostgreSQL database `esen_stages`:

| Application | Stack | Port | Role |
| --- | --- | --- | --- |
| `stages-app` | Tomcat 10.1, Servlets, JSP/JSTL, JPA/Hibernate 7, JAX-RS/Jersey | 8080 | Main MVC web app + JSON REST API |
| `stages-stats` | Spring Boot 3.5, Spring Data JPA | 8081 | Read-only statistics REST microservice |

## Architecture

`model` (5 JPA entities) -> `dao` (JpaUtil singleton, explicit transactions) -> `service` (business rules) -> `servlets` + `filters` + `rest` -> JSP/JSTL views under `WEB-INF/views`.

Business rules enforced in `InternshipService`: one approved internship per student for a period, `PENDING` on submission, only `ADMIN`/`TEACHER` can approve/reject, both an academic and a company supervisor are mandatory for approval. Passwords use BCrypt; successful login calls `request.changeSessionId()`; all POSTs use Post-Redirect-Get.

## Roles and workspace features

| Role | Permissions |
| --- | --- |
| `ADMIN` | Manage students and companies; create and manage all internships; approve/reject submissions; view all records and dashboards. |
| `TEACHER` | Read student/company directories; review, approve, and reject internships; view aggregate dashboards. Directory changes and new internship creation are restricted. |
| `STUDENT` | View their own profile and internships; submit internships for their linked student profile. They cannot browse other students' records, manage directories, or review submissions. |

These rules are enforced on the server for both the web routes and `/api` endpoints. The demo `student` login is linked to Mohamed Trabelsi. A fresh seed includes 14 Tunisian students, 5 local companies, 10 supervisors, 15 internships in different workflow states, and a separate account for each student. Student accounts use `student123`; `teacher` and `teacher2` use `teacher123`; the admin uses `admin123`. These are development-only credentials and should be changed or disabled before deployment. The workspace includes a student-specific dashboard/profile, filter-aware CSV export, and a light/dark theme switch that remembers the browser preference. The statistics service remains read-only and returns aggregated counts.

## Setup

```bash
psql -U postgres -c "CREATE USER esen WITH PASSWORD 'esen2026';"
psql -U postgres -c "CREATE DATABASE esen_stages OWNER esen;"
psql -U esen -d esen_stages -f stages-app/src/main/resources/db/schema.sql
psql -U esen -d esen_stages -f stages-app/src/main/resources/db/seed.sql  # optional; safe to rerun
```

Run the seed command again to add the expanded sample data to an existing database; it avoids duplicate demo records.

Database settings can be overridden with environment variables `DB_URL`, `DB_USER`, `DB_PASSWORD`, `DB_DRIVER`, `DB_DIALECT`, `DB_DDL`.

Build and test:

```bash
cd stages-app && mvn clean verify
cd ../stages-stats && mvn clean verify
```

Static CSS and theme-script URLs use the `assetVersion` context parameter in `stages-app/src/main/webapp/WEB-INF/web.xml`. Increment it whenever those assets change so browsers fetch the new files.

For browser end-to-end tests, start both services with the demo database seeded, then run:

```bash
cd e2e
npm ci
npx playwright install chromium
npm test
```

The browser suite checks login, role boundaries, student profile and internship flows, directory create/delete, theme persistence, responsive layouts, and statistics updates. It creates uniquely named records and removes them after each run. Override `STAGES_BASE_URL` or `STATS_BASE_URL` when the services use non-default URLs.

Run:

```bash
cp stages-app/target/stages-app.war $CATALINA_HOME/webapps/
$CATALINA_HOME/bin/catalina.sh run
java -jar stages-stats/target/stages-stats-1.0-SNAPSHOT.jar
```

Web: `http://localhost:8080/stages-app/login`
Demo logins: `admin/admin123` (ADMIN), `teacher/teacher123` and `teacher2/teacher123` (TEACHER), and named student accounts such as `student/student123` (Mohamed) or `sara/student123`.
The JSON API uses the authenticated web session; sign in before calling `/api` routes.

## Endpoints

App A (`/stages-app/api`): `GET|POST /conventions`, `GET|PUT|DELETE /conventions/{id}`, `PUT /conventions/{id}/approve`; optional filters `?program=3BIS&status=APPROVED`.
App B: `GET /stats/conventions-par-statut` (alias `/stats/by-status`), `/stats/by-program?status=APPROVED`, `/stats/by-company`, `/stats/approved-count`.

Import `stages-app/postman/Stages-API.postman_collection.json` for ready-made requests.

## Verification performed

- `mvn clean verify`: tests in both applications, including role-policy, student scoping, business rules, REST resources, BCrypt auth, and statistics endpoints with H2.
- `mvn clean package`: WAR and executable Spring Boot JAR build successfully.
- Static checks: no JSP scriptlets, all view files under `WEB-INF/views`, all dynamic output escaped with `<c:out>`, `sendRedirect` used after writes.

## Phase mapping

1. Design, Maven project, PostgreSQL schema, `persistence.xml`, `JpaUtil`, `JpaListener`.
2. Entities, DAOs, PRG servlets, JSP/JSTL views, `AuthFilter` with RBAC.
3. Business service with parameterized JPQL, JAX-RS CRUD API, BCrypt/session fixation protection, Spring Boot statistics service.
4. Automatic demo data (`DataInitializer`), SQL seed, Postman collection, automated scenario tests.
5. WAR packaging, startup order and oral-defense checklist documented above.

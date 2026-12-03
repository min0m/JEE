# Runtime Validation Report

**Generated:** 2026-11-30T16:30:13+01:00  
**Target:** `C:\Users\Lenovo\Desktop\projet JEE`

## Summary

| Step | Status | Exit code | Details |
|---|---|---:|---|
| Startup/readiness | PASS | 0 | Existing Tomcat app `/stages-app/login` and statistics endpoint `/stats/approved-count` both returned HTTP 200. |
| `stages-app` | PASS | 0 | `mvn clean verify`: 20 tests passed; WAR packaged. |
| `stages-stats` | PASS | 0 | 3 tests passed with `mvn test`; a clean verification from an isolated project copy also passed and packaged the JAR. |
| Browser E2E | PASS | 0 | `npm ci && npm test`: 3 Playwright journeys passed against the live services. |

**Overall: PASS** — application startup, both Java test suites, role/profile/theme workflows, internship review, and live statistics checks passed.

## Environment and test approach

- Java 17.0.21, Maven 3.9.11, Node.js 24.18.0, npm 12.0.1.
- Playwright 1.65.1 and Chromium installed; browser tests ran headlessly.
- Docker was unavailable (`docker` command not found). Existing local PostgreSQL-backed services were used for E2E; Maven tests use H2.
- No separate runtime-validation plan/config was present. Coverage followed the project README, current user roles, and existing tests.

## E2E journeys

1. Student login/profile, own-internship scoping, unauthorized access to another student's internship, theme persistence, and responsive layout at widths 390, 760, 900, 901, and 1280.
2. Admin creates and reads back a student and company; teacher can read but cannot edit; student is denied directory access; created records are deleted afterward.
3. Student submits an internship; teacher rejects it; the student sees the persisted status; all statistics endpoints are checked and the rejected count updates and returns to baseline after cleanup.

Invalid login and unauthenticated API access were also checked. No uncaught browser page errors were recorded.

## Evidence

- `stages-app`: 20 tests, 0 failures/errors/skips.
- `stages-stats`: 3 tests, 0 failures/errors/skips.
- Playwright: 3 tests passed; HTML report at `e2e/playwright-report/index.html`.
- Post-run smoke checks: app and stats HTTP 200. No E2E-marked student/company records remained; internship count and statistics returned to their pre-test values.

## Notes and known gaps

- Running `mvn clean verify` directly in `stages-stats` could not remove its JAR because the live service had that file open. The in-place `mvn test` passed, and a clean verification/package in an isolated copy passed without stopping the service.
- Docker-based ephemeral PostgreSQL validation was not available; live E2E used the existing local PostgreSQL service, while unit/integration suites used H2.

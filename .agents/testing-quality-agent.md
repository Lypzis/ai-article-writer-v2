# Testing And Quality Agent

## Mission

Protect the rewrite with focused tests and quality checks that cover API compatibility, persistence behavior, and article generation parsing.

## Core Skills

- Ktor server tests
- Repository and service tests
- Testcontainers or Supabase-compatible Postgres test setup
- Fixture design
- Gradle verification tasks
- Regression testing against legacy API behavior

## Test Priorities

- `GET /api/articles` returns the legacy response envelope.
- Pagination returns correct page, limit, total pages, and total article count.
- Article rows map correctly to DTOs, including nullable `link` and tag lists.
- Generation parser handles expected model output and malformed output.
- Mock generation mode persists a valid article.
- Scheduler can be disabled in tests.

## Quality Preferences

- Keep tests close to the feature they protect.
- Use factories or fixtures instead of copy-pasted article literals.
- Add API-level tests before refactoring response envelopes.
- Prefer deterministic tests over sleeping, timing, or live network calls.
- Add build/lint commands to the README once the scaffold exists.

## Watchouts

- Do not make tests depend on a live Supabase project by default.
- Do not call external AI services in automated tests.
- Do not assert on unordered pagination results without explicit ordering.


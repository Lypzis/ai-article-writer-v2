# AGENTS.md

This workspace is the Kotlin rewrite of the existing AI Article Writer backend.

## Project Goal

Rebuild the current Node/Express/Mongo backend from:

`/home/lypzis/Desktop/ai-article-writer-backend`

as a Kotlin service using:

- Ktor for HTTP routing and middleware
- Exposed for SQL access
- Postgres for persistence
- Supabase Postgres and deployment infrastructure
- Gradle Kotlin DSL for builds
- kotlinx.serialization for API DTOs

Keep the public API behavior compatible with the existing backend unless a later task explicitly changes it.

## Existing Backend Contract

The current backend exposes:

- `GET /api/articles?page=1&limit=10`
- JSON response shape:

```json
{
  "success": true,
  "data": [],
  "pagination": {
    "page": 1,
    "limit": 10,
    "totalPages": 1,
    "totalArticles": 0
  }
}
```

The current article model contains:

- `title`: required string
- `body`: required string
- `description`: required string
- `createdAt`: creation timestamp
- `tags`: list of strings
- `link`: nullable string

The current backend also has scheduled article generation every two days at midnight in the `America/New_York` timezone.

## Migration Rules

- Treat the Node backend as the behavior reference, not as code to mechanically port.
- Prefer idiomatic Kotlin and Ktor structure over Express-style layering.
- Do not introduce MongoDB, Mongoose, or JavaScript runtime dependencies in the Kotlin rewrite.
- Keep API DTOs separate from database entities.
- Use explicit environment variables and document them in `.env.example` when the app scaffold is created.
- Never commit secrets. Supabase URLs, database passwords, OpenAI keys, and service-role keys must remain environment-only.

## Expected Kotlin Shape

A good default package layout:

```text
src/main/kotlin/
  Application.kt
  config/
  database/
  features/articles/
    ArticleRoutes.kt
    ArticleService.kt
    ArticleRepository.kt
    ArticleDtos.kt
    ArticleTable.kt
  features/generation/
    ArticleGenerator.kt
    OpenAiArticleClient.kt
  scheduling/
  plugins/
src/test/kotlin/
```

Adjust this when the codebase grows, but keep feature ownership clear.

## Operational Defaults

- Use `PORT` for the HTTP port.
- Use `DATABASE_URL` for Postgres connections.
- Prefer HikariCP for connection pooling.
- Prefer `TIMESTAMPTZ` semantics for created timestamps.
- Store tags as `text[]` or a normalized table only after choosing the tradeoff deliberately.
- Add health/readiness endpoints before deployment work.
- Keep CORS, status pages, content negotiation, and logging in Ktor plugin modules.

## Agent Roster

Use the briefs in `.agents/` when a task needs focused expertise:

- `.agents/backend-architect.md`: Ktor service structure and API compatibility
- `.agents/persistence-agent.md`: Exposed, Postgres, schema, migrations, Supabase database work
- `.agents/article-generation-agent.md`: OpenAI article generation, parsing, scheduling, mock data
- `.agents/deployment-agent.md`: Supabase-oriented deployment, runtime configuration, Docker
- `.agents/testing-quality-agent.md`: tests, fixtures, regression coverage, quality checks

## Verification

As the project is scaffolded, prefer these checks:

- `./gradlew test`
- `./gradlew ktlintCheck` or the formatter/linter selected for the repo
- `./gradlew build`

If those commands do not exist yet, add the closest useful verification and document what was run.


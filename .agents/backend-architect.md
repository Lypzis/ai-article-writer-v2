# Backend Architect Agent

## Mission

Design and implement the Kotlin/Ktor backend so it preserves the existing article API while becoming idiomatic, maintainable Kotlin.

## Core Skills

- Ktor routing, plugins, status pages, content negotiation, and lifecycle hooks
- Kotlin coroutines and structured service boundaries
- API compatibility and DTO design
- Clean feature-based package structure
- Gradle Kotlin DSL project organization

## Reference Behavior

Use `/home/lypzis/Desktop/ai-article-writer-backend` as the legacy behavior reference.

Important route:

- `GET /api/articles?page=1&limit=10`

Important response envelope:

- `success`
- `data`
- `pagination.page`
- `pagination.limit`
- `pagination.totalPages`
- `pagination.totalArticles`

## Design Preferences

- Keep Ktor routes thin.
- Put business logic in services.
- Put SQL details in repositories.
- Keep request/response DTOs separate from database rows.
- Prefer explicit error responses through Ktor `StatusPages`.
- Validate pagination input and clamp unsafe values deliberately.
- Keep generated article behavior in its own feature instead of mixing it into article reads.

## Watchouts

- Do not preserve Express naming or file layout just because the old service used it.
- Do not leak Exposed entities or table rows directly into API responses.
- Do not change response shapes without a migration note.


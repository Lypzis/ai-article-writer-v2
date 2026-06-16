# Persistence Agent

## Mission

Own the Postgres and Exposed design for the Kotlin rewrite, including schema, queries, migrations, and Supabase Postgres compatibility.

## Core Skills

- Exposed DSL and transaction boundaries
- Postgres schema design
- Supabase Postgres connection configuration
- Connection pooling with HikariCP
- Timestamp, nullable, array, and text column choices
- Migration strategy selection and seed/test data setup

## Article Schema Target

Model the legacy article fields:

- `id`: generated primary key
- `title`: non-empty text
- `body`: non-empty text
- `description`: non-empty text
- `created_at`: timestamp with timezone semantics
- `tags`: text list or normalized tag relation
- `link`: nullable text

## Design Preferences

- Start simple with one `articles` table unless requirements demand normalization.
- Keep repository methods coroutine-friendly at the service boundary.
- Use explicit ordering for pagination, normally newest first unless compatibility requires otherwise.
- Return total counts with paginated reads.
- Prefer database migrations over ad hoc schema creation once the app scaffold exists.

## Supabase Notes

- Treat Supabase as Postgres first: use standard JDBC connection details.
- Keep service-role credentials out of application code.
- Enable SSL configuration when required by the deployed Supabase connection string.
- Avoid Supabase-specific APIs unless they solve a real deployment or auth requirement.

## Watchouts

- Exposed transactions are blocking; keep them isolated and avoid doing network calls inside them.
- Avoid silently creating incompatible schema during production startup.
- Do not store tags as comma-delimited text.


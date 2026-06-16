# Infrastructure

## What Needs To Be Installed

Required:

- Docker Engine or Docker Desktop
- Docker Compose plugin

Optional:

- Supabase CLI, if we want the full local Supabase stack, migration commands, project linking, and database pushes
- JDK 21, only if running Ktor directly on the host instead of inside Docker
- Gradle, only if not using the Gradle wrapper or Docker build image

This machine already has Docker and Docker Compose. The Supabase CLI is not currently installed.

## Local Docker Setup

Create a local environment file:

```sh
cp .env.example .env
```

Start Postgres:

```sh
docker compose up -d postgres
```

Open a database shell:

```sh
docker compose exec postgres psql -U ai_article_writer -d ai_article_writer
```

Optional database UI:

```sh
docker compose --profile tools up adminer
```

Adminer will be available at `http://localhost:8081`.

After the Ktor Gradle project exists, run the app container with:

```sh
docker compose --profile app up --build app
```

## Supabase Fit

Supabase is the deployment target for Postgres and database tooling. The Ktor service itself is a JVM HTTP service, so it needs a container-capable runtime such as Fly.io, Render, Railway, Google Cloud Run, AWS, or another JVM/container host.

Supabase Edge Functions are TypeScript/Deno functions, not JVM/Ktor services. If we want to keep Kotlin and Ktor, the clean architecture is:

- Ktor API deployed as a container
- Supabase Postgres as the production database
- Supabase CLI for migrations and local Supabase parity when useful

## Environment Variables

Core runtime variables:

- `PORT`
- `DATABASE_URL`
- `DATABASE_USER`
- `DATABASE_PASSWORD`

Article generation variables:

- `USE_MOCK_DATA`
- `ENABLE_ARTICLE_SCHEDULER`
- `ARTICLE_SCHEDULER_TIMEZONE`
- `OPEN_AI_ENGINE_URL`
- `OPEN_AI_MODEL`
- `OPEN_AI_KEY`

Production Supabase credentials must stay out of source control. Put them in the deployment platform's secret manager.


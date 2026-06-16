# AI Article Writer V2

AI Article Writer is a Kotlin/Ktor API for storing, listing, and generating programming articles.

It runs locally with Dockerized Postgres, exposes a Swagger UI for quick endpoint testing, and can use either deterministic mock article generation or an OpenAI-compatible chat completion provider.

## Stack

- Kotlin/JVM 21
- Ktor 3
- Exposed
- Postgres
- HikariCP
- kotlinx.serialization
- Docker Compose for local Postgres

## Local Setup

Start Postgres:

```sh
make infra-up
```

Run tests:

```sh
./gradlew test
```

Run the API:

```sh
./gradlew run
```

The API runs at:

```text
http://localhost:8080
```

The deployed Fly.io API runs at:

```text
https://ai-article-writer-blue-dust-9394.fly.dev
```

## Endpoints

Health:

```sh
curl http://localhost:8080/health
```

Readiness:

```sh
curl http://localhost:8080/ready
```

Swagger UI:

```text
http://localhost:8080/swagger
```

OpenAPI YAML:

```text
http://localhost:8080/openapi.yaml
```

List articles:

```sh
curl 'http://localhost:8080/api/articles?page=1&limit=10'
```

Generate and persist a mock article:

```sh
curl -X POST http://localhost:8080/api/articles/generate
```

## Environment

Copy the example file for local development:

```sh
cp .env.example .env
```

By default, `USE_MOCK_DATA=true`, so no OpenAI key is required locally.

Set these when you want live AI generation:

- `USE_MOCK_DATA=false`
- `OPEN_AI_ENGINE_URL`
- `OPEN_AI_MODEL`
- `OPEN_AI_KEY`

## Notes

For local development, the app creates the required tables on startup:

- `articles`
- `article_tags`

For production, use Fly.io for the Ktor API and Supabase Postgres for persistence. Before relying on production data, move startup schema creation into explicit database migrations.

## Fly.io Supabase Secrets

Set production database secrets with:

```sh
fly secrets set -a ai-article-writer-blue-dust-9394 \
  DATABASE_URL='jdbc:postgresql://db.lbpwhgwjdbaclurroxad.supabase.co:5432/postgres?sslmode=require' \
  DATABASE_USER='postgres' \
  DATABASE_PASSWORD='REPLACE_WITH_SUPABASE_DB_PASSWORD'
```

Deploy with:

```sh
fly deploy -a ai-article-writer-blue-dust-9394
```

# Deployment Agent

## Mission

Prepare the Kotlin/Ktor service for deployment with Supabase-backed Postgres and production-ready runtime configuration.

## Core Skills

- Docker image design for JVM/Ktor apps
- Gradle build packaging
- Supabase project configuration for Postgres-backed services
- Runtime environment variables
- Health checks, logging, and production readiness

## Deployment Preferences

- Provide a minimal Dockerfile using a Gradle build stage and a slim JVM runtime stage.
- Bind Ktor to `0.0.0.0`.
- Read `PORT` from the environment.
- Read `DATABASE_URL` from the environment.
- Add health and readiness routes before wiring deployment checks.
- Keep local development and deployed configuration separate.

## Supabase Notes

- Use Supabase Postgres as the database target.
- Document all required Supabase settings and secrets in deployment docs.
- Do not hard-code project refs, database passwords, anon keys, or service-role keys.
- If deployment requires platform-specific Supabase behavior, verify it before encoding assumptions.

## Watchouts

- Do not ship development-only mock generation unless it is intentionally enabled by environment.
- Do not expose stack traces or secret-bearing error messages in production responses.
- Do not rely on local timezone defaults for scheduled jobs.


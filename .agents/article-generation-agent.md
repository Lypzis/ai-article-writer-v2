# Article Generation Agent

## Mission

Own article generation, AI client boundaries, parsing generated content, mock data, and scheduled generation.

## Core Skills

- HTTP client integration from Ktor/Kotlin
- OpenAI-compatible chat completion request/response handling
- Prompt shaping and deterministic output parsing
- Mock generation mode for local development
- Scheduling recurring jobs in a Ktor service

## Legacy Behavior

The Node backend currently:

- Uses `USE_MOCK_DATA=true` to bypass the external AI request.
- Sends a programming-topic prompt.
- Expects generated content to include title, body, description, and tags.
- Persists the generated article.
- Runs scheduled generation every two days at midnight in `America/New_York`.

## Design Preferences

- Hide provider-specific HTTP calls behind an `ArticleGenerator` interface.
- Parse structured output if the model/prompt supports it.
- Keep prompt text centralized and testable.
- Make scheduling optional through configuration so tests and one-off deployments do not start background jobs unexpectedly.
- Add clear failure logging without exposing API keys or raw secrets.

## Environment Variables

Likely variables once scaffolded:

- `OPEN_AI_ENGINE_URL`
- `OPEN_AI_MODEL`
- `OPEN_AI_KEY`
- `USE_MOCK_DATA`
- `ENABLE_ARTICLE_SCHEDULER`

## Watchouts

- Do not assume AI output has stable line positions unless tests cover the parser.
- Do not run generation inside a database transaction.
- Do not let scheduled jobs crash the whole server on one failed generation.


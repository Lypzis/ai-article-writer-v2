.PHONY: env infra-up infra-down infra-logs db-shell db-reset app-up

env:
	cp -n .env.example .env

infra-up:
	docker compose up -d postgres

infra-down:
	docker compose down

infra-logs:
	docker compose logs -f postgres

db-shell:
	docker compose exec postgres psql -U $${POSTGRES_USER:-ai_article_writer} -d $${POSTGRES_DB:-ai_article_writer}

db-reset:
	docker compose down -v
	docker compose up -d postgres

app-up:
	docker compose --profile app up --build app


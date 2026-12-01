# Auth service

Spring Boot authentication service for Enterprise Helpdesk. It stores BCrypt password hashes and provides JWT access tokens.

## Endpoints

- `POST /auth/register` — creates an account and returns an access token.
- `POST /auth/login` — signs in and returns an access token.

Request body for both endpoints:

```json
{
  "email": "agent@example.com",
  "password": "at-least-8-characters"
}
```

## Run locally

1. At the repository root, run `docker compose up -d auth-postgres`.
2. From this folder, run `..\ticket-service\gradlew.bat -p . bootRun`.

The service starts at `http://localhost:8083`. The project currently reuses the repository's existing Gradle wrapper from `ticket-service`.

## Environment variables

Set these before deployment:

- `AUTH_DB_URL`, `AUTH_DB_USERNAME`, `AUTH_DB_PASSWORD`
- `AUTH_JWT_SECRET` — unique Base64-encoded secret of at least 32 bytes
- `AUTH_JWT_EXPIRATION_MS` — token lifetime in milliseconds (defaults to one hour)

## Test

From the repository root:

```powershell
.\ticket-service\gradlew.bat -p .\auth-service test
```

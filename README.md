# Enterprise Helpdesk

<<<<<<< Updated upstream
## Local environment

The repository root contains `.env.example`. Copy it to `.env` if you do not
already have one, then set your local `POSTGRES_PASSWORD`. Keep values unquoted.
The real `.env` is ignored by Git.

```bash
test -f .env || cp .env.example .env
```

Windows PowerShell:

```powershell
if (!(Test-Path .env)) { Copy-Item .env.example .env }
```

Each service explicitly imports the root `.env` as Spring properties. It works
when the working directory is either the repository root or the service folder.
OS environment variables and `SPRING_DATASOURCE_*` overrides take precedence.
No dotenv dependency is required.

## Start the database

From the repository root:

```bash
docker compose up -d --wait postgres
```

This starts a dedicated Helpdesk PostgreSQL instance at `127.0.0.1:15432`.
It creates `ticket_db`, `auth_db`, and `notification_db`. Database contents remain
in the `pgdata` volume when the container restarts. Other PostgreSQL instances
on ports 5432 or 5433 are not changed.

The image runs initialization scripts only for a new data directory. To create
any missing additional service databases in an existing volume, run:

```bash
docker compose exec postgres sh /docker-entrypoint-initdb.d/01-init-databases.sh
```

Changing `POSTGRES_PASSWORD` in `.env` does not reset a role password in an
existing PostgreSQL data volume. Keep the configured credentials aligned with
that database instance.

## Run a service

For example, from the repository root:

```bash
cd ticket-service
sh ./gradlew bootRun
```

Windows PowerShell:
=======
Enterprise Helpdesk is a small microservice-based support-ticket application. It includes a Vue 3 user interface, a ticket API, JWT-based authentication, and a notification-service foundation.

## Services

| Component | Technology | Default URL / port | Purpose |
| --- | --- | --- | --- |
| `frontend` | Vue 3 + Vite | `http://localhost:5173` | Sign-in, registration, and ticket management UI |
| `ticket-service` | Spring Boot + JPA | `http://localhost:8081` | Creates, lists, updates, and deletes tickets |
| `auth-service` | Spring Boot + JPA + Spring Security | `http://localhost:8083` | Registers users, verifies BCrypt passwords, and issues JWT access tokens |
| `notification-service` | Spring Boot | `http://localhost:8082` | Reserved for notification delivery features |
| PostgreSQL | PostgreSQL 17 | `5432` / `5433` with Docker | Persistent application storage |

## Prerequisites

- Java 25
- Node.js 24+ and npm
- PostgreSQL 17, either installed locally or started with Docker Desktop
- Docker Desktop only if you use the provided Compose database containers

## Quick start

### 1. Start PostgreSQL

With Docker Desktop running:

```powershell
docker compose up -d
```

This starts:

- `ticket_db` at `localhost:5432`
- `auth_db` at `localhost:5433`

The local development credentials are `postgres` / `1234`.

If PostgreSQL is installed locally on port `5432`, create the required databases instead:

```powershell
createdb -U postgres ticket_db
createdb -U postgres auth_db
```

When both databases use the local server at port `5432`, set this before starting the auth service:

```powershell
$env:AUTH_DB_URL = 'jdbc:postgresql://localhost:5432/auth_db'
```

### 2. Run the ticket service
>>>>>>> Stashed changes

```powershell
cd ticket-service
.\gradlew.bat bootRun
```

<<<<<<< Updated upstream
Port 8081 is already occupied in this workspace, so Ticket Service defaults to
18081 through `.env`. Run the other services from their folders in separate
terminals:

| Service | HTTP port | Database |
| --- | --- | --- |
| ticket-service | 18081 | ticket_db |
| notification-service | 8082 | notification_db |
| auth-service | 8083 | auth_db |

The project currently targets Java 25, as configured in each service's Gradle
build file. JPA settings in `.env.example` match the existing development setup.

Check the ticket service:

```bash
curl http://localhost:18081/tickets/health
```

A `password authentication failed` error means the credentials were rejected by
the PostgreSQL instance at the configured host and port. Resolve that connection
before addressing any subsequent Hibernate dialect/metadata error.

## Search tickets

`GET /tickets/search?title=Learn` searches for the supplied text anywhere in a
ticket title, ignoring case. Do not add an extra slash before `search` or put
quotes around the query value. Leading and trailing whitespace is trimmed.

The endpoint returns HTTP 200 with a JSON array of matching `TicketResponse`
objects. Multiple tickets may match, including tickets with duplicate titles.
No matches returns `[]`. Missing, empty or whitespace-only `title` returns
HTTP 400. This replaces the original single exact-title response.

Restart Ticket Service after changing its Java source. For example:

```bash
sh ./gradlew bootRun
```

## Register, log in and submit a ticket

Start PostgreSQL, then run `sh ./gradlew bootRun` from both `auth-service` and
`ticket-service` in separate terminals. Open Ticket Service's root URL in your
browser (for example `http://localhost:8085/` when `TICKET_SERVICE_PORT=8085`).
The page has registration, login, ticket submission and your ticket list.
The auth URL follows `AUTH_SERVICE_PORT`; use `AUTH_SERVICE_URL` to override it.
Tokens are kept in browser memory and cleared on logout/reload. Login expires
in one hour by default; there is no refresh-token endpoint.

| Service | Endpoint | Request / result |
| --- | --- | --- |
| Auth | `POST /auth/register` | `{ "username": "student1", "email": "student1@example.com", "password": "ChooseAStrongPassword" }` → 201 user `{id,username,email}` |
| Auth | `POST /auth/login` | `{ "username": "student1", "password": "ChooseAStrongPassword" }` → 200 `{accessToken,tokenType,expiresIn,user}` |
| Auth | `GET /auth/me` | Bearer token → current active user |
| Ticket | `POST /tickets` | Bearer token + `{ "title": "Cannot access course", "description": "Please help me sign in" }` → 201 ticket, initially OPEN |
| Ticket | `GET /tickets` | Bearer token → your tickets only |
| Ticket | `GET /tickets/search?title=Learn` | Bearer token → matching tickets belonging to you; no matches `[]` |
| Ticket | `GET /tickets/{id}` | Bearer token → your ticket; another user's ticket is 404 |
| Ticket | `PATCH /tickets/{id}` / `PATCH /tickets/{id}/delete` | Bearer token → update/delete your own ticket only |

Use `Authorization: Bearer <accessToken>` on authenticated requests. Public
registration always creates role USER, active and not deleted; client-supplied
roles/owner IDs are never trusted. Passwords are BCrypt hashes and never appear
in user responses or JWT claims. Usernames and emails are trimmed/lowercased;
login uses username. Passwords are 8–64 characters and at most 72 UTF-8 bytes.
Duplicate username/email returns 409; invalid input 400; invalid credentials,
inactive/deleted users, missing/invalid/expired tokens return 401.

Both services validate HS256 signatures, issuer, audience and expiry using
`JWT_SECRET` (base64, at least 32 random bytes), `JWT_ISSUER` and `JWT_AUDIENCE`.
Generate a local secret with `openssl rand -base64 32` and put it in the ignored
root `.env`; keep the same value for both services. Do not commit it. Use HTTPS
outside local development. `AUTH_ALLOWED_ORIGINS` is a comma-separated allowlist
for the browser portal; defaults include the configured localhost ticket port.
Access tokens remain usable until expiry after logout/account deactivation;
`/auth/me` additionally checks the current account state. Existing tickets with
no `created_by` are left untouched and are not exposed as a user's own tickets.
This step implements login and submission; Kafka notifications and the gateway
remain separate phases of the blueprint.
=======
Check it at `http://localhost:8081/tickets/health`.

### 3. Run the auth service

From the repository root:

```powershell
.\ticket-service\gradlew.bat -p .\auth-service bootRun
```

The auth service is available at `http://localhost:8083`.

### 4. Run the Vue frontend

```powershell
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`. Register an account or sign in, then manage tickets from the dashboard.

Vite proxies frontend calls to the local services:

- `/api/*` → ticket service (`8081`)
- `/auth-api/*` → auth service (`8083`)

## API

### Authentication

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/auth/register` | Creates a user and returns a JWT access token |
| `POST` | `/auth/login` | Authenticates a user and returns a JWT access token |

Authentication request body:

```json
{
  "email": "agent@example.com",
  "password": "at-least-8-characters"
}
```

### Tickets

| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/tickets/health` | Ticket service health message |
| `GET` | `/tickets` | Lists all tickets |
| `GET` | `/tickets/{id}` | Gets one ticket |
| `POST` | `/tickets` | Creates a ticket |
| `PATCH` | `/tickets/{id}` | Updates ticket fields or status |
| `PATCH` | `/tickets/{id}/delete` | Deletes a ticket |

Example create-ticket payload:

```json
{
  "title": "Printer is offline",
  "description": "The printer in Finance does not respond.",
  "status": "OPEN"
}
```

Allowed UI ticket statuses are `OPEN`, `IN_PROGRESS`, `RESOLVED`, and `CLOSED`.

## Configuration

### Auth service

| Variable | Purpose |
| --- | --- |
| `AUTH_DB_URL` | PostgreSQL JDBC URL |
| `AUTH_DB_USERNAME` | Database username |
| `AUTH_DB_PASSWORD` | Database password |
| `AUTH_JWT_SECRET` | Base64-encoded signing secret, at least 32 bytes |
| `AUTH_JWT_EXPIRATION_MS` | JWT lifetime in milliseconds; default: `3600000` |

Set a unique `AUTH_JWT_SECRET` before deploying. The checked-in value is suitable only for local development.

### Frontend

For separately hosted services, create `frontend/.env.local`:

```env
VITE_TICKET_API_URL=https://api.example.com
VITE_AUTH_API_URL=https://auth.example.com
```

## Tests and build checks

Run these from the repository root unless otherwise indicated:

```powershell
# Auth service unit tests
.\ticket-service\gradlew.bat -p .\auth-service test

# Ticket service tests
.\ticket-service\gradlew.bat test

# Frontend API-client tests
cd frontend
npm test

# Frontend production build
npm run build
```

## Project layout

```text
enterprise_helpdesk/
├── auth-service/           # User registration, password hashing, JWT tokens
├── ticket-service/         # Ticket CRUD API
├── notification-service/   # Notification service foundation
├── frontend/               # Vue 3/Vite interface
├── docker-compose.yml      # PostgreSQL containers for local development
└── runtime-logs/           # Local process logs, created only when services are run
```

## Production notes

- Use managed PostgreSQL or secure database credentials; do not retain the local defaults.
- Use a unique, securely stored `AUTH_JWT_SECRET`.
- Serve the Vue `dist/` output through a web server or CDN.
- Configure CORS or an API gateway when the frontend and APIs are hosted on different origins.
- The current Vue client sends its JWT as a Bearer token; add JWT validation to downstream services before exposing ticket endpoints publicly.
>>>>>>> Stashed changes

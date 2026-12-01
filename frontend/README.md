# Enterprise Helpdesk frontend

Vue 3/Vite frontend for the Ticket Service.

## Run locally

1. Start PostgreSQL, the Spring ticket service on port `8081`, and the auth service on port `8083`.
2. From this directory, run `npm install` and then `npm run dev`.
3. Open `http://localhost:5173`.

Vite proxies `/api/*` to the ticket service and `/auth-api/*` to the auth service. For separately deployed APIs, set `VITE_TICKET_API_URL` and `VITE_AUTH_API_URL` to their base URLs.

## Checks

Run `npm test` for the API client tests and `npm run build` for a production build.

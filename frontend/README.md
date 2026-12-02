# Enterprise Helpdesk frontend

Start the three Spring services using the [project setup](../README.md).
Run `npm ci` and `npm run dev` in this directory and open http://127.0.0.1:5174.

Register with a username and email, then sign in with your username.
The board and Notifications panel update every five seconds while visible.
The dev server reads the configured service ports from the root `.env`.
A production web server must route `/auth-api/`, `/api/`, and
`/notification-api/notifications` to their corresponding services with
the frontend prefix removed. The notification ingestion endpoint is internal.

Run `npm test` and `npm run build` to check the client.

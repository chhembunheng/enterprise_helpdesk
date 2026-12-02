# Auth service

The service registers users, signs them in, and validates the current account.
Run PostgreSQL and configure the shared JWT settings as described in the [project README](../README.md).
From this directory, run `bash gradlew bootRun`.

| Endpoint | Request | Response |
| --- | --- | --- |
| POST /auth/register | username, email, password | User profile (201) |
| POST /auth/login | username, password | Bearer access token and profile |
| GET /auth/me | Bearer access token | Current user profile |

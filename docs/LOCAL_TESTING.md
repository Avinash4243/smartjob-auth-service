# Local Testing Guide

This guide shows two easy ways to run and test the authentication API (register and login).

## Option A: Run with H2 (in-memory)

Use the `dev` profile to run with an in-memory H2 database—no external DB required.

### Run
- Maven:
  - `SPRING_PROFILES_ACTIVE=dev mvn spring-boot:run`
- Or with a packaged JAR:
  - `SPRING_PROFILES_ACTIVE=dev java -jar target/*.jar`

The app starts on http://localhost:8080. H2 console (optional) is at http://localhost:8080/h2-console.

### Test endpoints

- Register:
  ```
  curl -X POST http://localhost:8080/api/auth/register \
    -H "Content-Type: application/json" \
    -d '{ "username": "alice", "password": "S3cretPass!" }'
  ```

- Login:
  ```
  curl -X POST http://localhost:8080/api/auth/login \
    -H "Content-Type: application/json" \
    -d '{ "username": "alice", "password": "S3cretPass!" }'
  ```

Expected: register returns a success message; login returns a JSON object with a `token`.

- JWKS (public key):
  ```
  curl http://localhost:8080/.well-known/jwks.json
  ```

## Option B: Run with Docker Compose (Postgres)

This runs a Postgres database and the app container together.

### Run

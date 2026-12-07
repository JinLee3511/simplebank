# SimpleBank

A small bank backend where money must never be lost or created by accident, even under concurrent transfers.

**Status:** project setup is done; the features below are not built yet.

## Planned
- Customers and accounts
- Deposits, withdrawals and transaction history
- Transfers that stay correct under concurrency
- Double-entry bookkeeping basics and interest

## Tech stack
Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL 16, Flyway, Gradle

## Run locally
1. Start PostgreSQL on port 5432 and create a database named `simplebank`.
2. Copy `.env.example` to `.env` and set your PostgreSQL password.
3. Run `./gradlew bootRun`.

---
Built while studying, with AI-assisted review.

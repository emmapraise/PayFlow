# PayFlow

A payment platform built as microservices with Java 25, Spring Boot, Kafka and PostgreSQL. It is a learning project and a work in progress.

## What exists today

| Folder | Port | Database |
| --- | --- | --- |
| `auth` | 8081 | `payflow_auth_db` |
| `account` | 8082 | `payflow_account_db` |
| `payment` | 8083 | `payflow_payment_db` |

Known gaps: `account` does not currently build from the command line, account and payment endpoints have no authentication yet, and payments stop once funds are reserved. Do not deploy it with real data.

## Running locally

You need PostgreSQL (user `postgres`) and Kafka on `localhost:9092`. Set these first:

```bash
export DB_PASSWORD='your-postgres-password'
export JWT_SECRET="$(openssl rand -base64 32)"   # used by auth
```

Then, inside a service folder:

```bash
./mvnw spring-boot:run
```

## Target architecture

This is the design the project is heading towards, not what is built yet.

![Target architecture](docs/target-architecture.png)

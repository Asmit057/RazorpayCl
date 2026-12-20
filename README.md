# Razorpay Clone

A payment gateway backend modelled on Razorpay, built as a modular monolith with Spring Boot. Merchants sign up, create API keys, accept card, UPI and net banking payments, receive signed webhooks, and get paid out through a nightly settlement job.

Banks and payment networks are simulated. This is a learning project and does not move real money.

> Built while following the Razorpay clone course by **Anuj Kumar Sharma (Coding Shuttle)**, who wrote the original code.

## Features

- **Merchant accounts:** signup and login with JWT, and BCrypt-hashed passwords
- **API keys:** live and test keys, with secrets stored as hashes and a 24-hour grace period after rotation
- **Orders and payments:** an explicit state machine, an audit log of transitions, and pessimistic row locks
- **Payment methods:** card, UPI and net banking, each behind its own adapter and processor
- **Card vault:** card numbers are swapped for tokens and stored with AES-GCM envelope encryption
- **Idempotency:** repeated requests replay the first response from Redis
- **Rate limiting:** fixed window, sliding window, sliding window with Lua, and token bucket
- **Outbox pattern:** events are saved with the business data, then published to Kafka
- **Webhooks:** HMAC-SHA256 signatures, retries with backoff, and a dead letter table
- **Settlements:** a nightly batch on virtual threads that deducts a 2% fee plus 18% GST on the fee

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.0.6 (Web MVC, Data JPA, Security, Validation) |
| Database | PostgreSQL 18 |
| Cache, rate limits, retry queue | Redis 7 |
| Messaging | Apache Kafka |
| Auth | JJWT 0.12.6, BCrypt |
| Code generation | Lombok, MapStruct |
| Build | Maven (wrapper included) |

## Architecture

```mermaid
flowchart LR
    M[Merchant] -->|JWT| MER[merchant module]
    M -->|API key| PAY[payment module]
    M -->|API key| VAULT[vault module]
    PAY -->|card token| VAULT
    PAY -->|data and outbox row| DB[(PostgreSQL)]
    DB -->|outbox poller, every 5s| K[[Kafka]]
    K --> OPS[operations module]
    OPS <-->|retry queue| R[(Redis)]
    OPS -->|signed webhook| M
```

| Module | Responsibility |
|---|---|
| `common` | Shared entities, enums, errors, idempotency, rate limiting, encryption |
| `merchant` | Signup, login, API keys, webhook configuration, security filters |
| `payment` | Orders, payments, state machine, gateway adapters, outbox |
| `vault` | Card tokenization and encrypted card storage |
| `operations` | Webhook delivery, dead letters, settlements |

### Payment lifecycle

```mermaid
stateDiagram-v2
    [*] --> CREATED
    CREATED --> AUTHORIZING
    CREATED --> CANCELLED
    AUTHORIZING --> AUTHORIZED
    AUTHORIZING --> FAILED
    AUTHORIZING --> CANCELLED
    AUTHORIZED --> CAPTURING
    AUTHORIZED --> AUTH_EXPIRED
    CAPTURING --> CAPTURED
    CAPTURING --> AUTHORIZED: capture failed
    CAPTURED --> SETTLED
    CAPTURED --> PARTIALLY_REFUNDED
    CAPTURED --> REFUNDED
    SETTLED --> PARTIALLY_REFUNDED
    PARTIALLY_REFUNDED --> REFUNDED
```

The state machine defines all of these transitions. Cancelling, expiring, refunding and settling a payment are not triggered by any code yet.

## Getting started

### Prerequisites

- JDK 25
- Docker with Docker Compose

### 1. Clone the repository

```bash
git clone https://github.com/Asmit057/RazorpayCl.git
cd RazorpayCl
```

### 2. Start PostgreSQL, Redis and Kafka

```bash
docker compose -f services.docker-compose.yaml up -d
```

This also starts Confluent Control Center at http://localhost:9021.

### 3. Run the application

```bash
# Linux / macOS
sh mvnw spring-boot:run

# Windows
.\mvnw.cmd spring-boot:run
```

The API runs at http://localhost:8080. Hibernate creates the tables on first start.

## Configuration

The defaults in `src/main/resources/application.yaml` match the Docker Compose file. Override them with environment variables:

| Variable | Default | Purpose |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/razorpay-db` | Database URL |
| `DB_USER` | `anuj` | Database user |
| `DB_PASS` | `password` | Database password |
| `REDIS_HOST` | `localhost` | Redis host |
| `REDIS_PORT` | `6379` | Redis port |
| `REDIS_PASSWORD` | empty | Redis password |
| `KAFKA_BROKERS` | `localhost:29092` | Kafka bootstrap servers |
| `JWT_SECRETKEY` | development value | JWT signing key |
| `VAULT_MASTERKEY` | development value | Base64 AES key protecting the vault |

Set `app.rate-limit.method` to `fixed`, `sliding`, `sliding-lua` or `bucket` to choose the rate limiter.

> The JWT key and vault master key in `application.yaml` are public. Replace both before using this anywhere other than your own machine.

## API reference

| Method | Endpoint | Auth | Description |
|---|---|---|---|
| POST | `/v1/auth/signup` | None | Register a merchant |
| POST | `/v1/auth/login` | None | Get an access token |
| POST | `/v1/merchants/api-keys` | JWT | Create an API key |
| GET | `/v1/merchants/api-keys` | JWT | List API keys |
| POST | `/v1/merchants/api-keys/{keyId}/rotate` | JWT | Rotate a key's secret |
| POST | `/v1/merchants/webhooks` | JWT | Add a webhook |
| GET | `/v1/merchants/webhooks` | JWT | List webhooks |
| GET | `/v1/merchants/webhooks/{id}` | JWT | Get a webhook |
| PUT | `/v1/merchants/webhooks/{id}` | JWT | Update a webhook |
| DELETE | `/v1/merchants/webhooks/{id}` | JWT | Delete a webhook |
| POST | `/v1/vault/tokenize` | API key | Exchange card details for a token |
| POST | `/v1/orders` | API key | Create an order |
| POST | `/v1/payments` | API key | Start a payment |
| POST | `/v1/payments/{paymentId}/capture` | API key | Capture an authorized payment |

- **JWT:** send `Authorization: Bearer <token>`.
- **API key:** use HTTP Basic auth, with the key ID as the username and the secret as the password.
- **Idempotency:** add `X-Idempotency-Key: <unique value>` to a POST or PUT request to make retries safe. Responses are kept for 24 hours.

### Example

```bash
# 1. Register, then log in to get an access token
curl -X POST http://localhost:8080/v1/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"name":"Demo Store","email":"owner@example.com","password":"password123","businessName":"Demo Store","businessType":"PROPRIETORSHIP"}'

curl -X POST http://localhost:8080/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"owner@example.com","password":"password123"}'

# 2. Create an API key. The secret is shown only once
curl -X POST http://localhost:8080/v1/merchants/api-keys \
  -H "Authorization: Bearer <accessToken>" \
  -H "Content-Type: application/json" \
  -d '{"environment":"TEST"}'

# 3. Create an order for INR 500.00. Amounts are in paise
curl -X POST http://localhost:8080/v1/orders \
  -u "<keyId>:<keySecret>" \
  -H "Content-Type: application/json" \
  -H "X-Idempotency-Key: order-001" \
  -d '{"amount":{"amountUnits":50000,"currency":"INR"},"receipt":"receipt-001"}'

# 4. Pay for the order with UPI
curl -X POST http://localhost:8080/v1/payments \
  -u "<keyId>:<keySecret>" \
  -H "Content-Type: application/json" \
  -d '{"orderId":"<orderId>","method":"UPI","methodDetails":{"vpa":"demo@okaxis"}}'
```

For a card payment, call `/v1/vault/tokenize` first, then send `"method":"CARD"` with `"methodDetails":{"token":"<token>"}`.

### Simulating failures

| Method | Value | Result |
|---|---|---|
| Card | `4000000000000002` | `CARD_DECLINED` |
| Card | `4000000000000069` | `CARD_EXPIRED` |
| UPI | `fail@okaxis` | `UPI_REJECTED` |
| Net banking | `BANK_CODE_FAIL` as `bank` | `BANK_REJECTED` |

## Webhooks

Each delivery is a JSON POST containing `event` and `payload`. The `X-Razorpay-Signature` header carries the HMAC-SHA256 signature, made with the secret returned when the webhook was created.

Failed deliveries are retried after 1 minute, 5 minutes, 30 minutes, 2 hours, 8 hours and 24 hours. After seven failed attempts the event moves to the dead letter table.

## Current limitations

- The bank callback simulator's schedule is commented out in `BankCallbackSimulator`, so new payments stay in `AUTHORIZING`.
- New merchants start as `PENDING_KYC`. There is no endpoint to activate them, and settlements only cover `ACTIVE` merchants.
- Settled payments are not marked as settled, so a later run would include them again.
- Settlement events are published to `settlement.events`, but the webhook consumer listens to `settlements.events`.
- The API key revoke endpoint is mapped to the literal path `/keyId` instead of `/{keyId}`.
- `WALLET` exists as a payment method but has no adapter.

## Roadmap

The refund flow is next. The `Refund` entity and `RefundStatus` enum already exist. Still to build:

- [ ] `RefundStateMachine` and `RefundEvent`
- [ ] `RefundRepository`
- [ ] `RefundService` and its implementation
- [ ] `RefundProcessor`, a scheduled job for pending refunds
- [ ] `RefundController`
  - `POST /v1/payments/{paymentId}/refund`
  - `GET /v1/payments/refunds/{refundId}`

## Credits

Original project and course by **Anuj Kumar Sharma**, [Coding Shuttle](https://www.codingshuttle.com).

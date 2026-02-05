# Wallet Service

Spring Boot 3 REST service for wallet operations with PostgreSQL and Liquibase.

## API

### Apply operation
`POST /api/v1/wallet`

```json
{
  "walletId": "11111111-1111-1111-1111-111111111111",
  "operationType": "DEPOSIT",
  "amount": 1000
}
```

### Get balance
`GET /api/v1/wallets/{walletId}`

## Concurrency strategy

- `SELECT ... FOR UPDATE` (`PESSIMISTIC_WRITE`) on wallet row during updates.
- Updates are transactional and serialized per wallet ID, preventing race conditions under high RPS.
- Locking conflicts are mapped to `409 CONFLICT` with a stable error response instead of generic 5xx.

## Error format

```json
{
  "code": "INSUFFICIENT_FUNDS",
  "message": "Insufficient funds for wallet: ...",
  "timestamp": "2026-01-01T00:00:00Z"
}
```

## Run locally

```bash
mvn clean package
docker compose up --build
```

## Configuration (no rebuild required)

Environment variables:
- `APP_PORT`
- `POSTGRES_DB`
- `POSTGRES_USER`
- `POSTGRES_PASSWORD`
- `POSTGRES_PORT`
- `DB_URL`, `DB_USER`, `DB_PASSWORD` (inside container)

## Tests

```bash
mvn test
```

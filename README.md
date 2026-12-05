# Ledger Service

Razão contábil de dupla entrada (double-entry ledger) com foco em consistência, idempotência e observabilidade.

## Problema

## Arquitetura

## Decisões (ADRs)

- [ADR-001: Representação monetária](docs/adr/001-representacao-monetaria.md)
- [ADR-002: Idempotency-Key](docs/adr/002-idempotency-key.md)
- [ADR-003: Saldo em Conta](docs/adr/003-saldo-da-conta.md)

## Como rodar

1. `docker compose up -d` (Postgres na porta **5439**)
2. `./mvnw spring-boot:run`

## Testes

## Trade-offs e próximos passos

# purchases-bff

Backend For Frontend service for the purchase tracking system. Acts as a single API gateway for the React frontend, orchestrating gRPC microservices.

## Tech stack

**Kotlin** · [Spring Boot](https://spring.io/projects/spring-boot) · [WebFlux](https://docs.spring.io/spring-framework/reference/web/webflux.html) · [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) · [gRPC](https://grpc.io/) · [Keycloak](https://www.keycloak.org/) · [Resilience4j](https://github.com/resilience4j/resilience4j) · [OpenTelemetry](https://opentelemetry.io/)

## Purpose

This service provides a REST API for the React frontend to manage purchases. It handles:

- **Authentication** — validates JWT tokens locally via Keycloak JWKS
- **Orchestration** — forwards requests to backend microservices via gRPC
- **Resilience** — circuit breakers on all gRPC calls, timeouts via gRPC deadlines
- **Mapping** — converts between REST DTOs and gRPC protobuf messages

## Architecture

```
React (FE)  ──HTTP──→  purchases-bff  ──gRPC──→  Microservices
```

The BFF receives HTTP requests from the frontend and communicates with backend microservices via gRPC.

The BFF is **stateless** and **non-blocking** (WebFlux + Coroutines). It contains no domain logic — only orchestration and data mapping.

## API

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/v1/purchases` | Create purchase |
| `GET` | `/api/v1/purchases/{id}` | Get purchase |
| `GET` | `/api/v1/purchases` | List with pagination |
| `PATCH` | `/api/v1/purchases/{id}` | Partial update |
| `DELETE` | `/api/v1/purchases/{id}` | Delete |

All endpoints require `Authorization: Bearer <jwt>`.

Swagger UI: `http://localhost:8080/swagger-ui.html`

## Quick start

```bash
# Start everything (Keycloak + services + BFF)
docker compose up --build

# Check health
curl http://localhost:8080/actuator/health
```

## Configuration

| Variable | Default | Description |
|----------|---------|-------------|
| `SERVER_PORT` | `8080` | HTTP port |
| `GRPC_PURCHASE_SERVICE_HOST` | `purchase-service` | gRPC host |
| `GRPC_PURCHASE_SERVICE_PORT` | `9090` | gRPC port |
| `JWT_JWK_SET_URI` | Keycloak URL | JWKS endpoint |

Secrets only via env vars — never in config files.

---

## License

This project is licensed under [GPL v3](LICENSE).

## Security

Report vulnerabilities via [GitHub Security Advisories](https://github.com/bazhinilya/purchases-bff/security/advisories/new).
See the full [Security Policy](SECURITY.md).

## Contributing

Please read [CONTRIBUTING.md](CONTRIBUTING.md) before submitting PRs.

## Code of Conduct

Please read [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).


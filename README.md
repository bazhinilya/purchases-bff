# purchases-bff


Backend For Frontend service for the purchase tracking system. Acts as a single API gateway for the React frontend, orchestrating gRPC microservices.

## Tech stack

[![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-purple.svg)](https://kotlinlang.org)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License: GPL-3.0](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE)
[![WebFlux](https://img.shields.io/badge/WebFlux-6.2.0-blue.svg)](https://docs.spring.io/spring-framework/reference/web/webflux.html)
[![Kotlin Coroutines](https://img.shields.io/badge/Coroutines-1.10-blue.svg)](https://kotlinlang.org/docs/coroutines-overview.html)
[![gRPC](https://img.shields.io/badge/gRPC-1.69.0-lightgrey.svg)](https://grpc.io/)
[![Keycloak](https://img.shields.io/badge/Keycloak-26.0.7-87268e.svg)](https://www.keycloak.org/)
[![Resilience4j](https://img.shields.io/badge/Resilience4j-2.3.0-lightgrey.svg)](https://github.com/resilience4j/resilience4j)
[![OpenTelemetry](https://img.shields.io/badge/OpenTelemetry-1.47.0-7788a4.svg)](https://opentelemetry.io/)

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


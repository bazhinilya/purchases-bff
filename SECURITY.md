# Security Policy

## Supported Versions

| Version | Supported          |
| ------- | ------------------ |
| 0.0.x   | :white_check_mark: |

## Reporting a Vulnerability

Please report security vulnerabilities by opening a [private GitHub issue](https://docs.github.com/en/code-security/security-advisories/guidance-on-reporting-and-writing-information-about-vulnerabilities/privately-reporting-a-security-vulnerability).

We will acknowledge receipt within 48 hours and provide a timeline for the fix.

## Security Practices

- JWT validation via local JWKS — no sync calls to Keycloak per request
- Secrets only via environment variables
- No hardcoded credentials
- Non-root user in Docker container
- gRPC channel uses `usePlaintext()` — acceptable in containerized environments with network policies

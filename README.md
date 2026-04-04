# AuthPlex Spring Boot Demo

Spring Boot 3.2 application demonstrating OAuth2 resource server integration with AuthPlex IAM.

## Quick Start

```bash
# Run with Maven
./mvnw spring-boot:run

# Or with Docker Compose
docker compose up
```

## Endpoints

### Public (no auth required)
| Method | Path                  | Description        |
|--------|-----------------------|--------------------|
| POST   | /api/auth/register    | Register user      |
| POST   | /api/auth/login       | Login              |
| POST   | /api/auth/logout      | Logout             |
| POST   | /api/auth/otp/request | Request OTP        |
| POST   | /api/auth/otp/verify  | Verify OTP         |
| POST   | /api/auth/password/reset | Reset password  |

### Authenticated
| Method | Path                   | Description               |
|--------|------------------------|---------------------------|
| GET    | /api/profile           | Current user profile      |
| GET    | /api/profile/permissions | User permissions list   |

### Permission-gated
| Method | Path               | Required Authority |
|--------|--------------------|--------------------|
| GET    | /api/protected/data  | data:read          |
| POST   | /api/protected/data  | data:write         |

### Agent (M2M)
| Method | Path              | Required Authority |
|--------|-------------------|--------------------|
| GET    | /api/agent/token  | super_admin (role) |
| GET    | /api/agent/status | data:read          |

### Admin
| Method | Path          | Required Role  |
|--------|---------------|----------------|
| *      | /api/admin/** | super_admin    |

### Actuator
| Path              | Description |
|-------------------|-------------|
| /actuator/health  | Health check (includes AuthPlex status) |
| /actuator/info    | App info    |
| /actuator/metrics | Metrics     |

## Environment Variables

| Variable              | Default                  | Description            |
|-----------------------|--------------------------|------------------------|
| AUTHPLEX_ISSUER       | http://localhost:8080     | JWT issuer URI         |
| AUTHPLEX_JWK_SET_URI  | http://localhost:8080/jwks| JWKS endpoint          |
| AUTHPLEX_BASE_URL     | http://localhost:8080     | AuthPlex base URL      |
| AUTHPLEX_TENANT_ID    | default                  | Default tenant ID      |
| AUTHPLEX_CLIENT_ID    | my-app                   | OAuth2 client ID       |
| AUTHPLEX_CLIENT_SECRET|                          | OAuth2 client secret   |

## AI Agent / M2M Authentication

The `AgentAuthService` handles client_credentials token management for service-to-service calls:

```java
@Autowired
AgentAuthService agentAuth;

// Get cached token (auto-refreshes before expiry)
String token = agentAuth.getAccessToken();

// Or create an authenticated WebClient for downstream calls
WebClient client = agentAuth.authenticatedClient("https://api.example.com").build();
Map response = client.get().uri("/data").retrieve().bodyToMono(Map.class).block();
```

The JWT includes:
- `sub` = client_id (agent identity)
- `permissions` = granted scopes
- `endpoints` = allowed API paths (if configured)

## Architecture

- **SecurityConfig**: OAuth2 resource server with JWT validation against AuthPlex JWKS
- **AuthPlexJwtConverter**: Maps `roles` claim to `ROLE_xxx` authorities, `permissions` to direct authorities
- **TenantContextFilter**: Extracts tenant ID from JWT `tid` claim or `X-Tenant-ID` header
- **AuthPlexClient**: WebClient-based HTTP client for AuthPlex API
- **AgentAuthService**: Client credentials token management for M2M/agent authentication
- **AuthPlexHealthIndicator**: Actuator health check for AuthPlex connectivity

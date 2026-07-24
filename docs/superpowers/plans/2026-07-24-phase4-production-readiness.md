# Phase 4 — Production & Multi-Instance Readiness Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Remove hardcoded values, enable horizontal backend scaling, secure secrets, add health checks.

**Architecture:** Nginx upstream load balancing, configuration externalized via environment variables, secrets moved to `.env`, Actuator health endpoint.

**Tech Stack:** Nginx, Spring Boot Actuator, Docker Compose, .env

## Global Constraints

- No hardcoded `localhost` in production configuration
- All secrets via environment variables (never in docker-compose.yml inline)
- `KC_HOSTNAME_STRICT: "true"` for production Keycloak
- Nginx must support multiple backend instances

---

### Task 1: Externalize issuer-uri and keycloak admin URL

**Files:**
- Modify: `backend/src/main/resources/application.yaml`
- Test: N/A (config change)

- [ ] **Step 1: Change issuer-uri to use env var**

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: ${KEYCLOAK_ISSUER_URI:http://localhost:8081/realms/mamae-contente}
```

- [ ] **Step 2: Change keycloak admin server-url to use env var**

```yaml
keycloak:
  admin:
    server-url: ${KEYCLOAK_ADMIN_URL:http://localhost:8081}
```

- [ ] **Step 3: Commit**

```bash
git add backend/src/main/resources/application.yaml
git commit -m "fix: externalize KEYCLOAK_ISSUER_URI and KEYCLOAK_ADMIN_URL"
```

---

### Task 2: Add Spring Boot Actuator health endpoint

**Files:**
- Modify: `backend/pom.xml` (if actuator not present)
- Test: N/A

- [ ] **Step 1: Check if actuator is in pom.xml**

```bash
cd backend && Select-String "actuator" pom.xml
```

- [ ] **Step 2: Add dependency if missing**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

- [ ] **Step 3: Expose health endpoint in application.yaml**

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health
  endpoint:
    health:
      show-details: never
```

- [ ] **Step 4: Commit**

```bash
git add backend/pom.xml backend/src/main/resources/application.yaml
git commit -m "feat: add Spring Boot Actuator health endpoint"
```

---

### Task 3: Move secrets from docker-compose.yml to .env

**Files:**
- Modify: `docker-compose.yml`
- Create: `.env.example`
- Test: N/A

- [ ] **Step 1: Create .env.example**

```bash
# Oracle Database
ORACLE_PASSWORD=changeme

# Keycloak
KC_DB_PASSWORD=changeme
KEYCLOAK_ADMIN_PASSWORD=admin123
KEYCLOAK_CLIENT_SECRET=changeme

# Cloudinary
CLOUDINARY_CLOUD_NAME=your_cloud_name
CLOUDINARY_API_KEY=your_api_key
CLOUDINARY_API_SECRET=your_api_secret

# Backend
KEYCLOAK_ISSUER_URI=http://localhost:8081/realms/mamae-contente
KEYCLOAK_ADMIN_URL=http://localhost:8081
```

- [ ] **Step 2: Update docker-compose.yml to use ${VAR} references**

Replace inline values:
```yaml
environment:
  - ORACLE_PASSWORD=${ORACLE_PASSWORD}
```
```yaml
  keycloak:
    environment:
      KC_DB_PASSWORD: ${KC_DB_PASSWORD}
      KEYCLOAK_ADMIN_PASSWORD: ${KEYCLOAK_ADMIN_PASSWORD}
```
```yaml
  backend:
    environment:
      - KEYCLOAK_CLIENT_SECRET=${KEYCLOAK_CLIENT_SECRET}
      - KEYCLOAK_ISSUER_URI=${KEYCLOAK_ISSUER_URI}
      - KEYCLOAK_ADMIN_URL=${KEYCLOAK_ADMIN_URL}
```

- [ ] **Step 3: Commit**

```bash
git add docker-compose.yml .env.example
git commit -m "fix: externalize secrets to .env file"
```

---

### Task 4: Configure Nginx upstream for multiple backends

**Files:**
- Modify: `nginx/conf.d/default.conf`
- Test: N/A

- [ ] **Step 1: Rewrite nginx config**

```nginx
upstream backend {
    server backend:8080;
    # Add more instances for multi-instance:
    # server backend2:8080;
    # server backend3:8080;
}

limit_req_zone $binary_remote_addr zone=api:10m rate=30r/s;

server {
    listen 80;
    server_name localhost;

    location / {
        limit_req zone=api burst=50 nodelay;
        proxy_pass http://backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_next_upstream error timeout invalid_header http_500 http_502 http_503;
    }

    client_max_body_size 10M;
}
```

- [ ] **Step 2: Commit**

```bash
git add nginx/conf.d/default.conf
git commit -m "feat: add upstream load balancing and rate limiting to nginx"
```

---

### Task 5: Harden Keycloak production config

**Files:**
- Modify: `docker-compose.yml`
- Test: N/A

- [ ] **Step 1: Add production Keycloak environment variables**

```yaml
  keycloak:
    environment:
      KC_HOSTNAME_STRICT: "true"
      KC_HOSTNAME: ${KEYCLOAK_HOSTNAME:localhost}
      KC_HTTP_ENABLED: "true"
      KC_DB: oracle
      KC_DB_URL: jdbc:oracle:thin:@oracle-db:1521/FREEPDB1
      KC_DB_USERNAME: system
      KC_DB_PASSWORD: ${KC_DB_PASSWORD}
      KEYCLOAK_ADMIN: admin
      KEYCLOAK_ADMIN_PASSWORD: ${KEYCLOAK_ADMIN_PASSWORD}
```

- [ ] **Step 2: Commit**

```bash
git add docker-compose.yml
git commit -m "fix: harden Keycloak production config (strict hostname, secrets via env)"
```

---

### Task 6: Update docker-compose.override.yml for dev parity

**Files:**
- Modify: `docker-compose.override.yml`
- Test: N/A

- [ ] **Step 1: Ensure override works with new env vars**

The override already exists and sets `KC_DB: dev-file` and removes Oracle deps. No changes needed unless new env vars cause issues.

- [ ] **Step 2: Verify dev startup works**

```bash
docker-compose up -d 2>&1
```
Expected: Keycloak starts in dev mode with H2.

- [ ] **Step 3: No commit needed (no changes)**

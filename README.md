# Harsh Kumar Banking Platform

A Java-based banking application built as a set of Spring Boot microservices. The platform demonstrates customer account, card, and loan APIs alongside service discovery, centralized configuration, API gateway security, asynchronous messaging, rate limiting, and observability.

**Maintainer:** Harsh Kumar  
**Java:** 21  
**Build:** Maven multi-module  
**Frameworks:** Spring Boot 4.1.2, Spring Cloud 2025.1.4

> **Project scope:** A microservices-based banking platform covering customer, account, card, and loan operations. It does not implement a complete core-banking ledger, payment rails, settlement, or production-grade inter-account transfers.

## Capabilities

- **Accounts service:** customer and account REST APIs.
- **Cards service:** card-related REST APIs.
- **Loans service:** loan-related REST APIs.
- **API Gateway:** centralized routing, JWT validation, role-based route authorization, and Redis-backed rate limiting.
- **Service discovery:** Eureka registry for service registration and lookup.
- **Centralized configuration:** Spring Cloud Config Server with configuration stored in the repository.
- **Asynchronous messaging:** Kafka-based communication events.
- **Observability:** Spring Actuator, Micrometer/Prometheus metrics, OpenTelemetry, and Grafana LGTM.
- **Deployment resources:** Docker Compose and Kubernetes manifests.
- **API collection:** Postman collection for exercising the exposed endpoints.

## Technology stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Application framework | Spring Boot 4.1.2 |
| Distributed application components | Spring Cloud 2025.1.4 |
| Build | Maven Wrapper 3.9.11 |
| Service discovery | Netflix Eureka |
| API gateway | Spring Cloud Gateway |
| Authentication | OAuth 2.0 Resource Server, JWT, Keycloak |
| Rate limiting | Redis |
| Messaging | Apache Kafka, Spring Cloud Stream |
| Service-to-service calls | OpenFeign |
| API documentation | springdoc-openapi |
| Metrics and monitoring | Actuator, Micrometer, Prometheus, Grafana LGTM, OpenTelemetry |
| Containerization and orchestration | Docker, Docker Compose, Kubernetes |

## Repository structure

```text
banking-platform/
├── pom.xml
├── mvnw / mvnw.cmd
├── services/
│   ├── accounts/
│   ├── cards/
│   └── loans/
├── platform/
│   ├── configserver/
│   ├── eurekaserver/
│   ├── gatewayserver/
│   └── message/
├── libraries/
│   └── common/
├── infrastructure/
│   ├── docker/
│   └── kubernetes/
├── observability/
│   └── grafana/
├── docs/
│   ├── architecture/
│   └── postman/
├── scripts/
└── .env.example
```

## Architecture overview

The API Gateway is the external HTTP entry point on port `8072`. It routes requests to the Accounts, Cards, and Loans services. Those services register with Eureka on port `8070`. Accounts uses OpenFeign to retrieve card and loan information when assembling customer details.

The Accounts service publishes communication events through Spring Cloud Stream and Kafka. The Message service consumes those events and publishes completion events. Config Server on port `8071` serves the checked-in configuration using the native profile by default.

The Gateway validates Keycloak-issued JWTs, applies role checks to the service routes, and uses Redis for rate limiting. Actuator and Micrometer expose application health and metrics; OpenTelemetry exports telemetry to the LGTM observability stack.

See [`docs/architecture/overview.md`](docs/architecture/overview.md) for the architecture diagram.

## Prerequisites

- JDK 21
- Docker Engine and Docker Compose v2
- Internet access for the first Maven Wrapper and dependency download
- Optional: IntelliJ IDEA or another Java IDE with Maven support

Check the installed Java version:

```bash
java -version
```

## Build and test

Run the full Maven build and test suite from the repository root:

```bash
./mvnw clean verify
```

On Windows PowerShell or Command Prompt:

```bat
mvnw.cmd clean verify
```

To build and test the Accounts service together with its reactor dependencies:

```bash
./mvnw -pl services/accounts -am clean verify
```

## Run locally with Docker Compose

1. Create a local environment file:

   ```bash
   cp .env.example .env
   ```

   On Windows, copy `.env.example` to `.env` using File Explorer or PowerShell.

2. Set a non-default `KEYCLOAK_ADMIN_PASSWORD` in `.env`. The sample values are intended only for local development.
3. Build the application images:

   ```bash
   ./scripts/build-images.sh
   ```

   On Windows:

   ```bat
   scripts\build-images.cmd
   ```

4. Start the services and supporting infrastructure:

   ```bash
   docker compose --env-file .env -f infrastructure/docker/docker-compose.yml up -d
   ```

5. Check service status and logs:

   ```bash
   docker compose --env-file .env -f infrastructure/docker/docker-compose.yml ps
   docker compose --env-file .env -f infrastructure/docker/docker-compose.yml logs -f accounts
   ```

Stop the environment:

```bash
docker compose --env-file .env -f infrastructure/docker/docker-compose.yml down
```

To also delete the named volumes and local Keycloak/Grafana data:

```bash
docker compose --env-file .env -f infrastructure/docker/docker-compose.yml down -v
```

### Local endpoints

| Component | URL |
|---|---|
| API Gateway | http://localhost:8072 |
| Eureka dashboard | http://localhost:8070 |
| Config Server | http://localhost:8071 |
| Accounts Swagger UI | http://localhost:8080/swagger-ui/index.html |
| Cards Swagger UI | http://localhost:9000/swagger-ui/index.html |
| Loans Swagger UI | http://localhost:8090/swagger-ui/index.html |
| Keycloak | http://localhost:7080 |
| Grafana / LGTM | http://localhost:3000 |
| Kafka host listener | localhost:9092 |
| Redis | localhost:6379 |

The service Swagger endpoints are intended for local development. Direct calls to ports `8080`, `9000`, and `8090` bypass Gateway JWT authorization. Use the Gateway for normal API requests, and do not expose the service ports publicly.

## Configure Keycloak authorization

The Gateway validates JWTs using the configured Keycloak realm's JWK endpoint. The role converter reads realm roles from the `realm_access.roles` claim.

For the sample route authorization rules:

1. Open Keycloak at `http://localhost:7080` and sign in using the credentials configured in `.env`.
2. Create or select a realm. If you do not use the `master` realm, configure the Gateway JWK URL for the selected realm.
3. Create the realm roles `ACCOUNTS`, `CARDS`, and `LOANS`.
4. Create a test user, assign the required realm roles, and configure a client/token flow for local testing.
5. Obtain an access token and include it in requests to the Gateway:

   ```http
   Authorization: Bearer <token>
   ```

Health and info endpoints are public. The service route prefixes require the corresponding role; other unmatched Gateway routes require authentication.

## API routes

The Gateway exposes these route prefixes:

| Gateway route | Destination |
|---|---|
| `/banking/accounts/**` | Accounts service (`/api/**` after rewrite) |
| `/banking/cards/**` | Cards service (`/api/**` after rewrite) |
| `/banking/loans/**` | Loans service (`/api/**` after rewrite) |

Example requests (use a valid JWT with the required realm role):

```http
GET  http://localhost:8072/banking/accounts/api/contact-info
POST http://localhost:8072/banking/accounts/api/create
GET  http://localhost:8072/banking/cards/api/contact-info
GET  http://localhost:8072/banking/loans/api/contact-info
```

Import [`docs/postman/BankingPlatform.postman_collection.json`](docs/postman/BankingPlatform.postman_collection.json) into Postman to try the supplied requests. Review and replace sample customer data before using the collection outside a local sandbox.

## Kubernetes deployment

The manifests in `infrastructure/kubernetes` are intended for a cluster that can access the `banking-platform/*:local` images, such as a local Kind or Minikube cluster after the images have been loaded. For a remote cluster, push the images to a registry and update the image references.

Before applying the manifests:

1. Replace placeholder values in `02_secrets.yml` with non-demo credentials. Use an external secret manager for shared or production environments.
2. Verify the Keycloak JWK endpoint and image registry references in the ConfigMaps and service deployments.
3. Load or push the application images so the cluster can pull them.

Apply the manifests from the repository root in numerical order:

```bash
kubectl apply -f infrastructure/kubernetes/00_namespace.yml
kubectl apply -f infrastructure/kubernetes/01_configmaps.yml
kubectl apply -f infrastructure/kubernetes/02_secrets.yml
kubectl apply -f infrastructure/kubernetes/03_redis.yml
kubectl apply -f infrastructure/kubernetes/04_grafana-lgtm.yml
kubectl apply -f infrastructure/kubernetes/05_kafka.yml
kubectl apply -f infrastructure/kubernetes/06_keycloak.yml
kubectl apply -f infrastructure/kubernetes/07_configserver.yml
kubectl apply -f infrastructure/kubernetes/08_eurekaserver.yml
kubectl apply -f infrastructure/kubernetes/09_accounts.yml
kubectl apply -f infrastructure/kubernetes/10_loans.yml
kubectl apply -f infrastructure/kubernetes/11_cards.yml
kubectl apply -f infrastructure/kubernetes/12_message.yml
kubectl apply -f infrastructure/kubernetes/13_gateway.yml
```

Check the deployment:

```bash
kubectl get pods -n banking-platform
kubectl get services -n banking-platform
```

## Helm deployment

A Helm chart set is included at `infrastructure/helm/banking-platform`. It follows the same Eureka-based service-discovery architecture as this repository (unlike later reference-course revisions that replace Eureka with Spring Cloud Kubernetes Discovery Server). The umbrella chart deploys Redis, Grafana LGTM, Kafka, Keycloak, Config Server, Eureka, and all application services. Service images default to `banking-platform/<service>:local`, matching `scripts/build-images.sh`.

Build the images and install the default release:

```bash
./scripts/build-images.sh
cd infrastructure/helm/banking-platform
for d in eazybank-services/*/ eazybank-platform; do (cd "$d" && helm dependency build .); done
cd eazybank-platform
helm install banking-platform . --namespace banking-platform --create-namespace --set namespace.create=false
```

For QA or production overlays, use `values/values-qa.yaml` or `values/values-prod.yaml` and set `namespace.create=false` when the namespace is created with `--create-namespace` (avoids a duplicate Namespace resource on Helm 3). Render before installing with `helm template banking-platform .`. The charts use local `file://` dependencies and are intended to be used from this checkout layout.

## Configuration and operational considerations

- Config Server uses checked-in native configuration by default. To use a remote Git configuration repository, set `CONFIG_SERVER_PROFILE=git` and `CONFIG_GIT_URI` for the Config Server container. Supply any required encryption key through an environment variable or secret manager; do not commit it.
- Local service databases use in-memory H2. Data is lost when a service process stops. Configure a persistent database and migration tooling before using the platform for persistent workloads.
- The H2 console is disabled by default. Enable it only for local debugging.
- Application management endpoints are restricted to the configured health, info, and Prometheus endpoints. Do not expose management endpoints publicly without reviewing their security configuration.
- The sample Kafka broker is a single-node development setup and does not provide production replication or multi-zone resilience.
- The Kubernetes manifests are a development baseline. A real deployment requires appropriate ingress and TLS, network policies, resource sizing, persistent storage, secret management, image registry credentials, and production database services.
- Keycloak realm, client, role, and user provisioning is not automated by the Compose stack. Complete the setup steps before testing protected routes.
- The included tests do not constitute end-to-end validation of the complete distributed environment. Run the Maven build and test suite and verify the runtime stack in your target environment.

## License

This project is licensed under the Apache License 2.0. See [`LICENSE`](LICENSE) for the license terms and applicable notices.

# \# Order Service

# 

![CI](https://github.com/Venkatesha107/order-service/actions/workflows/ci.yml/badge.svg)

# 

# A Spring Boot REST API for placing and managing orders, backed by PostgreSQL. It ships as a slim Docker image and

# runs on Docker Compose or Kubernetes.

# 

# \## Features

# 

# \- \*\*REST API\*\* for orders: create, read, list and update.

# \- \*\*Idempotent create:\*\* `POST /orders` is keyed on the order id. Sending the same request again returns the existing

# &#x20; order with `200` instead of creating a duplicate. Sending different contents for an existing id returns `409 Conflict`.

# \- \*\*Optimistic locking:\*\* `PUT /orders/{id}` takes the `version` the client read. If the order changed in the

# &#x20; meantime, it returns `409` with the current order, so updates are never lost silently.

# \- \*\*Validation and consistent errors:\*\* Bean Validation on request DTOs, and one `@ControllerAdvice` that returns a

# &#x20; single error format (`ApiError`) for `400`, `404` and `409`.

# \- \*\*Server-side pricing\*\* by customer type. The client never sends the total.

# \- \*\*OpenAPI docs\*\* with Swagger UI.

# \- \*\*Health probes\*\* through Spring Boot Actuator (liveness and readiness).

# 

# \## Tech stack

# 

# Java 17 · Spring Boot 3.3 (Web, Data JPA, Validation, Actuator) · Hibernate · PostgreSQL 16 (H2 for quick local runs)

# · springdoc-openapi · JUnit 5, Mockito, `@WebMvcTest`, Testcontainers · Docker (multi-stage build, Alpine JRE,

# non-root user) · Docker Compose · Kubernetes

# 

# \## Run it

# 

# \### 1. Quick start (in-memory H2)

# 

# ```bash

# ./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run

# ```

# 

# \### 2. With PostgreSQL (Docker Compose)

# 

# ```bash

# docker compose up --build

# ```

# 

# The app waits for the database healthcheck before it starts. Data is kept in the `pgdata` volume

# (`docker compose down -v` removes it).

# 

# \### 3. On Kubernetes (tested on a local k3s cluster)

# 

# ```bash

# docker build -t order-service:4 .

# cp k8s/secret.example.yaml k8s/secret.yaml   # then set a real password

# kubectl apply -f k8s/

# kubectl port-forward service/order-service 8081:80

# ```

# 

# The manifests include:

# 

# \- \*\*Deployment:\*\* 2 replicas, with startup, readiness and liveness probes, memory and CPU requests, and a

# &#x20; zero-downtime rolling update.

# \- \*\*ClusterIP Service\*\* for the app.

# \- \*\*ConfigMap and Secret\*\* for configuration.

# \- \*\*PostgreSQL\*\* on a PersistentVolumeClaim.

# 

# In every mode the API is at `http://localhost:8081`, and Swagger UI is at

# `http://localhost:8081/swagger-ui.html`.

# 

# \## API

# 

# | Method | Path | Result |

# | --- | --- | --- |

# | `GET` | `/orders` | List all orders |

# | `GET` | `/orders/{id}` | `200` with the order, or `404` |

# | `POST` | `/orders` | `201` created · `200` replay of the same request · `400` invalid · `409` same id, different contents |

# | `PUT` | `/orders/{id}` | `200` updated · `404` not found · `409` stale version (body = the current order) |

# 

# ```bash

# curl -X POST localhost:8081/orders -H "Content-Type: application/json" \\

# &#x20; -d '{"id":300,"productId":"mouse","qty":3,"customerType":"PREMIUM"}'

# ```

# 

# The `http/` folder has more sample requests, including validation failures.

# 

# \## Tests

# 

# ```bash

# ./mvnw verify

# ```

# 

# \- \*\*`OrderControllerSliceTest`:\*\* web layer only (`@WebMvcTest` with a mocked service), covering the `400` `ApiError`

# &#x20; body and the JSON shape of an order.

# \- \*\*`OrderPostgresIT`:\*\* runs against a real PostgreSQL started by \*\*Testcontainers\*\* (needs Docker).

# \- \*\*`OrderQueryCountTest`:\*\* counts the SQL statements Hibernate runs, to catch N+1 queries.

# \- \*\*`VersionRaceTest`:\*\* two concurrent updates, where one fails with an optimistic-locking exception.

# \- \*\*`SelfInvocationTest`:\*\* shows that `@Transactional` is skipped when a bean calls its own method.

# 

# \## Project layout

# 

# ```

# src/main/java/com/venkat/orders   controllers, service, JPA entities and repositories, error handling

# src/test/java/...                 slice, integration (Testcontainers) and concurrency tests

# Dockerfile                        multi-stage build: Maven build, then Alpine JRE, runs as non-root

# docker-compose.yml                app + PostgreSQL with healthcheck and a named volume

# k8s/                              Deployment, Service, ConfigMap, Secret example, PostgreSQL + PVC

# http/                             sample request bodies

# ```

# 


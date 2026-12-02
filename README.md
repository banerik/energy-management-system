# Energy Management System

An event-driven microservices platform for smart energy metering, user and device administration, and hourly consumption monitoring. Built with Java 21, Spring Boot, React, PostgreSQL, RabbitMQ, and Traefik, and packaged with Docker Compose.

---

## Overview

The Energy Management System allows administrators to manage users and smart metering devices while giving clients a dedicated portal to monitor how much electricity their assigned devices consume over time.

Instead of relying on a single monolithic backend, the platform splits responsibilities across independent services that communicate both synchronously through an API gateway and asynchronously over a message broker:

- **API Gateway & Authentication:** Every request enters through **Traefik**, which routes traffic to the appropriate service and checks JSON Web Tokens (JWTs) via `auth-service` ForwardAuth before allowing access to protected endpoints.
- **User & Device Management:** `user-service` manages user profiles and roles (`ADMIN` and `CLIENT`), while `device-service` handles smart meter records, maximum hourly consumption thresholds, and device-to-user assignments.
- **Event-Driven Synchronization:** Each microservice has its own isolated PostgreSQL database. When users or devices are created, updated, assigned, or deleted, `user-service` and `device-service` publish synchronization events to a **RabbitMQ** topic exchange (`sync_exchange`). Downstream services subscribe to these events (`device_user_sync_queue` and `monitoring_sync_queue`) to maintain local reference tables without tightly coupled database calls.
- **Telemetry Ingestion & Hourly Aggregation:** A **Device Data Simulator** (available both as a Spring Boot runner and as a standalone Python script) produces realistic 10-minute smart meter readings (`timestamp`, `device_id`, `measurement_value`) and pushes them to `device_data_queue`. `monitoring-service` consumes those readings, aggregates them into hourly totals per device, and flags hours that exceed the device's configured limit.
- **Web Interface:** The **React** frontend provides admin tabs for managing users and devices and a client view where users can pick any assigned meter, browse dates, and inspect hourly energy usage charts.

---

## Architecture & Services

![Deployment Diagram](docs/deployment_diagram.png)

| Component | Port / Route | Role |
| :--- | :--- | :--- |
| **Frontend (React + Vite)** | `http://localhost/` | Admin & Client web portal |
| **Traefik Reverse Proxy** | `http://localhost:80` / `:8080` | Gateway routing, ForwardAuth middleware, and dashboard |
| **Auth Service** | `http://localhost/auth/swagger-ui.html` | Registration, login, BCrypt hashing, and JWT issuance/validation |
| **User Service** | `http://localhost/users/swagger-ui.html` | User CRUD and `sync.user` event publishing |
| **Device Service** | `http://localhost/devices/swagger-ui.html` | Device CRUD, user assignment, and `sync.device` event publishing |
| **Monitoring Service** | `http://localhost/monitoring/swagger-ui.html` | Measurement consumption, hourly aggregation, and daily chart API |
| **Device Data Simulator** | Docker profile `simulator` / `simulator.py` | Generates 10-minute energy readings into `device_data_queue` |
| **PostgreSQL (4 instances)** | `5432`–`5435` | Dedicated databases (`user_db`, `device_db`, `auth_db`, `monitoring_db`) |
| **RabbitMQ** | `5673` (AMQP) / `15673` (UI) | Message broker for telemetry and cross-service synchronization |

OpenAPI specifications for the core APIs are also available in [`docs/`](docs/).

---

## Getting Started

### 1. Configure Environment Variables

All credentials and signing keys are externalized via environment variables. Create a local `.env` file from the provided template and fill in your own values before starting the stack:

```bash
cp .env.example .env
```

In `.env`, set:
- `POSTGRES_USER` and `POSTGRES_PASSWORD`
- `RABBITMQ_USER` and `RABBITMQ_PASSWORD`
- `JWT_SECRET` (a random signing key of at least 32 characters)
- Optionally, `SEED_ADMIN_USERNAME` / `SEED_ADMIN_PASSWORD` and `SEED_CLIENT_USERNAME` / `SEED_CLIENT_PASSWORD` if you want `auth-service` to seed initial accounts on startup (otherwise you can register users via the UI or `/auth/register`)

### 2. Start the Platform

```bash
docker compose up -d --build
```

Once the containers are healthy, open `http://localhost/` in your browser.

### 3. Run the Device Data Simulator

Using Docker Compose (pass the target `DEVICE_ID` from `.env` or inline):

```bash
docker compose --profile simulator run --rm -e DEVICE_ID="<DEVICE_UUID>" -e SIMULATOR_DELAY_MS=50 device-data-simulator
```

Or run the Python simulator directly (requires `pika`):

```bash
RABBITMQ_USERNAME="<your_user>" RABBITMQ_PASSWORD="<your_password>" \
  python3 device-data-simulator/simulator.py --port 5673 --device-id "<DEVICE_UUID>" --delay 0.05
```

### 4. Stop the Platform

```bash
docker compose down
```

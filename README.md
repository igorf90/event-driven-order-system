# Event Driven Order System

Simple event-driven system with two Spring Boot services communicating through RabbitMQ.

## Services

* **order-api** - exposes `POST /orders` and publishes order events
* **inventory-service** - consumes order events and simulates stock reservation
* **RabbitMQ** - message broker

## Running the project

Requirements:

* Docker
* Docker Compose

Start the application with:

```bash
docker compose up --build
```

Order API is available at:

```text
http://localhost:8081
```

RabbitMQ management UI:

```text
http://localhost:15672
```

Credentials: `guest / guest`

## Example request

```json
{
  "orderId": "123",
  "itemId": "item-1",
  "quantity": 2
}
```

PowerShell:

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/orders" -Method Post -ContentType "application/json" -Body '{"orderId":"123","itemId":"item-1","quantity":2}'
```

Inventory service logs can be checked with:

```bash
docker compose logs -f inventory-service
```

Example successful processing:

```text
ACCEPTED: Order 123. Reserved 2 x item-1. Remaining stock: 8
```

## Initial inventory

* `item-1`: 10
* `item-2`: 5
* `item-3`: 0

Inventory is stored in memory and resets when the service restarts.


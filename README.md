# Event Driven Order System

Simple event-driven system with two Spring Boot services communicating through RabbitMQ.

## Services

- **order-api** - exposes `POST /orders` and publishes order events
- **inventory-service** - consumes order events and simulates stock reservation
- **RabbitMQ** - message broker

## Running the project

Requirements:

- Docker
- Docker Compose

Start everything with:

```bash
docker compose up --build
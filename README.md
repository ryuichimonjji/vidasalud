# VidaSalud

Sistema de atenciones medicas (DSY1107 – Desarrollo Cloud Native I). Microservicios Spring Boot + Angular, autenticacion con
Microsoft Entra ID (JWT), mensajeria con RabbitMQ y streaming con Kafka.

## Arquitectura

```
Angular (MSAL) --JWT--> ms-vidasalud-bff :8080 --JWT reenviado--> appointments :8081 --> PostgreSQL (cloud)
                                          |                           |--RabbitMQ--> notify :8082 (DLQ -> log)
                                          |                           '--Kafka-----> analytics :8084
                                          |--> kafka-admin    :8083  (Admin)
                                          '--> rabbitmq-admin :8085  (Admin)
```

| Servicio | Puerto | Roles permitidos |
|---|---|---|
| ms-vidasalud-bff | 8080 | segun ruta |
| ms-vidasalud-appointments | 8081 | Admin, Operador, Cliente |
| ms-vidasalud-notify | 8082 | (solo consume de RabbitMQ) |
| ms-vidasalud-kafka-admin | 8083 | Admin |
| ms-vidasalud-analytics | 8084 | Admin, Operador |
| ms-vidasalud-rabbitmq-admin | 8085 | Admin |
| frontend-vidasalud | 4200 | – |

Todos los microservicios con API REST (bff, appointments, analytics, kafka-admin, rabbitmq-admin) son *resource servers*:
validan firma, issuer, expiracion y audiencia del JWT y autorizan por el claim `roles`.

## Variables de entorno

| Variable | Usada por | Descripcion |
|---|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | appointments | PostgreSQL cloud (p. ej. `jdbc:postgresql://<endpoint-rds>:5432/vidasalud`) |
| `RABBITMQ_HOST` | appointments, notify, rabbitmq-admin | IP/host del cluster RabbitMQ |
| `KAFKA_BOOTSTRAP_SERVERS` | appointments, analytics, kafka-admin | `<ip>:9092,<ip>:9093,<ip>:9094` |
| `OIDC_ISSUER_URI`, `OIDC_AUDIENCES` | todos los servicios REST | Opcionales (hay valores por defecto del tenant) |
| `APPOINTMENTS_URL`, `ANALYTICS_URL`, `KAFKA_ADMIN_URL`, `RABBITMQ_ADMIN_URL` | bff | URLs internas |
| `CORS_ALLOWED_ORIGINS` | bff | Origen del frontend desplegado |

Reemplazar `ELASTIC_IP_RABBITMQ` / `ELASTIC_IP_BACKEND` si no se usan variables (ver `KAFKA.md`).

## Levantar la infraestructura

```bash
# PostgreSQL (o usar AWS RDS y solo definir DB_*)
docker compose -f ms-vidasalud-appointments/docker/docker-compose-postgres.yml up -d
# Cluster RabbitMQ (2 nodos)
docker compose -f ms-vidasalud-rabbitmq-admin/docker/docker-compose.yml up -d
# Kafka: 3 Zookeeper + 3 brokers, y Kafka UI (:8090)
docker compose -f ms-vidasalud-kafka-admin/docker/docker-compose-kafka.yml up -d
docker compose -f ms-vidasalud-kafka-admin/docker/docker-compose-kafka-ui.yml up -d
```

Orden de arranque de servicios: kafka-admin → rabbitmq-admin → analytics → notify → appointments → bff → frontend (`npm start`).

## Pruebas

```bash
cd ms-vidasalud-<servicio> && ./mvnw test      # backend (no requieren brokers levantados)
cd frontend-vidasalud && npm test              # frontend
```

## Roles (App Roles en Entra ID)

`Admin` (todo, incluye administracion de Kafka/RabbitMQ), `Operador` (atenciones + analitica), `Cliente` (atenciones).

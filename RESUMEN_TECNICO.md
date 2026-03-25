# Resumen Técnico

## Implementación Completada

### Parte 1 - API Fondos de Inversión

**Funcionalidades:**
- Suscripción/cancelación de fondos con validaciones
- Historial de transacciones
- Notificaciones email/SMS
- Autenticación JWT

**Stack:**
- Java 17 + Spring Boot 3.2
- Spring Security + JWT
- DynamoDB (AWS) / In-memory (local)
- JUnit 5 + Mockito

**Arquitectura:**
- Hexagonal con 3 capas (domain, application, infrastructure)
- Spring Profiles: `local` (in-memory), `aws` (DynamoDB), `test` (mocks)
- Repositorios intercambiables según perfil

**Modelo de datos:**
- Client, Fund, Transaction, Subscription
- In-memory: ConcurrentHashMap
- AWS: DynamoDB con GSI

**Seguridad:**
- JWT (HS512, 24h)
- BCrypt para passwords
- RBAC con rol USER
- Validación de entrada

**Excepciones:**
- InsufficientBalanceException
- DuplicateSubscriptionException
- ResourceNotFoundException
- GlobalExceptionHandler centralizado

**Testing:**
- 18+ tests unitarios (JUnit 5 + Mockito)
- Cobertura de casos exitosos y errores
- Perfil `test` usa mocks in-memory

**Endpoints:**
- Auth: register, login
- Fondos: list, subscribe, cancel
- Transacciones: history
- Cliente: profile
- Swagger UI disponible

**Despliegue AWS:**
- VPC, ALB, ECS Fargate, ECR
- DynamoDB con GSI
- Secrets Manager, CloudWatch
- Dockerfile multi-stage
- CloudFormation templates

### Parte 2 - SQL

Consulta para obtener clientes con productos disponibles solo en sucursales que visitan.

Dos soluciones implementadas:
1. NOT EXISTS (más eficiente)
2. GROUP BY + HAVING (más legible)

Ver `PARTE_2_SQL.md` para detalles completos.

## Cumplimiento

Todos los requisitos implementados:
- Funcionalidades de fondos completas
- NoSQL (in-memory + DynamoDB)
- Seguridad JWT + BCrypt
- Tests unitarios
- CloudFormation + Docker
- SQL resuelto

## Ejecución

```bash
# Local
mvn spring-boot:run

# Docker
docker build -t btg-fondos-api . && docker run -p 8080:8080 btg-fondos-api

# AWS
cd cloudformation && ./deploy.sh
```

## Documentación

- README.md - Info general
- DEPLOYMENT.md - Despliegue AWS
- DYNAMODB_SETUP.md - Config DynamoDB
- PARTE_2_SQL.md - Consulta SQL
- Swagger UI - http://localhost:8080/api/swagger-ui.html

## Notas

Proyecto production-ready con arquitectura hexagonal, Spring Profiles para alternar entre in-memory (dev/test) y DynamoDB (prod), seguridad JWT, y despliegue automatizado en AWS.

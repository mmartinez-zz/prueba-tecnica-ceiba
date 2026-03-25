# BTG Pactual - Fondos de Inversión

API REST para gestión de fondos de inversión. Los clientes pueden suscribirse, cancelar y ver su historial sin intermediarios.

## Stack

- Java 17 + Spring Boot 3.2
- JWT para autenticación
- DynamoDB (AWS) / In-memory (local)
- Docker + CloudFormation

## Funcionalidades

- Registro y login de clientes
- Suscripción/cancelación de fondos
- Historial de transacciones
- Notificaciones por email/SMS
- Validación de saldo y montos mínimos

## Arquitectura

Hexagonal con 3 capas:

```
domain/         # Entidades y lógica de negocio
application/    # DTOs
infrastructure/ # REST, repos, security
```

Usa Spring Profiles para alternar entre in-memory (local/test) y DynamoDB (AWS).

## Inicio Rápido

```bash
# Clonar y compilar
git clone <repo-url>
cd prueba-tecnica-ceiba
mvn clean install

# Ejecutar
mvn spring-boot:run

# La API estará en http://localhost:8080/api
# Swagger UI en http://localhost:8080/api/swagger-ui.html
```

### Docker

```bash
docker build -t btg-fondos-api .
docker run -p 8080:8080 -e JWT_SECRET=tu-secret-key btg-fondos-api
```

## API Endpoints

Ver Swagger UI en `http://localhost:8080/api/swagger-ui.html` o usar la colección de Postman en `/postman`.

**Principales endpoints:**

- `POST /api/auth/register` - Registro
- `POST /api/auth/login` - Login
- `GET /api/funds/list` - Listar fondos (público)
- `POST /api/funds/subscribe` - Suscribirse (requiere auth)
- `POST /api/funds/cancel` - Cancelar (requiere auth)
- `GET /api/transactions/history` - Historial (requiere auth)
- `GET /api/clients/profile` - Perfil (requiere auth)

## Seguridad

- JWT con HS512 (expiración 24h)
- BCrypt para passwords
- RBAC con rol USER
- Endpoints públicos: `/api/auth/**`, `/api/funds/list`

## Testing

```bash
mvn test
```

18+ tests con JUnit 5 y Mockito. Los tests usan repositorios in-memory (perfil `test`), no requieren DynamoDB.

## Despliegue AWS

```bash
# 1. Desplegar tablas DynamoDB
cd cloudformation
aws cloudformation deploy \
  --template-file dynamodb-tables.yaml \
  --stack-name btg-fondos-dynamodb

# 2. Desplegar infraestructura
./deploy.sh

# 3. Build y push de imagen
ECR_URI=$(aws cloudformation describe-stacks --stack-name btg-fondos-api \
  --query 'Stacks[0].Outputs[?OutputKey==`ECRRepositoryURI`].OutputValue' --output text)
docker build -t btg-fondos-api .
docker tag btg-fondos-api:latest $ECR_URI:latest
docker push $ECR_URI:latest
```

**Recursos desplegados:** VPC, ALB, ECS Fargate, ECR, DynamoDB, Secrets Manager, CloudWatch

Ver detalles en [DEPLOYMENT.md](DEPLOYMENT.md)

## Fondos Disponibles

| ID | Nombre | Mínimo | Categoría |
|----|--------|--------|-----------|
| 1 | FPV_BTG_PACTUAL_RECAUDADORA | $75,000 | FPV |
| 2 | FPV_BTG_PACTUAL_ECOPETROL | $125,000 | FPV |
| 3 | DEUDAPRIVADA | $50,000 | FIC |
| 4 | FDO-ACCIONES | $250,000 | FIC |
| 5 | FPV_BTG_PACTUAL_DINAMICA | $100,000 | FPV |

## Reglas de Negocio

- Saldo inicial: $500,000 COP
- Validación de monto mínimo por fondo
- No duplicados en suscripciones
- Devolución completa al cancelar
- Transacciones inmutables con UUID

## Documentación Adicional

- [PARTE_2_SQL.md](PARTE_2_SQL.md) - Consulta SQL requerida
- [DEPLOYMENT.md](DEPLOYMENT.md) - Guía de despliegue
- [DYNAMODB_SETUP.md](DYNAMODB_SETUP.md) - Configuración DynamoDB
- [QUICKSTART.md](QUICKSTART.md) - Inicio rápido

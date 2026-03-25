# Quick Start

## 1. Ejecutar

```bash
mvn spring-boot:run
```

## 2. Probar

#### Registrar un Cliente
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "cliente@example.com",
    "password": "password123",
    "firstName": "Juan",
    "lastName": "Pérez",
    "phone": "3001234567",
    "notificationPreference": "EMAIL"
  }'
```

**Respuesta:**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "type": "Bearer",
  "email": "cliente@example.com",
  "firstName": "Juan",
  "lastName": "Pérez"
}
```

Guardar el token para las siguientes peticiones.

#### Ver Fondos Disponibles
```bash
curl http://localhost:8080/api/funds/list
```

#### Suscribirse a un Fondo
```bash
curl -X POST http://localhost:8080/api/funds/subscribe \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer TU_TOKEN_AQUI" \
  -d '{
    "fundId": 1,
    "amount": 100000
  }'
```

#### Ver Perfil y Saldo
```bash
curl http://localhost:8080/api/clients/profile \
  -H "Authorization: Bearer TU_TOKEN_AQUI"
```

#### Ver Historial de Transacciones
```bash
curl http://localhost:8080/api/transactions/history \
  -H "Authorization: Bearer TU_TOKEN_AQUI"
```

#### Cancelar Suscripción
```bash
curl -X POST http://localhost:8080/api/funds/cancel \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer TU_TOKEN_AQUI" \
  -d '{
    "fundId": 1
  }'
```

## 3. Swagger UI

`http://localhost:8080/api/swagger-ui.html`

## 4. Postman

Importar `postman/BTG_Fondos_API.postman_collection.json`

## Fondos Disponibles

| ID | Nombre | Monto Mínimo | Categoría |
|----|--------|--------------|-----------|
| 1 | FPV_BTG_PACTUAL_RECAUDADORA | $75,000 | FPV |
| 2 | FPV_BTG_PACTUAL_ECOPETROL | $125,000 | FPV |
| 3 | DEUDAPRIVADA | $50,000 | FIC |
| 4 | FDO-ACCIONES | $250,000 | FIC |
| 5 | FPV_BTG_PACTUAL_DINAMICA | $100,000 | FPV |

## Tests

```bash
mvn test
```

## Docker

```bash
docker build -t btg-fondos-api .
docker run -p 8080:8080 btg-fondos-api
```

## AWS

```bash
cd cloudformation && ./deploy.sh
```

Ver [DEPLOYMENT.md](DEPLOYMENT.md) para más detalles.

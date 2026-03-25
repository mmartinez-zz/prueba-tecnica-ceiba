# Parte 2 - Consulta SQL (20%)

## Base de Datos: BTG

### Modelo de Datos

El modelo de datos consta de las siguientes tablas:

#### Cliente
- **id** (number, PK): Identificador único del cliente
- **nombre** (varchar, NN): Nombre del cliente
- **apellidos** (varchar, NN): Apellidos del cliente
- **ciudad** (varchar, NN): Ciudad del cliente

#### Sucursal
- **id** (number, PK): Identificador único de la sucursal
- **nombre** (varchar, NN): Nombre de la sucursal
- **ciudad** (varchar, NN): Ciudad de la sucursal

#### Producto
- **id** (number, PK): Identificador único del producto
- **nombre** (varchar, NN): Nombre del producto
- **tipoProducto** (varchar, NN): Tipo de producto

#### Inscripción
- **idProducto** (number, PK, FK): Referencia al producto
- **idCliente** (number, PK, FK): Referencia al cliente

#### Disponibilidad
- **idSucursal** (number, PK, FK): Referencia a la sucursal
- **idProducto** (number, PK, FK): Referencia al producto

#### Visitan
- **idSucursal** (number, PK, FK): Referencia a la sucursal
- **idCliente** (number, PK, FK): Referencia al cliente
- **fechaVisita** (Date, NN): Fecha de la visita

---

## Consulta Solicitada

**Objetivo**: Obtener los nombres de los clientes que tienen inscrito algún producto disponible **solo** en las sucursales que visitan.

### Análisis del Problema

Para resolver esta consulta, necesitamos:

1. Identificar los productos que cada cliente tiene inscritos
2. Identificar las sucursales que cada cliente visita
3. Verificar que esos productos estén disponibles ÚNICAMENTE en las sucursales que el cliente visita
4. Excluir clientes cuyos productos estén disponibles en sucursales que NO visitan

### Solución SQL

```sql
SELECT DISTINCT c.nombre, c.apellidos
FROM Cliente c
INNER JOIN Inscripcion i ON c.id = i.idCliente
WHERE NOT EXISTS (
    -- Verificar que NO exista ninguna sucursal donde el producto esté disponible
    -- pero que el cliente NO visite
    SELECT 1
    FROM Disponibilidad d
    WHERE d.idProducto = i.idProducto
    AND NOT EXISTS (
        -- Verificar que el cliente NO visita esta sucursal
        SELECT 1
        FROM Visitan v
        WHERE v.idCliente = c.id
        AND v.idSucursal = d.idSucursal
    )
)
AND EXISTS (
    -- Asegurar que el producto esté disponible en al menos una sucursal que el cliente visita
    SELECT 1
    FROM Disponibilidad d2
    INNER JOIN Visitan v2 ON d2.idSucursal = v2.idSucursal
    WHERE d2.idProducto = i.idProducto
    AND v2.idCliente = c.id
);
```

### Explicación Detallada

1. **SELECT DISTINCT c.nombre, c.apellidos**: Seleccionamos el nombre y apellidos únicos de los clientes.

2. **FROM Cliente c INNER JOIN Inscripcion i**: Unimos clientes con sus inscripciones para obtener los productos que tienen.

3. **Primera condición NOT EXISTS**:
   - Verifica que NO exista ninguna sucursal donde el producto esté disponible pero que el cliente NO visite
   - Si existe tal sucursal, significa que el producto está disponible en lugares que el cliente no visita, por lo que se excluye

4. **Segunda condición EXISTS**:
   - Asegura que el producto esté disponible en al menos una sucursal que el cliente SÍ visita
   - Esto garantiza que el cliente tenga acceso al producto en las sucursales que frecuenta

### Solución Alternativa (Usando GROUP BY y HAVING)

```sql
SELECT DISTINCT c.nombre, c.apellidos
FROM Cliente c
INNER JOIN Inscripcion i ON c.id = i.idCliente
INNER JOIN Disponibilidad d ON i.idProducto = d.idProducto
WHERE d.idSucursal IN (
    -- Sucursales que el cliente visita
    SELECT v.idSucursal
    FROM Visitan v
    WHERE v.idCliente = c.id
)
GROUP BY c.id, c.nombre, c.apellidos, i.idProducto
HAVING COUNT(DISTINCT d.idSucursal) = (
    -- Contar todas las sucursales donde el producto está disponible
    SELECT COUNT(DISTINCT d2.idSucursal)
    FROM Disponibilidad d2
    WHERE d2.idProducto = i.idProducto
);
```

### Explicación de la Solución Alternativa

1. Unimos las tablas para obtener clientes, sus productos inscritos y las sucursales donde están disponibles
2. Filtramos solo las sucursales que el cliente visita
3. Agrupamos por cliente y producto
4. La cláusula HAVING verifica que el número de sucursales visitadas donde el producto está disponible sea igual al total de sucursales donde el producto está disponible
5. Esto garantiza que el producto SOLO está disponible en las sucursales que el cliente visita

### Ejemplo Práctico

**Datos de ejemplo:**

**Cliente:**
| id | nombre | apellidos |
|----|--------|-----------|
| 1  | Juan   | Pérez     |
| 2  | María  | García    |

**Producto:**
| id | nombre      | tipoProducto |
|----|-------------|--------------|
| 1  | Producto A  | Tipo 1       |
| 2  | Producto B  | Tipo 2       |

**Sucursal:**
| id | nombre      | ciudad  |
|----|-------------|---------|
| 1  | Sucursal A  | Bogotá  |
| 2  | Sucursal B  | Medellín|

**Inscripción:**
| idProducto | idCliente |
|------------|-----------|
| 1          | 1         |
| 2          | 2         |

**Disponibilidad:**
| idSucursal | idProducto |
|------------|------------|
| 1          | 1          |
| 1          | 2          |
| 2          | 2          |

**Visitan:**
| idSucursal | idCliente | fechaVisita |
|------------|-----------|-------------|
| 1          | 1         | 2024-01-01  |
| 1          | 2         | 2024-01-01  |

**Resultado:**
- **Juan Pérez**: SÍ aparece porque Producto A solo está disponible en Sucursal A, que es la única que visita
- **María García**: NO aparece porque Producto B está disponible en Sucursal B, pero ella solo visita Sucursal A

### Optimización y Consideraciones

1. **Índices recomendados**:
   ```sql
   CREATE INDEX idx_inscripcion_cliente ON Inscripcion(idCliente, idProducto);
   CREATE INDEX idx_disponibilidad_producto ON Disponibilidad(idProducto, idSucursal);
   CREATE INDEX idx_visitan_cliente ON Visitan(idCliente, idSucursal);
   ```

2. **Performance**: La primera solución con NOT EXISTS suele ser más eficiente en bases de datos grandes.

3. **Mantenibilidad**: La segunda solución es más legible pero puede ser menos eficiente.


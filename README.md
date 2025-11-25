# API REST - SuperMarkets Nova
# Javier Estrada

API REST para la gestión de ventas de una cadena de supermercados desarrollada con Spring Boot y PostgreSQL.


## Configuración

### 1. Base de Datos

Crear la base de datos en PostgreSQL:

```sql
CREATE DATABASE supermarket_db;
```

### 2. Configuración de la Aplicación

El archivo `application.properties` ya está configurado:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/supermarket_db
spring.datasource.username=postgres
spring.datasource.password=admin123
spring.jpa.hibernate.ddl-auto=update
```

Ajusta las credenciales según tu configuración local.

### 3. Ejecutar la Aplicación

```bash
./mvnw spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8080`

## Estructura del Proyecto

```
src/main/java/com/jaestrada/introduccionapi/
├── controller/          # Controladores REST
│   ├── BranchController.java
│   ├── ProductController.java
│   ├── SaleController.java
│   └── ReportController.java
├── service/            # Lógica de negocio
│   ├── BranchService.java
│   ├── ProductService.java
│   ├── SaleService.java
│   └── ReportService.java
├── repository/         # Acceso a datos (JPA)
│   ├── BranchRepository.java
│   ├── ProductRepository.java
│   ├── SaleRepository.java
│   └── SaleDetailRepository.java
├── entity/            # Entidades JPA
│   ├── Branch.java
│   ├── Product.java
│   ├── Sale.java
│   └── SaleDetail.java
├── dto/               # Data Transfer Objects
│   ├── BranchDTO.java
│   ├── ProductDTO.java
│   ├── SaleRequestDTO.java
│   ├── SaleResponseDTO.java
│   ├── SaleDetailRequestDTO.java
│   └── SaleDetailResponseDTO.java
└── exception/         # Manejo de excepciones
    ├── ResourceNotFoundException.java
    ├── BusinessException.java
    └── GlobalExceptionHandler.java
```

---

## Reglas de Negocio Implementadas

1. **El total de la venta se calcula automáticamente** sumando los subtotales de cada detalle
2. **Cada detalle toma el precio actual del producto** al momento de la venta
3. **No se puede eliminar un producto que tenga ventas asociadas**
4. **No se puede eliminar una sucursal con ventas registradas**
5. **El subtotal se calcula como:** `unit_price * quantity`

---

## Endpoints de la API para Postman

**Base URL:** `http://localhost:8080`

Todos los endpoints están bajo el prefijo: `/api/v1/`

### BranchController - Gestión de Sucursales

#### 1. Crear Sucursal
```
POST http://localhost:8080/api/v1/branches
Content-Type: application/json

{
  "name": "Sucursal Centro",
  "address": "Av. Principal 123",
  "phone": "2234-5678"
}
```

#### 2. Listar Todas las Sucursales
```
GET http://localhost:8080/api/v1/branches
```

#### 3. Obtener Sucursal por ID
```
GET http://localhost:8080/api/v1/branches/1
```

#### 4. Actualizar Sucursal
```
PUT http://localhost:8080/api/v1/branches/1
Content-Type: application/json

{
  "name": "Sucursal Centro Actualizada",
  "address": "Av. Principal 456",
  "phone": "2234-9999"
}
```

#### 5. Eliminar Sucursal
```
DELETE http://localhost:8080/api/v1/branches/1
```
**Nota:** Solo se puede eliminar si no tiene ventas registradas.

---

### ProductController - Gestión de Productos

#### 6. Crear Producto
```
POST http://localhost:8080/api/v1/products
Content-Type: application/json

{
  "name": "Leche Entera 1L",
  "price": 12.50,
  "category": "Lácteos",
  "barcode": "7501234567890"
}
```

#### 7. Listar Todos los Productos
```
GET http://localhost:8080/api/v1/products
```

#### 8. Obtener Producto por ID
```
GET http://localhost:8080/api/v1/products/1
```

#### 9. Obtener Productos por Categoría
```
GET http://localhost:8080/api/v1/products/category/Lácteos
```

#### 10. Actualizar Producto
```
PUT http://localhost:8080/api/v1/products/1
Content-Type: application/json

{
  "name": "Leche Entera 1L Premium",
  "price": 15.00,
  "category": "Lácteos",
  "barcode": "7501234567890"
}
```

#### 11. Eliminar Producto
```
DELETE http://localhost:8080/api/v1/products/1
```
**Nota:** Solo se puede eliminar si no aparece en ventas.

---

### SaleController - Gestión de Ventas

#### 12. Registrar Venta
```
POST http://localhost:8080/api/v1/sales
Content-Type: application/json

{
  "branchId": 1,
  "details": [
    {
      "productId": 1,
      "quantity": 2
    },
    {
      "productId": 2,
      "quantity": 3
    }
  ]
}
```

**Reglas de Negocio:**
- El total se calcula automáticamente
- Cada detalle toma el precio actual del producto
- El subtotal se calcula como: `unit_price * quantity`

#### 13. Listar Todas las Ventas
```
GET http://localhost:8080/api/v1/sales
```

#### 14. Obtener Venta por ID
```
GET http://localhost:8080/api/v1/sales/1
```

#### 15. Obtener Ventas por Sucursal
```
GET http://localhost:8080/api/v1/sales/branch/1
```

---

### ReportsController - Reportes

#### 16. Reporte de Ventas por Sucursal
```
GET http://localhost:8080/api/v1/reports/branch-sales?branchId=1&start=2024-01-01T00:00:00&end=2024-12-31T23:59:59
```

**Parámetros:**
- `branchId`: ID de la sucursal
- `start`: Fecha inicio (formato ISO: yyyy-MM-ddTHH:mm:ss)
- `end`: Fecha fin (formato ISO: yyyy-MM-ddTHH:mm:ss)

#### 17. Top Productos Más Vendidos
```
GET http://localhost:8080/api/v1/reports/top-products?limit=5
```

**Parámetros:**
- `limit`: Número de productos a retornar (default: 5)

---



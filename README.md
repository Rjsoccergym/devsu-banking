# DEVSU Banking – Sistema Bancario basado en Microservicios

## 1. Descripción del proyecto

DEVSU Banking es una solución backend desarrollada con Java y Spring Boot, basada en una arquitectura de microservicios, que permite administrar clientes, cuentas bancarias y movimientos financieros.

La solución está compuesta por dos microservicios independientes que se comunican de manera asíncrona mediante RabbitMQ:

- **Customer Service:** administra la información de personas y clientes.
- **Account Service:** administra cuentas bancarias, movimientos y generación de estados de cuenta.

El proyecto aplica principios de Clean Architecture, separación de responsabilidades, patrones Repository, manejo centralizado de excepciones, persistencia mediante JPA y pruebas automatizadas.

## 2. Tecnologías utilizadas

| Tecnología | Utilización |
|---|---|
| Java 21 | Lenguaje de programación |
| Spring Boot 3.5.0 | Framework backend |
| Spring Data JPA | Persistencia y acceso a datos |
| Hibernate | ORM |
| PostgreSQL 16 | Bases de datos relacionales |
| RabbitMQ 4 | Comunicación asíncrona |
| Maven | Gestión de dependencias y construcción |
| Docker | Contenedorización |
| Docker Compose | Orquestación de servicios |
| JUnit 5 | Pruebas unitarias y de integración |
| Mockito | Simulación de dependencias |
| MockMvc | Pruebas de controladores HTTP|
| Testcontainers | Pruebas de integración utilizando contenedores de infraestructura real |
| Postman | Validación de APIs |

## 3. Arquitectura

La solución está organizada en dos microservicios:

### 3.1 Customer Service

Responsable de la administración de personas y clientes.

Principales responsabilidades:

- Crear clientes.
- Consultar clientes individualmente y mediante listados.
- Actualizar información de clientes.
- Modificar el estado de los clientes.
- Eliminar clientes mediante desactivación lógica.
- Publicar eventos de dominio para notificar cambios a otros microservicios.

Puerto: `8081`

Base de datos: `customer_db`

Tablas principales:
- `clientes`
- `outbox_events`

### 3.2 Account Service

Responsable de la administración de cuentas bancarias y movimientos financieros.

Principales responsabilidades:

- Crear cuentas de ahorro y corrientes.
- Consultar cuentas.
- Actualizar información de cuentas.
- Registrar depósitos y retiros.
- Consultar el historial de movimientos.
- Revertir movimientos.
- Corregir movimientos mediante operaciones compensatorias.
- Generar estados de cuenta por cliente y rango de fechas.
- Mantener una proyección local de los clientes.

Puerto: `8082`

Base de datos: `account_db`

Tablas principales:
- `clientes_locales`
- `cuentas`
- `movimientos`
- `processed_events`

### 3.3 Comunicación entre microservicios

La comunicación entre Customer Service y Account Service se realiza de manera asíncrona mediante RabbitMQ.

Cuando se crea, actualiza o desactiva un cliente, Customer Service publica eventos que permiten mantener sincronizada la información local de clientes en Account Service.

Se utilizan los siguientes mecanismos:

- Patrón Outbox para registrar eventos pendientes de publicación.
- RabbitMQ para transportar los eventos.
- Procesamiento idempotente para evitar procesar dos veces un mismo evento.
- Persistencia de eventos procesados mediante la tabla `processed_events`.

Esta separación permite que Account Service mantenga su propia información de clientes sin depender de consultas síncronas constantes a Customer Service.

## 4. Estructura del proyecto

```text
devsu-banking/
│
├── account-service/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
│
├── customer-service/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── resources/
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
│
├── infrastructure/
│   ├── database/
│   │   ├── BaseDatos.sql
│   │   ├── account_schema.sql
│   │   └── customer_schema.sql
│   │
│   ├── docker/
│   │   ├── docker-compose.yml
│   │   ├── .env
│   │   └── init/
│   │
│   └── postman/
│       ├── DEVSU Banking (Manual).postman_collection.json
│       └── DEVSU Banking (Runner).postman_collection.json
│
├── .dockerignore
├── .gitignore
└── README.md
```

## 5. Requisitos previos

Para ejecutar el proyecto se requiere:

- Java JDK 21.
- Maven.
- Docker.
- Docker Compose.
- Postman (opcional, para validar las APIs).

## 6. Ejecución del proyecto con Docker

La solución está preparada para desplegar los microservicios y sus dependencias mediante Docker Compose.

### 6.1 Configuración

Verificar que se encuentre disponible el archivo:

`infrastructure/docker/.env`

Este archivo contiene las variables de configuración utilizadas por Docker Compose.

### 6.2 Construcción y despliegue

Desde la raíz del proyecto, ejecutar:

```bash
docker compose \
  --env-file infrastructure/docker/.env \
  -f infrastructure/docker/docker-compose.yml \
  up --build -d
```

Este comando construye las imágenes necesarias y levanta los siguientes servicios:

| Servicio | Puerto |
|---|---|
| Customer Service | 8081 |
| Account Service | 8082 |
| PostgreSQL | 5432 |
| RabbitMQ AMQP | 5672 |
| RabbitMQ Management | 15672 |

### 6.3 Verificar los contenedores

```bash
docker compose \
  --env-file infrastructure/docker/.env \
  -f infrastructure/docker/docker-compose.yml \
  ps
```

### 6.4 Consultar los logs

```bash
docker compose \
  --env-file infrastructure/docker/.env \
  -f infrastructure/docker/docker-compose.yml \
  logs -f
```

### 6.5 Detener los servicios

```bash
docker compose \
  --env-file infrastructure/docker/.env \
  -f infrastructure/docker/docker-compose.yml \
  down
```

## 7. Base de datos

El proyecto utiliza PostgreSQL con dos bases de datos independientes:

- `customer_db`
- `account_db`

La inicialización automática de las bases de datos y sus estructuras se encuentra configurada mediante los scripts de infraestructura Docker.

Adicionalmente, se incluye el archivo:

`infrastructure/database/BaseDatos.sql`

Este script consolidado permite crear las bases de datos, tablas, restricciones e índices necesarios para el funcionamiento de la solución.

Debe ejecutarse utilizando PostgreSQL `psql`, debido a que emplea comandos propios de esta herramienta.

## 8. Endpoints de la API

### 8.1 Customer Service

URL base:

`http://localhost:8081`

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/clientes` | Crear cliente |
| GET | `/clientes` | Consultar todos los clientes |
| GET | `/clientes/{clienteId}` | Consultar cliente |
| PUT | `/clientes/{clienteId}` | Actualizar cliente |
| PATCH | `/clientes/{clienteId}/estado` | Actualizar estado |
| DELETE | `/clientes/{clienteId}` | Desactivar cliente |

### 8.2 Account Service

URL base:

`http://localhost:8082`

**Cuentas**

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/cuentas` | Crear cuenta |
| GET | `/cuentas` | Consultar cuentas |
| GET | `/cuentas/{numeroCuenta}` | Consultar cuenta |
| PUT | `/cuentas/{numeroCuenta}` | Actualizar cuenta |

**Movimientos**

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/movimientos?numeroCuenta={numeroCuenta}` | Registrar movimiento |
| GET | `/movimientos/{numeroCuenta}` | Consultar historial |
| PUT | `/movimientos/{movimientoId}` | Corregir movimiento |
| POST | `/movimientos/{movimientoId}/reversion` | Revertir movimiento |

**Reportes**

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/reportes?clienteId={id}&fechaDesde={fecha}&fechaHasta={fecha}` | Generar estado de cuenta |

El reporte retorna información en formato JSON, incluyendo las cuentas del cliente, sus saldos y los movimientos correspondientes al rango de fechas solicitado.

### 8.3 Registro de movimientos

Los movimientos admitidos son:

- `DEPOSITO`: incrementa el saldo disponible.
- `RETIRO`: disminuye el saldo disponible.

El valor solicitado debe ser positivo. El tipo de movimiento determina la operación que se realiza sobre el saldo.

Cuando un retiro supera el saldo disponible, el servicio responde con HTTP 400 y el mensaje:

`Saldo no disponible`

### 8.4 Reversión y corrección de movimientos

La solución incorpora operaciones compensatorias para conservar la trazabilidad financiera.

- La reversión registra un movimiento inverso al original.
- La corrección revierte el movimiento original y registra uno nuevo con los datos corregidos.
- El movimiento original se conserva en el historial.
- Se evita procesar más de una reversión o corrección del mismo movimiento.
- Las operaciones se ejecutan transaccionalmente para evitar cambios parciales ante errores.

## 9. Manejo de excepciones

La solución incorpora mecanismos de manejo centralizado de excepciones para retornar respuestas HTTP consistentes.

Entre los escenarios contemplados se encuentran:

- Recursos inexistentes: HTTP 404.
- Solicitudes inválidas: HTTP 400.
- Recursos duplicados y operaciones no permitidas: HTTP 409.
- Saldo insuficiente: HTTP 400 con el mensaje `Saldo no disponible`.

Se utilizan excepciones específicas de dominio y aplicación para separar las reglas de negocio del manejo de errores de la capa de presentación.

## 10. Pruebas automatizadas

El proyecto incorpora pruebas unitarias, pruebas de integración y pruebas de controladores.

### 10.1 Customer Service

Pruebas unitarias de dominio:

```bash
mvn -pl customer-service -Dtest=CustomerTest test
```

Pruebas de servicios de aplicación:

```bash
mvn -pl customer-service -Dtest=CustomerApplicationServiceTest test
```

### 10.2 Account Service

Pruebas unitarias de dominio:

```bash
mvn -pl account-service -Dtest=AccountTest test
```

Pruebas de servicios de aplicación:

```bash
mvn -pl account-service -Dtest=AccountEntityApplicationServiceTest test
```

Pruebas de integración:

```bash
mvn -pl account-service -Dtest=AccountTransactionIntegrationTest test
```

Pruebas de controladores:

```bash
mvn -pl account-service -Dtest=TransactionControllerWebMvcTest test
```

### 10.3 Pruebas de integración con Testcontainers

El proyecto utiliza **Testcontainers** para ejecutar pruebas de integración con una instancia aislada de PostgreSQL 16 mediante Docker.

En Account Service, `AccountTransactionIntegrationTest` utiliza `PostgreSQLContainer` y las anotaciones `@Testcontainers` y `@Container` para administrar el ciclo de vida del contenedor durante las pruebas.

Estas pruebas permiten validar:

- Persistencia de movimientos financieros.
- Actualización de saldos.
- Comportamiento transaccional.
- Reversión y corrección de movimientos.
- Integridad de los datos ante operaciones fallidas.
- Rollback cuando una operación no puede completarse.

Para ejecutarlas:

```bash
mvn -pl account-service -Dtest=AccountTransactionIntegrationTest test
```

**Requisito:** Docker debe estar disponible y operativo.

### 10.4 Ejecución de todas las pruebas

Desde la raíz del proyecto:

```bash
mvn test
```

Para ejecutar el ciclo completo de construcción y verificación:

```bash
mvn clean verify
```

### 10.5 Validación mediante Postman

Se incluyen dos colecciones:

- `DEVSU Banking (Manual).postman_collection.json`
- `DEVSU Banking (Runner).postman_collection.json`

Ubicación:

`infrastructure/postman/`

La colección Manual permite ejecutar individualmente los escenarios de validación.

La colección Runner permite ejecutar secuencialmente los escenarios automatizados y comprobar las respuestas de los endpoints, los estados HTTP y las reglas de negocio.

## 11. Buenas prácticas y decisiones de diseño

La solución aplica los siguientes principios y patrones:

- **Clean Architecture:** separación de dominio, aplicación, infraestructura y presentación.
- **Repository Pattern:** abstracción del acceso a datos.
- **Dependency Injection:** inversión de dependencias mediante Spring.
- **DTO Pattern:** separación entre modelos de dominio y contratos HTTP.
- **Adapter Pattern:** integración entre puertos de aplicación y tecnologías externas.
- **Outbox Pattern:** persistencia de eventos pendientes de publicación.
- **Idempotent Consumer:** prevención del procesamiento duplicado de eventos.
- **Manejo centralizado de excepciones:** respuestas consistentes ante errores.
- **Transacciones:** protección de la integridad de las operaciones financieras.
- **Bloqueo pesimista:** protección de operaciones concurrentes de reversión y corrección.

## 12. Consideraciones de rendimiento, escalabilidad y resiliencia

La arquitectura contempla aspectos que facilitan su evolución:

- Independencia de despliegue de los microservicios.
- Bases de datos separadas por responsabilidad.
- Comunicación asíncrona mediante mensajería.
- Procesamiento idempotente de eventos.
- Índices para optimizar consultas frecuentes.
- Persistencia de eventos para facilitar la recuperación de publicaciones pendientes.
- Control transaccional para proteger la consistencia de los movimientos financieros.

La solución constituye una base extensible para incorporar mecanismos adicionales de observabilidad, monitoreo, balanceo de carga y escalamiento horizontal.

## 13. Autoría

**Prueba Técnica – DEVSU**

Proyecto desarrollado como solución backend basada en Microservicios, utilizando Java, Spring Boot, PostgreSQL, RabbitMQ y Docker.

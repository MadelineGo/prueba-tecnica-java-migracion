# Migración WSDL/SOAP a API REST 

Este proyecto parte de un servicio legado basado en WSDL/SOAP para gestión de órdenes de pago y se migra a una API REST alineada con prácticas modernas (BIAN Payment Initiation, Spring WebFlux, R2DBC).

## Tabla de contenido

- [Contexto y decisiones de migración](#contexto-y-decisiones-de-migración)
- [Funcionalidades](#funcionalidades)
- [Diagramas](#diagramas)
- [Tecnologías usadas](#tecnologías-usadas)
- [Ejecución local](#ejecución-local)
- [Pruebas automatizadas](#pruebas-automatizadas)
- [Docker Compose](#docker-compose)
- [Uso de IA](#uso-de-ia)

## Contexto y decisiones de migración
- Se analiza el WSDL para entender las operaciones y se solicita a la IA propuesta de mapping y estructura Rest alineado a BIAN.
- Se decidio migrar el servicio WSDL/SOAP de órdenes de pago a una API REST reactiva con Spring WebFlux y R2DBC.
- Se solicita a la IA generar el OpenAPI (`payment-initiation-openapi.yaml`) como contrato fuente, con DTOs generados e interfaces.
- Se usa Arquitectura por capas con inspiración hexagonal:
  - Dominio (`domain.model`)
  - casos de uso (`application.usecase`) 
  - puertos (`ports.in` / `ports.out`)  
  - adaptadores (`adapters.in` / `adapters.
  out`).

- Manejo de errores estandarizado con **RFC 7807** (clase `GlobalExceptionHandler` y `ProblemDetail`).


## Funcionalidades

- Crear una orden de pago:
  - `POST /payment-initiation/payment-orders`
- Consultar una orden de pago:
  - `GET /payment-initiation/payment-orders/{paymentOrderId}`
- Consultar únicamente el estado:
  - `GET /payment-initiation/payment-orders/{paymentOrderId}/status`
- Respuestas de error en formato `application/problem+json` (validación, dominio, 404, 500).

## Diagramas

Vista simplificada de la arquitectura:

```mermaid
flowchart LR
  Client -->|HTTP| Controller[PaymentInitiationController]
  Controller --> UseCases[Use Cases]
  UseCases --> Domain[Domain Model]
  UseCases --> PortsOut[PaymentOrderRepositoryPort]
  PortsOut --> Adapter[PaymentOrderRepositoryAdapter]
  Adapter --> DB[(PostgreSQL / R2DBC)]
```

## Tecnologías usadas

- **Backend**: Java 17, Spring Boot 3, Spring WebFlux, R2DBC.
- **Persistencia**: PostgreSQL, Spring Data R2DBC, Flyway.
- **Contrato de API**: OpenAPI 3, openapi-generator.
- **Calidad**: JUnit 5, Jacoco, SpotBugs, Checkstyle.
- **Contenedores**: Docker, Docker Compose.

## Ejecución local

Prerrequisitos: Java 17, Maven 3.9+, Docker (para DB opcional).

**Clonar el proyecto**

``
git clone https://github.com/MadelineGo/migrationapi.git
``

1. Levantar PostgreSQL:
   ```bash
   docker compose up postgres
   ```
2. Ejecutar la API :
   ```bash
   cd bankingapi
   mvn clean install
   mvn spring-boot:run
   ```
3. Endpoints principales (por defecto):
   - `http://localhost:8080/payment-initiation/payment-orders`

## Pruebas automatizadas

Desde `bankingapi`:

```bash
mvn clean verify
```

Incluye:

- Tests de unidad y de integración básicos (`src/test/java`).
- Análisis de cobertura con Jacoco (regla mínima de cobertura de líneas).
- Análisis estático con SpotBugs y Checkstyle durante la fase `verify`.

![creacion_tu](stuffs/test_run.png)

![creacion_tu](stuffs/jacoco.png)

[Ver análisis de cobertura con Jacoco](stuffs/index.html)

## Docker Compose

1. Construir la imagen:
   ```bash
   cd bankingapi
   docker build -t bankingapi:1.0.0 .
   ```
2. Levantar API + PostgreSQL desde la raíz:
   ```bash
   cd ..
   docker compose up
   ```
   - El `docker-compose.yml` mapea el servicio a `8081:8080` (ajustable).
   - Perfil de Spring para contenedor: `SPRING_PROFILES_ACTIVE=docker`.

3. Probar:
   ```bash
   curl http://localhost:8081/payment-initiation/payment-orders
   ```

## Uso de IA

La carpeta `ai/` documenta cómo se utilizó IA durante la migración:

- [`ai/prompts.md`](ai/prompts.md): resumen de peticiones al asistente.


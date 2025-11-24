# AI Prompts Log

Se resumen los principales Prompts usados desde el análisis hasta la implementación, siguiendo el contexto de las propuestas dadas y las decisiones tomadas.

**Análisis WSDL**
```
Quiero migrar un servicio SOAP basado en el WSDL PaymentOrderService.wsdl a una API REST moderna. El diseño de la nueva API debe alinearse con los lineamientos del marco de referencia BIAN. Mi objetivo es implementar el proceso que se alineé al Service Domain BIAN Payment Initiation, usando el BQ PaymentOrder como recurso principal. Por favor, propón un mapping detallado entre las operaciones del WSDL y los recursos/métodos HTTP de la API REST, siguiendo el estándar BIAN, usa los ejemplos reales de request/response de las operaciones SOAP de la siguiente ruta: legacy/samples. Quiero que me ayudes a construir lo siguiente: un resumen del WSDL para entender capas funcionales, campos y estados. Tabla de operaciones SOAP con las siguientes columnas, operación, campos del request y campos del response. Tabla de mapping de cada operación SOAP a REST/BIAN y devolver las siguientes columnas: operación SOAP, recurso REST propuesto y semántica BIAN. Tabla de mapping de cada campo SOAP a REST/BIAN, separado por request y response de cada operación y devolver las siguientes columnas: nombre SOAP, significado funcional, nombre REST/BIAN. La estructura de los endpoints REST propuestos.
```
![resumen_wsdl](../stuffs/resumen_wsdl.png)

![tabla_mapping_submit](../stuffs/tabla_mapping_submit.png)

![tabla_mapping_order_status](../stuffs/tabla_mapping_order_status.png)

![estructura_rest](../stuffs/estructura_rest.png)

**Generación de OpenAPI basado en el propuesta**

```
Genera la especificación OpenAPI 3.0 con estos contratos
```
![genera_openapi](../stuffs/genera_openapi.png)

- Correcciones manuales:
Cambie el formato del dato en el openapi del objeto Amout para que maneje valores bigDecimal
- Cree una carpeta openapi en resources y moví el payment-initiation-openapi.yaml allí


**Generación de la arquitectura hexagonal**

```
Quiero que generes la estructura completa de un microservicio usando arquitectura hexagonal.
 Este es el contexto de mi proyecto:
Framework: Spring WebFlux
Lenguaje: Java 17
Persistencia: R2DBC con Postgres
Arquitectura requerida: hexagonal, usando las capas:
domain
application
ports
adapters
config

Contrato OpenAPI: src/main/resources/openapi/payment-initiation-openapi.yaml
Código generado por OpenAPI Generator: target/generated-sources/openapi
Dominio funcional alineado a BIAN (Service Domain: Payment Initiation, BQ: PaymentOrder)
Tu tarea es:
Generar el árbol de carpetas completo bajo:
 src/main/java/com/hiberus/bankingapi
Crear todas las clases mínimas necesarias (solo esqueletos, sin lógica).
Incluir solo lo necesario para que el proyecto compile con:

controladores (adaptadores)
use cases (application)
modelos del dominio (domain)
puertos de entrada/salida (ports)
adaptador de persistencia R2DBC (adapters/out)
configuración (config)

No repitas los modelos del contrato: usa los generados por OpenAPI para los DTOs.
Devuélvelo como:
árbol de carpetas
clases vacías con sus paquetes correctos
interfaces mínimas
comentarios que indiquen qué falta implementar

```

![rbol_carpeta](../stuffs/arbol_carpeta.png)

![esqueleto_clase](../stuffs/esqueleto_clases.png)


Agregue manualmente:
- AccountReference.java al model
- PaymentOrderStatus.java lo modifique para que sea enum y lo renombre a PaymentOrderStatusEnum.java
- CreatePaymentOrderUseCase la modifique para que sea una class, estaba creada como interfaz
- GetPaymentOrderPort.java lo cree para obtener el PaymentOrder
- Elimine R2dbcConfig ya que use la autoconfiguración de spring Boot 3 con R2DBC


**Test unitarios**

```
Estoy trabajando en un microservicio Java con la siguiente tecnología y arquitectura:
Spring Boot 3, Java 17
Spring WebFlux + R2DBC con Postgres
Arquitectura hexagonal (domain / application / ports / adapters / config)
Contrato REST generado con OpenAPI (código generado en target/generated-sources/openapi)
Paquete base: com.hiberus.bankingapi
Quiero que me ayudes a generar Pruebas unitarias con JUnit 5, AssertJ y Mockito 
Crea tests unitarios de ejemplo para: 
CreatePaymentOrderUseCase
GetPaymentOrderStatusUseCase
PaymentOrderRepositoryAdapter
PaymentOrderRepositoryPort
PaymentOrder
PaymentOrderEntityMapper
Respeta la estructura actual del proyecto (com.hiberus.bankingapi) y la arquitectura hexagonal
crea la estructura de paquetes y los test bajo src/test/java 
```

Correcciones manuales:
- correcciones de paquete en PaymentOrderRepositoryAdapterTest
com.hiberus.bankingapi.adapters.out.persistence.r2dbc; por com.hiberus.bankingapi.adapters.out.persistence;

![creacion_tu](../stuffs/creacion_tu.png)

**Test de Integración**

```
Quiero que me ayudes a generar Pruebas de integración con WebTestClient y Testcontainers
Crea Pruebas de integración para: 
PaymentInitiationController
POST /payment-initiation/payment-orders
GET /payment-initiation/payment-orders/{id}
GET /payment-initiation/payment-orders/{id}/status
Respeta la estructura actual del proyecto (com.hiberus.bankingapi) y la arquitectura hexagonal
crea la estructura de paquetes y los test bajo src/test/java 

```

![creacion_ti](../stuffs/creacion_ti.png)

Correcciones manuales para que compare bien por valor
- PaymentInitiationControllerIntegrationTest     assertThat(dto.getInstructedAmount().getAmount()).isEqualTo(BigDecimal.valueOf(100.50)); 
a
assertThat(dto.getInstructedAmount().getAmount()).isEqualByComparingTo("100.50");

# PetStore API - Technical Test

## Introducción

Este proyecto fue desarrollado como parte de un ejercicio técnico backend utilizando Spring Boot y Java 17.

Aunque el alcance funcional del ejercicio es relativamente pequeño, decidí abordarlo con una mentalidad orientada a entornos enterprise reales. Mi intención no fue únicamente resolver endpoints REST, sino demostrar capacidad de análisis arquitectónico, separación de responsabilidades y toma de decisiones técnicas justificadas.

Desde el inicio interpreté que el objetivo de la prueba no era simplemente “hacer funcionar un API”, sino evidenciar criterio técnico, experiencia y capacidad para estructurar soluciones mantenibles y escalables, especialmente considerando el contexto del cliente final y el perfil Senior Backend solicitado.

Por esa razón, busqué mantener un equilibrio entre simplicidad y buenas prácticas, evitando tanto una solución improvisada como una sobreingeniería innecesaria.

---

# Tecnologías utilizadas

* Java 17
* Spring Boot 3.5.14
* Gradle (Groovy)
* Spring Web
* Spring Validation
* SpringDoc OpenAPI (Swagger)
* Lombok
* YAML Configuration

---

# Versión de Spring Boot

El documento del ejercicio menciona Spring Boot 3.2.7 como referencia inicial. Sin embargo, durante la creación del proyecto utilicé Spring Initializr directamente desde el entorno configurado para la prueba, donde la versión mínima disponible era Spring Boot 3.5.14.

Por esa razón decidí trabajar sobre dicha versión, manteniendo compatibilidad con Java 17 y utilizando APIs modernas del ecosistema Spring Framework actual.

---

# Decisiones Arquitectónicas

## Arquitectura seleccionada

Decidí utilizar una arquitectura:

* Multicapa
* Con separación transversal de componentes comunes
* Orientada a responsabilidades claras

La arquitectura final quedó organizada de la siguiente manera:

```text
presentation
business
data
integration
common
```

## Diagrama Arquitectónico

```mermaid
flowchart TD

Client[Cliente / Postman]

subgraph Presentation
Controller[REST Controllers]
end

subgraph Business
Service[Business Services]
end

subgraph Integration
ExternalClient[PetStore Client]
end

subgraph Data
DTO[DTOs]
Model[Models]
Mapper[Mappers]
end

subgraph Common
Config[Configurations]
Exception[Exception Handling]
Util[Utilities]
end

ExternalAPI[Swagger PetStore API]

Client --> Controller
Controller --> Service
Service --> ExternalClient
ExternalClient --> ExternalAPI

Service --> DTO
Service --> Model
Service --> Mapper
```

---

# Justificación de la arquitectura

## ¿Por qué no utilicé Clean Architecture o Hexagonal?

Consideré arquitecturas como Clean Architecture y Hexagonal Architecture, sin embargo decidí no utilizarlas debido al alcance actual del ejercicio.

Aunque dichas arquitecturas ofrecen ventajas importantes en dominios complejos y sistemas altamente desacoplados, en este caso habrían introducido una complejidad innecesaria para un flujo relativamente simple.

Mi objetivo fue mantener:

* claridad
* mantenibilidad
* escalabilidad razonable
* separación de responsabilidades

sin introducir capas artificiales o abstracciones que el problema no justificaba.

---

# Organización de carpetas

## presentation

Contiene los controladores REST responsables de exponer los endpoints HTTP.

Responsabilidades:

* recepción de requests
* validación básica
* exposición de APIs REST
* transformación de respuestas HTTP

---

## business

Contiene la lógica de negocio y la orquestación del flujo principal de la aplicación.

Responsabilidades:

* coordinación entre capas
* aplicación de reglas de negocio
* desacoplamiento entre presentación e integración

---

## integration

Contiene las clases responsables de comunicarse con APIs externas.

En este ejercicio, esta capa encapsula el consumo hacia Swagger PetStore.

En algunos equipos se coloca dentro de `data` con el nombre `client` si se considera parte de la capa de acceso a datos.

Yo decidí separar esta capa de `data` porque una integración externa no necesariamente implica únicamente obtener datos. Una integración puede representar:

* sincronización de sistemas
* notificaciones
* callbacks
* comunicación entre microservicios
* envío de eventos
* operaciones sin respuesta significativa

Por lo tanto, conceptualmente consideré más correcto tratar la integración externa como una responsabilidad independiente y no únicamente como “acceso a datos”.

---

## data

Contiene:

* DTOs
* modelos internos
* mappers

Interpreté el requerimiento:

> “Clases para almacenamiento de datos en objetos”

como representación de información en memoria mediante objetos Java, no como persistencia en base de datos.

Por esa razón decidí no utilizar:

* Entity
* Repository

ya que el ejercicio no requiere persistencia.

Asimismo decidí utilizar `model` en lugar de `domain`, debido a que el proyecto no implementa Domain-Driven Design formal y no existe un dominio suficientemente complejo que justifique conceptos como:

* aggregates
* value objects
* bounded contexts
* domain services

---

## common

Contiene componentes transversales reutilizables.

Ejemplos:

* configuraciones
* manejo global de excepciones
* utilidades compartidas

---

## Separación entre capa arquitectónica y componente técnico

Durante el diseño de la estructura de paquetes decidí separar:

* la capa arquitectónica
* del tipo de componente técnico

Por esa razón utilicé estructuras como:

```text
presentation/controller
business/service
```

donde:

* `presentation` representa la capa arquitectónica encargada de la exposición del sistema
* `controller` representa el rol técnico específico dentro de dicha capa

De la misma manera:

* `business` representa la capa de negocio
* `service` representa el tipo de componente encargado de implementar lógica y orquestación

El objetivo de esta separación es mantener una arquitectura más clara y preparada para crecimiento futuro.

Por ejemplo, si la capa de presentación evoluciona, podría incorporar componentes adicionales sin mezclar responsabilidades:

```text
presentation
├── controller
├── advice
├── documentation
└── filter
```

O bien, la capa de negocio podría evolucionar hacia estructuras más especializadas:

```text
business
├── service
├── validator
└── strategy
```

De esta forma:

* la arquitectura permanece estable
* las responsabilidades continúan separadas
* se evita mezclar distintos tipos de componentes dentro de una misma carpeta

Consideré que este enfoque ofrecía un equilibrio adecuado entre simplicidad y organización enterprise, evitando tanto estructuras demasiado planas como una profundidad excesiva innecesaria.


---

# Consumo de APIs Externas

El ejercicio requiere consumir la API pública:

```text
https://petstore.swagger.io
```

Para ello decidí encapsular completamente el acceso externo dentro de la capa `integration`, evitando acoplar controladores o servicios directamente al proveedor externo.

Esto facilita:

* mantenibilidad
* testing
* sustitución futura del proveedor
* centralización de configuración HTTP
* manejo de errores externos

---

# Cliente HTTP utilizado

Inicialmente consideré utilizar `WebClient`, sin embargo después del análisis decidí utilizar `RestClient`.

## Motivos

Aunque `WebClient` es promovido ampliamente dentro del ecosistema Spring moderno, está más orientado a escenarios reactivos.

El ejercicio actual:

* no requiere programación reactiva
* no maneja streaming
* no necesita procesamiento asíncrono complejo

Por lo tanto decidí utilizar `RestClient`, introducido en Spring 6.1, debido a que ofrece:

* una API moderna
* sintaxis más limpia
* simplicidad
* enfoque imperativo más apropiado para este caso

Esta decisión me permitió mantener la solución más simple sin perder modernidad tecnológica.

---

# Estrategia de Mapping

Analicé la posibilidad de utilizar frameworks de mapeo como:

* MapStruct
* ModelMapper
* Dozer

Sin embargo, decidí mantener mappers manuales para este ejercicio.

## Motivos

Los mapeos requeridos actualmente son pequeños, explícitos y fáciles de mantener manualmente.

Por esa razón consideré que incorporar un framework adicional habría introducido:

* dependencias innecesarias
* complejidad adicional
* mayor acoplamiento técnico
* abstracciones poco justificadas para el alcance actual

Asimismo, los mapeos manuales permiten visualizar de forma inmediata el flujo y transformación de datos entre:

* contratos externos
* modelos internos
* contratos públicos de respuesta

sin necesidad de generación automática de código ni configuraciones adicionales.

En escenarios con:

* dominios más grandes
* múltiples microservicios
* gran cantidad de DTOs
* transformaciones complejas

probablemente habría considerado utilizar `MapStruct`, debido a su enfoque compile-time y buena integración con el ecosistema Spring moderno.

Sin embargo, para este caso decidí priorizar:

* claridad
* simplicidad
* legibilidad inmediata
* reducción de dependencias innecesarias


---

# Swagger / OpenAPI

Aunque Swagger no era un requerimiento explícito, decidí incluir OpenAPI debido a que considero que actualmente forma parte de las buenas prácticas modernas para APIs REST.

Beneficios:

* documentación automática
* facilidad de pruebas
* claridad de contratos REST
* mejor experiencia para consumidores del API

## Acceso local a Swagger

Con la aplicación ejecutándose localmente:

```text
http://localhost:8080/swagger-ui.html
```

El documento OpenAPI JSON queda disponible en:

```text
http://localhost:8080/api-docs
```

## Ejemplos curl / Postman

### Consultar mascota

```bash
curl --location 'http://localhost:8080/api/pet/10000023'
```

### Crear mascota

```bash
curl --location 'http://localhost:8080/api/pet' \
  --header 'Content-Type: application/json' \
  --data '{
    "id": 10000023,
    "status": "available",
    "name": "testingPet1"
  }'
```

### Consultar dueño

```bash
curl --location 'http://localhost:8080/api/owners/1'
```

### Crear dueño

```bash
curl --location 'http://localhost:8080/api/owners' \
  --header 'Content-Type: application/json' \
  --data '{
    "name": "Jane Doe",
    "email": "jane.doe@example.com",
    "phone": "+525512345678"
  }'
```

---

# Validaciones

Se agregó Spring Validation para garantizar validaciones básicas de entrada y mantener contratos HTTP más robustos.

---

# Seguridad

Analicé la posibilidad de agregar autenticación JWT y configuración completa de Spring Security.

Sin embargo decidí no implementar seguridad completa debido a que:

* el ejercicio no define usuarios
* no existe Identity Provider
* no hay flujo OAuth2 definido
* podría introducir complejidad artificial

Aun así, la arquitectura fue diseñada considerando que Spring Security podría integrarse posteriormente sin afectar significativamente la estructura del proyecto.

---

# Persistencia

Se agregó una conexión local a PostgreSQL para demostrar un flujo simple con persistencia propia.

La configuración usa variables de entorno para no fijar credenciales sensibles en el código:

```yaml
SPRING_DATASOURCE_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
```

El ejemplo persistido actualmente es el registro y consulta de dueños de mascotas mediante:

```text
POST /api/owners
GET /api/owners/{ownerId}
```

En tests se utiliza H2 en memoria para mantener el build independiente de una base de datos local.

---

# Calidad y mantenibilidad

Durante el desarrollo prioricé:

* legibilidad
* separación clara de responsabilidades
* bajo acoplamiento
* facilidad de extensión
* claridad arquitectónica

Mi intención fue modelar una solución cercana a escenarios reales de producción y no únicamente cumplir el requerimiento funcional mínimo.

## Quality Gates

El proyecto incluye verificaciones locales con:

* Checkstyle
* PMD
* SpotBugs

Para ejecutar pruebas y análisis estático:

```bash
./gradlew check
```

En Windows:

```bash
.\gradlew.bat check
```

Reportes generados:

```text
build/reports/checkstyle/
build/reports/pmd/
build/reports/spotbugs/
```

---

# Reflexión Final

Uno de los puntos más importantes que identifiqué al analizar este ejercicio fue que probablemente el objetivo real no consistía únicamente en desarrollar endpoints simples, sino demostrar:

* capacidad de análisis
* criterio arquitectónico
* toma de decisiones técnicas
* entendimiento de contexto enterprise
* experiencia estructurando soluciones mantenibles

Por esa razón intenté que cada decisión implementada tuviera una justificación técnica clara y coherente con el alcance del proyecto.

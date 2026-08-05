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

El objetivo de esta separación es mantener una arquitectura clara y permitir que cada capa incorpore nuevos roles técnicos sin alterar sus límites. Los siguientes paquetes son posibilidades de crecimiento, no una estructura que deba crearse anticipadamente: solo deben existir cuando haya componentes reales con esa responsabilidad.

Por ejemplo, si la capa de presentación evoluciona, podría incorporar:

```text
presentation
├── controller
├── advice
├── documentation
└── filter
```

| Componente | Responsabilidad | Por qué pertenece a `presentation` |
|---|---|---|
| `controller` | Recibir requests HTTP, aplicar validación de entrada, delegar el caso de uso y construir la respuesta HTTP. | Es el punto de entrada REST y traduce el protocolo HTTP hacia operaciones de la aplicación. |
| `advice` | Centralizar comportamiento de Spring MVC mediante `@ControllerAdvice` o `@RestControllerAdvice`, por ejemplo traducir excepciones a códigos y cuerpos de error HTTP. | La decisión sobre `status`, headers y formato de error pertenece al contrato HTTP, no a la lógica de negocio. |
| `documentation` | Agrupar artefactos de documentación ligados a la API expuesta, como interfaces anotadas de los endpoints, ejemplos de request/response o customizers específicos del contrato REST. | Describe la superficie pública HTTP. La configuración global de SpringDoc continúa en `common/config` y la documentación general del proyecto permanece en archivos Markdown. |
| `filter` | Procesar preocupaciones propias del límite HTTP antes o después del controller, como correlation IDs, normalización de headers o logging de requests. | Un filtro servlet opera directamente sobre `HttpServletRequest` y `HttpServletResponse`, por lo que forma parte de la entrada web. Si el filtro implementa una preocupación transversal completa, como seguridad, podría requerir un paquete especializado en `common`. |

### Ejemplo concreto de evolución de `presentation`

Supongamos que la aplicación incorpora un proceso de adopción utilizado por refugios, aplicaciones móviles y organizaciones asociadas. En producción comienzan a aparecer dos necesidades habituales:

* soporte necesita rastrear una solicitud completa cuando un consumidor reporta un error
* todos los consumidores requieren el mismo contrato de errores y una especificación OpenAPI precisa

La capa podría evolucionar con los siguientes componentes:

```text
presentation
├── controller
│   └── AdoptionController
├── advice
│   └── AdoptionExceptionAdvice
├── documentation
│   └── AdoptionApiDocumentation
└── filter
    └── CorrelationIdFilter
```

* `CorrelationIdFilter` recibe primero la petición. Conserva el header `X-Correlation-Id` enviado por el consumidor o genera uno nuevo, lo agrega al contexto de logging y lo devuelve en la respuesta. No decide si la adopción está permitida.
* `AdoptionController` expone `POST /api/adoptions`, valida la estructura básica del request y delega la operación a `AdoptionService`. No calcula costos ni consulta directamente repositorios o APIs externas.
* `AdoptionApiDocumentation` describe el endpoint, sus headers, ejemplos y posibles respuestas. Podría ser una interfaz anotada que implemente el controller para evitar cargarlo con metadatos extensos.
* `AdoptionExceptionAdvice` traduce una excepción de negocio, por ejemplo `PetNotEligibleForAdoptionException`, a una respuesta HTTP `409 Conflict` con un cuerpo de error uniforme y el correlation ID. No determina por qué la mascota no es elegible.

Los componentes se relacionan dentro del límite HTTP de esta forma:

```text
request
  -> CorrelationIdFilter
  -> AdoptionController
  -> business

business exception
  -> AdoptionExceptionAdvice
  -> HTTP error response

AdoptionApiDocumentation
  -> describe el contrato expuesto por AdoptionController
```

El filtro prepara el contexto de la petición, el controller actúa como entrada, el advice adapta los errores a HTTP y la documentación describe el contrato. Ninguno implementa reglas de adopción.

De igual manera, la capa de negocio podría incorporar roles más especializados:

```text
business
├── service
├── validator
└── strategy
```

| Componente | Responsabilidad | Por qué pertenece a `business` |
|---|---|---|
| `service` | Orquestar el caso de uso, coordinar mappers, repositorios o clientes externos y aplicar decisiones de éxito o error. | Representa las operaciones de la aplicación y mantiene a los controllers libres de lógica de negocio. |
| `validator` | Evaluar reglas de negocio que requieren contexto o estado, por ejemplo verificar si una operación está permitida para la situación actual. | Estas reglas expresan políticas del caso de uso. No debe confundirse con Jakarta Bean Validation, que valida la forma básica de los datos de entrada. |
| `strategy` | Encapsular variantes intercambiables de una regla o algoritmo de negocio que un service selecciona según el contexto. | Las variantes representan políticas de negocio, no detalles HTTP ni de integración. Solo se justifica cuando existen alternativas reales; para una única implementación sería una abstracción innecesaria. |

### Ejemplo concreto de evolución de `business`

En el mismo proceso de adopción, supongamos que la organización opera con refugios municipales y privados. Con el tiempo aparecen reglas que ya no caben razonablemente dentro de un único método:

* una mascota solo puede adoptarse si está disponible, tiene su esquema sanitario completo y no posee otra solicitud aprobada
* un solicitante no puede tener más adopciones activas que el límite definido por el refugio
* algunos refugios cobran una cuota estándar, otros subsidian mascotas mayores y las campañas municipales pueden eliminar la cuota

La capa podría evolucionar así:

```text
business
├── service
│   └── AdoptionService
├── validator
│   └── AdoptionEligibilityValidator
└── strategy
    ├── AdoptionFeeStrategy
    ├── StandardAdoptionFeeStrategy
    └── SponsoredAdoptionFeeStrategy
```

* `AdoptionService` dirige el caso de uso: obtiene la mascota y el solicitante, solicita la validación de elegibilidad, selecciona la estrategia de cuota, registra la adopción y construye el resultado.
* `AdoptionEligibilityValidator` concentra reglas que determinan si la operación puede realizarse. Puede evaluar conjuntamente el estado de la mascota, las adopciones del solicitante y la política del refugio. Si una regla falla, produce una excepción de negocio específica; no genera códigos HTTP.
* `AdoptionFeeStrategy` define el contrato para calcular la cuota. `StandardAdoptionFeeStrategy` aplica la tarifa normal y `SponsoredAdoptionFeeStrategy` aplica el subsidio correspondiente. El service selecciona la implementación usando datos del refugio o de la campaña.

La colaboración dentro de la capa sería:

```text
AdoptionService
  -> AdoptionEligibilityValidator
  -> AdoptionFeeStrategy seleccionada
  -> resultado del caso de uso
```

Aquí el service conserva la orquestación, el validator mantiene agrupadas las condiciones de elegibilidad y las strategies aíslan políticas de cálculo que realmente varían. El controller no conoce ninguna strategy y el validator no coordina todo el flujo.

Así, los ejemplos son válidos siempre que se respete el criterio principal: la ubicación la determina la responsabilidad del componente, no su anotación de Spring ni la posibilidad de que algún día pueda existir. En particular:

* una clase que traduce errores a HTTP pertenece a `presentation`, aunque observe excepciones producidas por `business`
* una validación de formato del request pertenece al contrato de entrada, mientras que una regla que decide si la operación es válida pertenece a `business`
* la configuración técnica reutilizable permanece en `common`, aunque configure componentes utilizados por otras capas
* no se deben crear paquetes vacíos ni introducir `validator` o `strategy` hasta que el caso de uso los necesite

Actualmente `GlobalExceptionHandler` se encuentra en `common/exception` porque el proyecto agrupa ahí el manejo transversal de errores. Por tanto, `presentation/advice` representa una alternativa de evolución si en el futuro se decide separar explícitamente la traducción HTTP de las excepciones compartidas; no debe crearse como un paquete paralelo mientras el handler actual conserve esa responsabilidad. De forma equivalente, `OpenApiConfig` permanece en `common/config`: `presentation/documentation` solo tendría sentido para artefactos específicos de los endpoints que no sean configuración global.

Este enfoque mantiene estable la arquitectura y separadas las responsabilidades, sin convertir el crecimiento hipotético en sobreingeniería.


---

# Guía conceptual para componentes, interfaces y naming

Esta sección establece criterios de diseño para evitar trasladar mecánicamente costumbres entre Java, C#, Spring, .NET u otros ecosistemas. No existe una especificación universal que asigne un sufijo obligatorio a cada tipo de clase. Sí existen estereotipos de framework, patrones de diseño, convenciones de lenguaje y vocabulario arquitectónico ampliamente reconocidos.

La convención adoptada en este proyecto parte de una regla:

> El nombre de una clase debe comunicar su responsabilidad principal; su anotación o registro en el contenedor solo debe comunicar cómo participa en el framework.

Por tanto, conviene separar tres decisiones relacionadas, pero distintas:

1. **Responsabilidad:** qué hace la clase y qué razón tendría para cambiar.
2. **Abstracción:** si otros componentes deben depender de un contrato o de la clase concreta.
3. **Integración técnica:** cómo se crea, descubre o administra la instancia, por ejemplo mediante Spring.

Una clase no se convierte conceptualmente en servicio solo porque sea un bean, ni necesita una interfaz únicamente porque se inyecte.

## Estereotipos de Spring: `@Component` y `@Service`

Para Spring, `@Component` es el estereotipo genérico de una clase administrada por el contenedor. `@Service`, `@Repository` y `@Controller` son especializaciones de `@Component`: permiten el mismo descubrimiento básico, pero expresan un rol más preciso y pueden ser utilizados por herramientas, aspectos o comportamiento adicional del framework.

| Estereotipo | Significado conceptual | Uso en este proyecto |
|---|---|---|
| `@Controller` / `@RestController` | Punto de entrada de la capa web. Traduce HTTP hacia una operación de la aplicación. | Controllers de `presentation`. |
| `@Service` | Operación de negocio o fachada de servicios. El equipo puede acotar esta semántica. | Casos de uso, lógica de negocio y orquestación en `business`. |
| `@Repository` | Acceso a persistencia con semántica de repositorio. En Spring también participa en la traducción de excepciones de persistencia. | Repositorios de `data` cuando existe almacenamiento propio. |
| `@Component` | Colaborador administrado por Spring cuyo rol no corresponde a un estereotipo más específico. | Mappers, validadores, resolvers u otros colaboradores técnicos cuando necesitan inyección o ciclo de vida administrado. |
| `@Configuration` | Fuente explícita de definiciones y composición de beans. | Configuración técnica en `common/config`. |

Dos clases pueden ser equivalentes para el contenedor y, aun así, no ser equivalentes para quien lee el código. `@Service` comunica intención arquitectónica; `@Component` solo comunica pertenencia genérica al contexto de Spring. Por eso debe utilizarse el estereotipo más específico que describa honestamente el rol.

`Component` normalmente no debe usarse como sufijo del nombre. `AdoptionEligibilityValidator` anotado con `@Component` conserva un nombre más informativo que `AdoptionEligibilityComponent`. La anotación describe su integración con Spring; `Validator` describe su responsabilidad.

Tampoco todo objeto debe ser un bean. Un value object, un DTO, una entity o una clase pequeña creada directamente no necesita ser administrada por Spring si no requiere inyección, configuración, interceptores ni un ciclo de vida gestionado.

## Cuándo crear una interfaz

Una interfaz representa un contrato o una capacidad. No es un requisito ceremonial de la inyección de dependencias ni una copia de la API pública de cada clase.

### Una interfaz está justificada cuando

* existen dos o más implementaciones reales, por ejemplo estrategias de cuota estándar y subsidiada
* el consumidor debe permanecer aislado de un detalle externo o reemplazable, como un proveedor HTTP, almacenamiento, mensajería o reloj del sistema
* define un límite arquitectónico estable entre módulos, capas o librerías que pueden evolucionar de manera independiente
* expresa una capacidad que diferentes tipos pueden implementar o una familia de políticas que un consumidor puede utilizar de manera uniforme
* se necesita seleccionar implementaciones por configuración o contexto
* forma parte de una API que terceros deben implementar

Las tres razones centrales de esta lista pueden parecer equivalentes, pero protegen cosas diferentes. Los siguientes ejemplos son conceptuales y no representan nuevas clases que deban agregarse anticipadamente al proyecto.

### Aislar al consumidor de un detalle externo o reemplazable

El **consumidor** es la clase que necesita una colaboración para completar su responsabilidad. El **detalle** es una decisión que no debería conocer: qué librería HTTP se usa, qué proveedor remoto responde, si los datos vienen de PostgreSQL o de memoria, o si un evento se publica en Kafka o RabbitMQ.

Supongamos que `PetService` necesita consultar una mascota. Una implementación fuertemente acoplada podría verse así:

```java
@Service
public class PetService {

    private final RestClient restClient;

    public PetResponseDto getPetById(Long petId) {
        PetstorePetDto externalPet = restClient.get()
                .uri("https://petstore.swagger.io/v2/pet/{petId}", petId)
                .retrieve()
                .body(PetstorePetDto.class);

        // mapping y lógica del caso de uso
    }
}
```

El problema no es que `RestClient` sea una mala tecnología. El problema es que el service conoce simultáneamente:

* la URL y el protocolo HTTP
* la librería utilizada para llamar al proveedor
* el DTO particular de Swagger Petstore
* la lógica del caso de uso

Cambiar a otro proveedor, agregar un caché o modificar el contrato externo obligaría a editar la clase de negocio. Además, los detalles HTTP podrían propagarse hacia otras capas.

Existen dos niveles posibles de aislamiento.

#### Aislar únicamente la tecnología HTTP

Si Swagger Petstore es una dependencia aceptada y estable, pero se quiere ocultar cómo se consume, puede existir un contrato de integración:

```java
public interface PetstoreClient {

    PetstorePetDto getPetById(Long petId);
}
```

```java
@Component
public class RestClientPetstoreClient implements PetstoreClient {

    private final RestClient restClient;

    @Override
    public PetstorePetDto getPetById(Long petId) {
        return restClient.get()
                .uri("/pet/{petId}", petId)
                .retrieve()
                .body(PetstorePetDto.class);
    }
}
```

Ahora `PetService` consume `PetstoreClient` y deja de conocer `RestClient`, URLs y manejo HTTP. Sin embargo, todavía conoce que el proveedor es Petstore y recibe su DTO externo. El contrato protege frente al cambio de librería o mecanismo HTTP, no frente al reemplazo completo del proveedor.

#### Aislar también al proveedor externo

Si el negocio debería poder obtener mascotas desde Petstore, una base local u otro proveedor sin distinguirlos, el contrato debe usar el lenguaje de la aplicación:

```java
public interface PetCatalog {

    Pet findById(Long petId);
}
```

```java
@Component
public class PetstorePetCatalog implements PetCatalog {

    private final RestClient restClient;
    private final PetMapper petMapper;

    @Override
    public Pet findById(Long petId) {
        PetstorePetDto externalPet = restClient.get()
                .uri("/pet/{petId}", petId)
                .retrieve()
                .body(PetstorePetDto.class);

        return petMapper.toPet(externalPet);
    }
}
```

Podrían aparecer después otras implementaciones legítimas:

```text
PetCatalog
├── PetstorePetCatalog
├── DatabasePetCatalog
└── CachedPetCatalog
```

El flujo queda conceptualmente así:

```text
PetService
  -> PetCatalog
       -> PetstorePetCatalog -> RestClient -> Swagger Petstore
       -> DatabasePetCatalog -> PostgreSQL
       -> CachedPetCatalog   -> caché + otro catálogo
```

`PetService` solo pide una mascota mediante un contrato propio del caso de uso. No sabe qué implementación resolvió la consulta. Esto aplica el principio de inversión de dependencias: la política de negocio no depende directamente del detalle técnico; ambos se relacionan mediante una abstracción adecuada.

El contrato no debe filtrar aquello que pretende ocultar. Una interfaz llamada `PetCatalog` que devuelve `PetstorePetDto`, `ResponseEntity` o excepciones específicas de `RestClient` seguiría acoplando al consumidor con Petstore o HTTP, aunque formalmente exista una interfaz.

La misma idea se aplica a otros detalles:

| Necesidad del consumidor | Contrato estable | Posibles detalles ocultos |
|---|---|---|
| guardar dueños | `OwnerRepository` | PostgreSQL, memoria, otro motor |
| publicar una adopción aprobada | `AdoptionEventPublisher` | Kafka, RabbitMQ, publicación en memoria |
| enviar una notificación | `NotificationSender` | correo, SMS, push |
| obtener la hora actual | `Clock` | reloj real, reloj fijo de una prueba |

Para el tiempo no sería necesario inventar `CurrentTimeProvider`: Java ya ofrece `java.time.Clock` como abstracción inyectable. El caso de uso puede ejecutar `Instant.now(clock)`; producción usa `Clock.systemUTC()` y una prueba usa `Clock.fixed(...)`. La regla es depender de una abstracción útil, no crear obligatoriamente una interfaz propia.

Este aislamiento está justificado cuando el detalle es realmente volátil, externo, costoso o ajeno a la responsabilidad del consumidor. Si una clase interna estable se utiliza de una sola manera y no filtra preocupaciones indebidas, una dependencia concreta puede ser suficiente.

### Definir un límite arquitectónico estable

Un límite arquitectónico aparece cuando dos unidades de software necesitan colaborar, pero deben poder evolucionar con cierto grado de independencia. Las unidades pueden ser:

* capas dentro de una aplicación
* módulos Gradle o Maven
* librerías publicadas y sus consumidores
* componentes mantenidos por equipos distintos
* servicios desplegados independientemente

La interfaz funciona como el punto de acuerdo entre ambos lados. **Estable** no significa que nunca cambie: significa que cambia cuando cambia el contrato del negocio, no cada vez que cambia la implementación interna.

Por ejemplo, `presentation` necesita iniciar una adopción, pero no debería conocer cómo `business` valida elegibilidad, calcula la cuota o persiste el resultado. El límite podría expresar un caso de uso:

```java
public interface CreateAdoptionUseCase {

    AdoptionResult createAdoption(CreateAdoptionCommand command);
}
```

El controller depende solamente de ese contrato:

```java
@RestController
public class AdoptionController {

    private final CreateAdoptionUseCase createAdoptionUseCase;

    @PostMapping("/api/adoptions")
    public ResponseEntity<AdoptionResponseDto> create(
            @Valid @RequestBody AdoptionRequestDto request) {
        CreateAdoptionCommand command = toCommand(request);
        AdoptionResult result = createAdoptionUseCase.createAdoption(command);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(result));
    }
}
```

La implementación de negocio puede evolucionar internamente:

```java
@Service
public class AdoptionService implements CreateAdoptionUseCase {

    private final AdoptionEligibilityValidator eligibilityValidator;
    private final AdoptionFeeStrategyResolver feeStrategyResolver;
    private final AdoptionRepository adoptionRepository;

    @Override
    public AdoptionResult createAdoption(CreateAdoptionCommand command) {
        // orquestación del caso de uso
    }
}
```

El contrato mantiene la dirección de dependencia:

```text
presentation
    -> CreateAdoptionUseCase
          <- AdoptionService
                 -> validators, strategies, repositories
```

Si `AdoptionService` divide un validator, agrega una strategy, cambia el repositorio o reorganiza sus métodos privados, `AdoptionController` no necesita cambiar. El controller solo cambia cuando se modifica lo que el caso de uso promete: sus datos de entrada, resultado, errores contractuales o semántica.

Este tipo de interfaz resulta especialmente valioso si `presentation` y `business` son módulos compilables por separado o si el contrato se publica como librería. Permite que el módulo consumidor compile contra una superficie pequeña y estable, mientras las implementaciones permanecen internas.

No toda separación de paquetes requiere una interfaz. Si ambas clases pertenecen al mismo módulo, cambian siempre juntas y no existe una dirección de dependencia que proteger, insertar una interfaz entre cada pareja solo añade navegación. Una frontera real debe poder explicarse:

```text
¿Quién consume el contrato?
¿Qué implementación queda oculta?
¿Qué parte puede cambiar sin obligar a cambiar al consumidor?
```

Si no se pueden responder esas preguntas, probablemente no existe todavía un límite arquitectónico que necesite una interfaz.

### Expresar una capacidad común o una familia de políticas

Esta razón no depende necesariamente de infraestructura ni de capas. La interfaz permite que un consumidor trate de forma uniforme objetos de clases distintas porque todos prometen una misma capacidad.

#### Capacidad compartida por tipos diferentes

Supongamos que varios hechos del negocio pueden producir información de auditoría:

```java
public interface Auditable {

    AuditEntry toAuditEntry();
}
```

Tipos que no comparten una clase padre de negocio pueden implementar la capacidad:

```java
public class AdoptionApprovedEvent implements Auditable {

    @Override
    public AuditEntry toAuditEntry() {
        return new AuditEntry("ADOPTION_APPROVED", adoptionId, occurredAt);
    }
}
```

```java
public class OwnerContactChangedEvent implements Auditable {

    @Override
    public AuditEntry toAuditEntry() {
        return new AuditEntry("OWNER_CONTACT_CHANGED", ownerId, occurredAt);
    }
}
```

Un consumidor puede operar sobre cualquiera de ellos:

```java
public class AuditPublisher {

    public void publish(Auditable auditable) {
        AuditEntry auditEntry = auditable.toAuditEntry();
        // persistir o publicar la entrada
    }
}
```

La relación no significa que una adopción “sea un tipo de” cambio de dueño. Significa que ambos objetos **pueden ser auditados** mediante el mismo contrato. La interfaz modela una capacidad transversal sin forzar una jerarquía de herencia artificial.

Una prueba práctica consiste en preguntar:

> ¿Existe un consumidor real que pueda recibir esta interfaz y trabajar correctamente con cualquiera de sus implementaciones?

Si nadie consume `Auditable` de manera polimórfica y la interfaz solo sirve para etiquetar clases, puede ser innecesaria. Los marker interfaces sin métodos solo se justifican cuando un framework o infraestructura consulta explícitamente esa marca; en otros casos una anotación puede comunicar mejor la metadata.

#### Familia de políticas intercambiables

`PetEligibilityPolicy` representa una idea ligeramente distinta. No es una capacidad implementada por objetos de dominio heterogéneos, sino el contrato común de varias políticas que responden la misma pregunta:

```java
public interface PetEligibilityPolicy {

    EligibilityDecision evaluate(Pet pet, Applicant applicant);
}
```

```java
public class MunicipalShelterEligibilityPolicy
        implements PetEligibilityPolicy {

    @Override
    public EligibilityDecision evaluate(Pet pet, Applicant applicant) {
        // reglas del refugio municipal
    }
}
```

```java
public class PrivateShelterEligibilityPolicy
        implements PetEligibilityPolicy {

    @Override
    public EligibilityDecision evaluate(Pet pet, Applicant applicant) {
        // reglas del refugio privado
    }
}
```

`AdoptionService` o un resolver selecciona la política aplicable y la utiliza sin contener todas las variantes en una cadena de `if`:

```text
AdoptionService
  -> PetEligibilityPolicy
       -> MunicipalShelterEligibilityPolicy
       -> PrivateShelterEligibilityPolicy
```

Aquí la interfaz expresa una familia de algoritmos o reglas intercambiables; conceptualmente también participa el patrón Strategy. Está justificada cuando las políticas realmente varían y el consumidor debe tratarlas de manera uniforme. Si solo existe una regla simple y no hay evidencia de variantes, una clase concreta o incluso un método dentro del service puede ser suficiente.

En resumen:

| Motivo | Qué protege o expresa | Pregunta de validación |
|---|---|---|
| aislar un detalle | Evita que una decisión técnica o proveedor se filtre al caso de uso. | ¿Podría cambiar el mecanismo sin reescribir al consumidor? |
| límite arquitectónico | Estabiliza el acuerdo entre unidades que evolucionan separadamente. | ¿Qué módulo consume el contrato y qué puede cambiar detrás de él? |
| capacidad común | Permite operar igual sobre tipos distintos. | ¿Existe un consumidor polimórfico real? |
| familia de políticas | Permite seleccionar variantes de una misma decisión o algoritmo. | ¿Existen reglas alternativas reales con el mismo propósito? |

### Una interfaz normalmente no está justificada cuando

* existe una única implementación y no hay un límite ni una variación concreta que proteger
* se crea exclusivamente porque “todos los services deben tener interfaz”
* repite exactamente todos los métodos públicos de una clase sin expresar una abstracción propia
* su única razón es facilitar mocks
* representa una variación hipotética sin evidencia en los requerimientos

La pregunta útil no es “¿podría existir otra implementación algún día?”, porque casi cualquier clase podría cambiar. La pregunta es:

> ¿Qué decisión relevante queda protegida si el consumidor depende de este contrato?

Si no existe una respuesta concreta, depender de la clase puede ser la opción más simple y honesta. Extraer una interfaz más adelante suele ser un refactor pequeño cuando aparece una segunda implementación o un límite real.

### Interfaces y pruebas

Históricamente algunos frameworks de mocking trabajaban mejor con interfaces o exigían métodos virtuales. Esa restricción técnica influyó en muchas convenciones de Java y .NET, pero no constituye por sí misma una regla de diseño actual:

* Mockito permite crear mocks tanto de interfaces como de clases concretas
* el contenedor de .NET permite registrar un contrato con su implementación o registrar directamente un tipo concreto
* Spring puede inyectar interfaces o clases concretas

Las interfaces siguen haciendo explícitos los contratos y pueden simplificar dobles de prueba, pero la facilidad de mocking debe ser una consecuencia de un buen límite, no la razón única para introducirlo. Si probar una clase exige simular demasiados colaboradores, primero conviene revisar sus responsabilidades y su acoplamiento.

### Cómo nombrar una interfaz y sus implementaciones

Las convenciones dependen del lenguaje y no deben mezclarse:

* En Java se utilizan nombres como `PetService`, `PetRepository` o `AdoptionFeeStrategy`, sin prefijo `I`.
* En .NET la convención pública utiliza `IPetService`, `IPetRepository` o `IAdoptionFeeStrategy`.

En Java debe evitarse crear automáticamente la pareja `PetService` / `PetServiceImpl`. El sufijo `Impl` solo informa que una clase implementa algo, pero no explica qué la distingue. Cuando existe una abstracción justificada, la implementación debería nombrar su característica relevante:

| Contrato | Implementaciones expresivas |
|---|---|
| `PetCatalog` | `PetstorePetCatalog`, `DatabasePetCatalog`, `CachedPetCatalog` |
| `AdoptionFeeStrategy` | `StandardAdoptionFeeStrategy`, `SponsoredAdoptionFeeStrategy` |
| `NotificationSender` | `EmailNotificationSender`, `SmsNotificationSender` |

`DefaultPetService` puede ser razonable si realmente existe una implementación predeterminada frente a otras variantes. Si solo existe una clase y no hay un contrato necesario, `PetService` puede ser directamente la clase concreta.

En este proyecto se conservan las interfaces de servicio ya existentes porque forman parte de la arquitectura acordada. Esta guía define el criterio para nuevas abstracciones; no propone una reestructuración retroactiva.

## Naming basado en responsabilidad

Un nombre de clase debe combinar, cuando aporte claridad:

```text
concepto del negocio + rol técnico o arquitectónico
```

Por ejemplo:

```text
AdoptionEligibilityValidator
PetstoreClient
OwnerRepository
RetirementSimulationMapper
SponsoredAdoptionFeeStrategy
```

El concepto sitúa la clase en el problema; el sufijo comunica cómo colabora. `Manager`, `Helper` o `Processor` sin un concepto de negocio claro solo desplazan la ambigüedad al nombre.

### Vocabulario recomendado de responsabilidades

| Sufijo o rol | Responsabilidad que comunica | Cuándo utilizarlo | Ejemplo |
|---|---|---|---|
| `Controller` | Recibir y adaptar solicitudes de un mecanismo de entrada. | En el límite de presentación; en este proyecto, HTTP. | `AdoptionController` |
| `Service` | Exponer una operación de negocio o coordinar un caso de uso completo. | Cuando la clase representa una capacidad de la aplicación y toma decisiones de negocio u orquestación. | `AdoptionService` |
| `Repository` | Ofrecer acceso a una colección conceptual de objetos persistidos sin filtrar detalles de almacenamiento. | Persistencia propia de aggregates, entities o modelos. | `OwnerRepository` |
| `Client` | Consumir una API o protocolo externo concreto. | Cuando la dependencia remota y su tecnología son parte relevante del adaptador. | `PetstoreClient` |
| `Gateway` | Representar una frontera hacia otro sistema o subsistema mediante operaciones relevantes para la aplicación. | Cuando se desea ocultar varios detalles técnicos detrás de un límite más orientado al negocio. | `PaymentGateway` |
| `Adapter` | Traducir un contrato o modelo a otro ya existente. | Cuando una clase hace compatibles dos interfaces o tecnologías. | `PetstoreCatalogAdapter` |
| `Mapper` | Transformar estructuras de datos sin decisiones de negocio ni efectos secundarios. | Conversiones explícitas entre DTOs, models y entities. | `PetMapper` |
| `Converter` | Convertir una representación o tipo en otro, normalmente mediante una regla técnica definida. | Fechas, formatos, unidades o serialización especializada. | `CurrencyConverter` |
| `Validator` | Evaluar condiciones y reportar incumplimientos. | Validación estructural o reglas de negocio agrupadas; debe indicarse el alcance. | `AdoptionEligibilityValidator` |
| `Policy` | Encapsular una decisión o conjunto de reglas de negocio. | Cuando interesa consultar una decisión, no coordinar el flujo entero. | `AdoptionEligibilityPolicy` |
| `Strategy` | Definir una variante intercambiable de un algoritmo o política. | Solo cuando existen alternativas seleccionables. | `SponsoredAdoptionFeeStrategy` |
| `Resolver` | Elegir o determinar un resultado a partir de contexto. | Selección de una estrategia, tenant, locale o configuración aplicable. | `AdoptionFeeStrategyResolver` |
| `Provider` | Suministrar un valor, instancia o recurso, a menudo de forma diferida o dependiente del contexto. | Cuando obtener el objeto es la responsabilidad principal. | `AccessTokenProvider` |
| `Factory` | Crear objetos cuya construcción requiere una decisión o configuración encapsulada. | Cuando `new` no expresa suficientemente el proceso de creación. | `PetRequestFactory` |
| `Builder` | Construir progresivamente un objeto complejo. | Cuando hay múltiples pasos u opciones de construcción. | `AdoptionReportBuilder` |
| `Handler` | Atender un tipo concreto de mensaje, comando, evento o error. | Arquitecturas orientadas a mensajes o dispatch explícito. | `AdoptionApprovedEventHandler` |
| `Listener` / `Subscriber` | Reaccionar a eventos emitidos por otro componente. | Consumo de eventos; no debería ocultar la lógica principal del caso de uso. | `AdoptionNotificationListener` |
| `Publisher` | Publicar eventos o mensajes. | Cuando la clase encapsula el mecanismo de publicación. | `AdoptionEventPublisher` |
| `Coordinator` / `Orchestrator` | Coordinar varios participantes o un workflow prolongado sin apropiarse de sus reglas internas. | Flujos distribuidos o de múltiples pasos cuya coordinación merece una clase explícita. | `AdoptionWorkflowCoordinator` |
| `Facade` | Ofrecer una entrada simplificada a un subsistema complejo. | Cuando varios consumidores necesitan una API estable y reducida. | `ShelterOperationsFacade` |
| `Manager` | Administrar explícitamente el ciclo de vida, estado o conjunto de recursos. | Solo cuando existe algo identificable que se abre, renueva, registra, bloquea, libera o cierra. | `ConnectionManager` |
| `Job` / `Scheduler` | Ejecutar o programar trabajo periódico o diferido. | Procesos batch, cron o tareas recurrentes. | `ExpiredReservationJob` |
| `Config` / `Configuration` | Componer infraestructura o declarar beans. | Configuración ejecutable del framework. | `RestClientConfig` |
| `Properties` | Representar propiedades externas tipadas. | Binding de configuración, sin lógica de negocio. | `PetstoreProperties` |

Esta tabla es un vocabulario de trabajo, no una obligación de utilizar un sufijo. Los objetos de dominio, DTOs, entities, enums, excepciones y value objects suelen nombrarse por lo que representan: `Pet`, `Owner`, `AdoptionRequestDto`, `OwnerEntity`, `PetStatus`, `PetNotFoundException`, `Money`.

## Sufijos que requieren especial cuidado

### `Service`

No debe significar simplemente “clase con métodos” o “bean inyectable”. En esta arquitectura comunica una operación de negocio o la orquestación de un caso de uso. Si una clase solo transforma datos, valida, crea objetos o llama a un proveedor, `Mapper`, `Validator`, `Factory` o `Client` suelen describirla mejor.

Un `Service` puede coordinar repositorios, clientes, mappers y políticas. Eso no significa que deba absorber todas sus responsabilidades. Si el nombre termina creciendo hacia `PetValidationMappingNotificationService`, probablemente existen varias razones de cambio que deben separarse.

### `Helper` y `Util`

Son nombres débiles porque describen que una clase “ayuda”, pero no qué responsabilidad posee. Antes de utilizarlos, debe buscarse un nombre más específico:

| Nombre ambiguo | Alternativa basada en responsabilidad |
|---|---|
| `PetHelper` | `PetMapper`, `PetValidator`, `PetFactory` o `PetNameFormatter` |
| `DateUtil` | `RetirementDateCalculator` o usar directamente `java.time` |
| `SecurityHelper` | `PayloadDecryptor`, `TokenValidator` o `AccessTokenProvider` |

`Util` puede aceptarse para un conjunto pequeño, cohesivo, puro y verdaderamente transversal de operaciones técnicas. Aun así, una clase utilitaria que crece continuamente suele indicar responsabilidades no identificadas. `Helper` debería ser excepcional y nunca funcionar como contenedor de código que no se supo ubicar.

### `Manager`

`Manager` es válido cuando la clase administra el ciclo de vida o estado de recursos: conexiones, sesiones, locks, cachés o registros. No debe utilizarse como sinónimo prestigioso de `Service`.

`AdoptionManager` es ambiguo: podría aprobar adopciones, asignar personal, persistir solicitudes o coordinar notificaciones. `AdoptionService`, `AdoptionWorkflowCoordinator` o `AdoptionRepository` hacen explícita cada responsabilidad. En cambio, `SessionManager` puede ser correcto si abre, renueva y cierra sesiones.

### `Provider`

Un provider responde esencialmente “dame el valor o recurso aplicable”. Puede encapsular carga diferida, contexto o renovación, pero no debería ejecutar un caso de uso completo.

`AccessTokenProvider` puede devolver un token vigente y renovarlo cuando caduca. `AdoptionProvider` no comunica qué proporciona y probablemente oculta una responsabilidad de service, repository o client.

### `Processor`

`Processor` solo es claro cuando existe una unidad de entrada y una transformación o pipeline reconocible, por ejemplo `BatchPetImportProcessor`. Si el nombre no permite saber qué entra, qué sale o qué etapa representa, conviene reemplazarlo por `Handler`, `Validator`, `Mapper`, `Service` u otro rol concreto.

## Procedimiento para nombrar una nueva clase

Antes de elegir un sufijo:

1. Escribir una frase: “Esta clase es responsable de…”.
2. Identificar su única razón principal de cambio.
3. Determinar si pertenece a negocio, presentación, persistencia, integración o configuración transversal.
4. Elegir primero el concepto del negocio y después el rol más preciso.
5. Comprobar que el nombre no promete más de lo que la clase hace.
6. Revisar si palabras como `And`, `Or`, `Helper`, `Manager`, `Util` o `Processor` están ocultando más de una responsabilidad.
7. Crear una interfaz solo si existe un contrato, límite o variación que pueda explicarse concretamente.

Ejemplo:

```text
Responsabilidad: obtener mascotas desde Swagger Petstore
Capa: integration
Rol: cliente de un sistema externo
Nombre: PetstoreClient

Responsabilidad: transformar el DTO externo en la respuesta pública
Capa: data
Rol: mapper puro
Nombre: PetMapper

Responsabilidad: coordinar consulta, transformación y metadata transaccional
Capa: business
Rol: servicio de aplicación
Nombre: PetService
```

## Regla adoptada para este proyecto

Dentro de `Pets` se seguirá este criterio:

* utilizar el estereotipo de Spring más específico para el rol real
* reservar `Service` para lógica de negocio y orquestación
* nombrar colaboradores especializados como `Client`, `Mapper`, `Validator`, `Strategy`, `Provider`, `Factory` o el rol correspondiente
* evitar `Helper`, `Util`, `Manager`, `Processor` e `Impl` cuando exista un nombre más informativo
* no crear interfaces de manera automática para cada bean
* conservar las interfaces existentes y evaluar las nuevas según contratos, límites y variantes reales
* respetar las convenciones idiomáticas del lenguaje; una regla de C# no debe copiarse literalmente a Java
* preferir una clase concreta sencilla antes que una abstracción especulativa

## Referencias conceptuales

* [Spring Framework: classpath scanning y estereotipos](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html)
* [Spring Framework: definición de `@Service`](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/stereotype/Service.html)
* [Mockito: mocks de clases concretas e interfaces](https://site.mockito.org/)
* [.NET: fundamentos de inyección de dependencias](https://learn.microsoft.com/en-us/dotnet/core/extensions/dependency-injection/basics)
* [.NET: nombres de clases, estructuras e interfaces](https://learn.microsoft.com/en-us/dotnet/standard/design-guidelines/names-of-classes-structs-and-interfaces)
* [Java Language Specification: convenciones de nombres](https://docs.oracle.com/en/java/javase/26/docs/specs/jls/jls-6.html#jls-6.1)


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

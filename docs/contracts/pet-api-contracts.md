---
title: pet-api-contracts
type: note
permalink: pets-docs/contracts/pet-api-contracts
---

# Pet API Data Contracts

Este documento define los contratos de datos esperados para la implementación de la API local y su integración con Swagger Petstore.

La intención es separar claramente:

* contratos públicos de entrada
* contratos públicos de salida
* contratos externos provenientes de Swagger Petstore
* modelo interno usado por la capa de negocio

---

# 1. Request DTOs

## PetRequestDto

Paquete sugerido:

```text
com.marcosmachorro.techtest.petsapi.data.dto.request
```

Clase:

```text
PetRequestDto
```

Representa el cuerpo recibido por el endpoint:

```http
POST /api/pet
```

Contrato JSON esperado:

```json
{
  "id": 10000023,
  "status": "available",
  "name": "testingPet1"
}
```

Campos esperados:

| Campo    | Tipo Java | Requerido | Validación sugerida     |
| -------- | --------- | --------: | ----------------------- |
| `id`     | `Long`    |        Sí | `@NotNull`, `@Positive` |
| `status` | `String`  |        Sí | `@NotBlank`             |
| `name`   | `String`  |        Sí | `@NotBlank`             |

---

# 2. Response DTOs

## PetResponseDto

Paquete sugerido:

```text
com.marcosmachorro.techtest.petsapi.data.dto.response
```

Clase:

```text
PetResponseDto
```

Representa la respuesta pública del endpoint:

```http
GET /api/pet/{petId}
```

Contrato JSON esperado:

```json
{
  "id": 10000023,
  "name": "testingPet",
  "status": "available"
}
```

Campos esperados:

| Campo    | Tipo Java | Requerido |
| -------- | --------- | --------: |
| `id`     | `Long`    |        Sí |
| `name`   | `String`  |        Sí |
| `status` | `String`  |        Sí |

---

## PetCreatedResponseDto

Paquete sugerido:

```text
com.marcosmachorro.techtest.petsapi.data.dto.response
```

Clase:

```text
PetCreatedResponseDto
```

Representa la respuesta pública del endpoint:

```http
POST /api/pet
```

Contrato JSON esperado:

```json
{
  "transactionId": "550e8400-e29b-41d4-a716-446655440000",
  "dateCreated": "2026-06-04T21:30:00-06:00",
  "status": true,
  "name": "testingPet1"
}
```

Campos esperados:

| Campo           | Tipo Java        | Requerido | Origen                                                             |
| --------------- | ---------------- | --------: | ------------------------------------------------------------------ |
| `transactionId` | `String`         |        Sí | Generado en `PetServiceImpl` usando `UUID.randomUUID().toString()` |
| `dateCreated`   | `OffsetDateTime` |        Sí | Generado en `PetServiceImpl` usando `OffsetDateTime.now()`         |
| `status`        | `Boolean`        |        Sí | Definido por el service después de respuesta exitosa externa       |
| `name`          | `String`         |        Sí | Nombre de la mascota creada                                        |

---

# 3. External DTOs

## PetstorePetDto

Paquete sugerido:

```text
com.marcosmachorro.techtest.petsapi.data.dto.external
```

Clase:

```text
PetstorePetDto
```

Representa el contrato utilizado de Swagger Petstore.

Endpoints externos relacionados:

```http
GET https://petstore.swagger.io/v2/pet/{petId}
POST https://petstore.swagger.io/v2/pet
```

Contrato esperado:

```json
{
  "id": 10000023,
  "category": {
    "id": 1,
    "name": "dogs"
  },
  "name": "testingPet",
  "photoUrls": [
    "https://example.com/testing-pet.jpg"
  ],
  "tags": [
    {
      "id": 10,
      "name": "friendly"
    }
  ],
  "status": "available"
}
```

Campos esperados:

| Campo       | Tipo Java      | Requerido |
| ----------- | -------------- | --------: |
| `id`        | `Long`         |        No |
| `category`  | `Category`     |        No |
| `name`      | `String`       |        Sí |
| `photoUrls` | `List<String>` |        Sí |
| `tags`      | `List<Tag>`    |        No |
| `status`    | `String`       |        No |

## Category

Representa la categoria externa de Swagger Petstore.

| Campo  | Tipo Java | Requerido |
| ------ | --------- | --------: |
| `id`   | `Long`    |        No |
| `name` | `String`  |        No |

## Tag

Representa una etiqueta externa de Swagger Petstore.

| Campo  | Tipo Java | Requerido |
| ------ | --------- | --------: |
| `id`   | `Long`    |        No |
| `name` | `String`  |        No |

Nota: La API local sigue exponiendo un contrato publico reducido. Los campos externos adicionales se conservan en `PetstorePetDto`, pero no se exponen en `PetResponseDto` mientras el contrato publico local siga siendo minimo.

---

# 4. Internal Model

## PetModel

Paquete sugerido:

```text
com.marcosmachorro.techtest.petsapi.data.model
```

Clase:

```text
PetModel
```

Representa una mascota dentro del flujo interno de la aplicación.

No es una entidad JPA.
No representa una tabla.
No debe anotarse con `@Entity`.

Campos esperados:

| Campo    | Tipo Java | Requerido |
| -------- | --------- | --------: |
| `id`     | `Long`    |        Sí |
| `name`   | `String`  |        Sí |
| `status` | `String`  |        Sí |

Uso esperado:

* transportar datos entre `integration`, `business` y `mapper`
* evitar exponer directamente DTOs externos al resto del sistema
* representar información en memoria conforme al requerimiento de “almacenamiento de datos en objetos”

---

# 5. Mapper esperado

## PetMapper

Paquete sugerido:

```text
com.marcosmachorro.techtest.petsapi.data.mapper
```

Clase:

```text
PetMapper
```

Responsabilidad:

Transformar objetos entre contratos internos, externos y modelos.

Métodos sugeridos:

```java
PetstorePetDto toPetstorePetDto(PetRequestDto request);

PetModel toPetModel(PetstorePetDto externalPet);

PetResponseDto toPetResponseDto(PetModel petModel);

PetCreatedResponseDto toPetCreatedResponseDto(
    String transactionId,
    OffsetDateTime dateCreated,
    Boolean status,
    String name
);
```

---

# 6. Reglas del Mapper

El mapper solo debe transformar objetos.

Permitido:

* convertir request interno a DTO externo
* convertir DTO externo a modelo interno
* convertir modelo interno a response DTO
* construir response DTO con valores ya generados por el service

No permitido:

* generar UUID
* obtener fecha/hora actual
* llamar APIs externas
* decidir si una operación fue exitosa
* manejar excepciones de negocio
* hacer logging de negocio

---

# 7. Responsabilidad del Service

La clase `PetServiceImpl` debe encargarse de:

* llamar a `PetstoreClient`
* coordinar el mapper
* generar `transactionId`
* generar `dateCreated`
* definir `status = true` cuando la operación externa sea exitosa
* registrar logs del flujo de negocio

La generación de metadatos transaccionales no debe vivir en el mapper.

---

# 8. Flujo esperado GET

```text
PetController
    -> PetService
        -> PetstoreClient
            -> Swagger Petstore API
        -> PetMapper
    -> PetResponseDto
```

---

# 9. Flujo esperado POST

```text
PetController
    -> PetService
        -> PetMapper: PetRequestDto -> PetstorePetDto
        -> PetstoreClient: create pet in Swagger Petstore
        -> PetService: generate transactionId and dateCreated
        -> PetMapper: build PetCreatedResponseDto
    -> PetCreatedResponseDto
```
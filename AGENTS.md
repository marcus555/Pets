# Codex Implementation Guidelines

Lee primero el `README.md` del proyecto y respeta todas las decisiones arquitectónicas documentadas ahí.

El proyecto ya tiene:

* estructura de paquetes definida
* clases creadas
* arquitectura establecida
* convenciones de organización acordadas

No rediseñes la arquitectura ni reestructures paquetes.

La implementación se realizará por iteraciones pequeñas. En esta iteración debes modificar únicamente las clases relacionadas con el alcance solicitado.

---

# Lineamientos generales

Mantén:

* código limpio y legible
* separación clara de responsabilidades
* bajo acoplamiento
* cohesión alta
* consistencia de naming
* simplicidad razonable

Aplica buenas prácticas en la medida adecuada para el tamaño del proyecto:

* SOLID cuando aplique naturalmente
* separación de responsabilidades
* métodos pequeños y claros
* nombres semánticos
* evitar lógica duplicada
* evitar complejidad innecesaria

No introduzcas patrones o capas adicionales que no existan actualmente en el proyecto.

---

# Convenciones importantes

## Arquitectura

La arquitectura definida es:

```text
presentation
business
data
integration
common
```

### Responsabilidades

* `presentation`: exposición REST
* `business`: lógica y orquestación
* `integration`: comunicación con APIs externas
* `data`: DTOs, modelos y mappers
* `common`: configuración y componentes transversales

Respeta estrictamente esas responsabilidades.

---

# Restricciones arquitectónicas

## Controllers

Los controllers:

* no deben contener lógica de negocio
* no deben consumir APIs externas
* no deben construir respuestas complejas manualmente

Solo:

* reciben requests
* delegan al service
* retornan responses

---

## Services

Los services:

* orquestan el flujo
* coordinan integración
* generan metadata transaccional
* aplican lógica del caso de uso

Aquí sí puede existir:

* generación de UUID
* generación de fechas
* decisiones de éxito/error
* logging de negocio

---

## Integration

La capa `integration` encapsula totalmente la comunicación con Swagger Petstore.

No exponer detalles HTTP fuera de esta capa.

Usar `RestClient`.

---

## Mappers

Los mappers:

* únicamente transforman objetos
* deben ser puros
* no deben contener lógica de negocio

No generar dentro de mappers:

* UUID
* fechas
* status
* llamadas externas
* decisiones de negocio

---

# Naming conventions

Usa naming consistente y semántico.

## Clases

```text
PetController
PetService
PetServiceImpl
PetstoreClient
PetMapper
PetRequestDto
PetResponseDto
```

## Métodos

Usar verbos claros:

```text
getPetById
createPet
toPetResponseDto
toPetstorePetDto
```

Evitar:

* nombres ambiguos
* abreviaturas innecesarias
* sufijos genéricos como `processData`

---

## Variables

Usar nombres explícitos:

```text
petResponse
externalPet
createdPetResponse
transactionId
```

Evitar:

```text
obj
data
response1
tmp
```

---

# Logging

Usar SLF4J/Lombok logging.

No usar `System.out.println`.

Los logs deben ser:

* útiles
* simples
* sin ruido excesivo

---

# Manejo de errores

Usar:

* excepciones específicas
* GlobalExceptionHandler
* respuestas HTTP coherentes

Evitar:

* catch genéricos innecesarios
* silenciamiento de errores
* retornar null

---

# Tests

Los tests deben:

* validar comportamiento
* no depender de internet
* usar mocks
* mantener claridad

Priorizar:

* legibilidad
* intención
* comportamiento esperado

No generar tests excesivamente complejos.

---

# Objetivo general

La intención del proyecto no es únicamente resolver endpoints REST, sino implementar una solución pequeña pero bien estructurada, mantenible y coherente arquitectónicamente.

Prioriza:

* claridad
* mantenibilidad
* separación de responsabilidades
* consistencia
* simplicidad profesional

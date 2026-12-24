# Convenciones de código

> Código analizado: `94967903de859d312fff8e9f77cea76c373c083b` · Skill: `0205208ddd355a41ddf4936838748f74047f08fa`
>
> Rutas de código relativas a `src/main/java/com/example/bank/account/` salvo indicación.

## 1) Reglas de nombrado

| Elemento | Regla observada | Ejemplo | Evidencia |
|----------|-----------------|---------|-----------|
| Ficheros | Un tipo público por fichero, con el nombre del tipo | `service/AccountService.java` | Todos los `.java` rastreados |
| Métodos | camelCase con verbos de dominio | `open`, `get`, `movements`, `book` | `service/AccountService.java:23,29,34,40` |
| Tipos | PascalCase. Sufijo por rol en capas técnicas | `AccountController`, `AccountService`, `AccountRepository` | `api/AccountController.java:25`, `service/AccountService.java:15`, `repository/AccountRepository.java:11` |
| Entidades | Sin sufijo, nombre de dominio. Tabla en plural y snake_case | `Account` -> `bank_accounts`; `AccountMovement` -> `account_movements` | `domain/Account.java:14-15`, `domain/AccountMovement.java:13-14` |
| Enums | Valores en MAYÚSCULAS | `Status.OPEN`, `Direction.DEBIT` | `domain/Account.java:16`, `domain/AccountMovement.java:15` |
| Constantes y variables de entorno | No hay constantes ni variables de entorno leídas en el código | — | Búsqueda sin resultados en `src/` |

## 2) Formato y lint

- Formateador: [TODO] no hay configuración (`.editorconfig`, Spotless, Checkstyle) en el repositorio.
- Linter: [TODO] no configurado.
- Reglas más relevantes observadas: DTO como `record` anidado (`api/AccountController.java:26-33`); uso de `final` en campos inyectados (`api/AccountController.java:34`, `service/AccountService.java:16-17`).
- Comandos de ejecución: [TODO] no hay script de lint.

## 3) Importaciones y módulos

- Orden: un único bloque ordenado alfabéticamente, sin comodines (`api/AccountController.java:3-21`, `service/AccountService.java:3-12`). En los tests, las importaciones estáticas van primero (`AccountServiceTest.java:3-4`).
- Alias o relativas: no aplica; Java no usa alias.
- Exportaciones públicas: no hay ficheros barrel. Los tipos son públicos solo cuando se usan fuera del paquete (`domain/Account.java:15`, `service/AccountService.java:15`).

## 4) Errores y logging

- Errores en servicio: `ResponseStatusException` con `HttpStatus` (`service/AccountService.java:24,30,43,49,54`).
- Errores de dominio: `IllegalStateException` en `domain/Account.java:32,34`, traducida a `409 CONFLICT` en `service/AccountService.java:56-60`.
- Validación de entrada: anotaciones Jakarta en los DTO (`api/AccountController.java:26-33`). No hay `@ControllerAdvice`. Respuesta de error de validación: [TODO] no verificada en ejecución.
- Logging: no hay logger ni `System.out` en `src/` (búsqueda sin resultados). [TODO] definir formato y campos de contexto.
- Datos sensibles: no se registra nada en logs. Las respuestas incluyen `customerId` (`domain/AccountMovement.java:18`).

## 5) Convenciones de test

- Nombre y ubicación: clase con sufijo `Test` en el mismo paquete que el código (`src/test/java/com/example/bank/account/AccountServiceTest.java:1`).
- Mocks: no se usan. El test arranca el contexto de Spring con H2 en memoria (`AccountServiceTest.java:14`).
- Cobertura: [TODO] no hay herramienta de cobertura configurada.

## 6) Evidencia

- `pom.xml` (dependencias y build)
- `src/main/java/com/example/bank/account/api/AccountController.java`
- `src/main/java/com/example/bank/account/service/AccountService.java`
- `src/main/java/com/example/bank/account/domain/Account.java`
- `src/main/java/com/example/bank/account/domain/AccountMovement.java`
- `src/test/java/com/example/bank/account/AccountServiceTest.java`
- Scan: sección `LINTING AND FORMATTING CONFIG` (sin resultados)

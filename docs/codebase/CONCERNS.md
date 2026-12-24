# Preocupaciones del código

> Código analizado: `0e9f2b6f5850386135f0bd510af4873a43a06905` · Skill: `0205208ddd355a41ddf4936838748f74047f08fa`
>
> Limitaciones de esta revisión: el clon es superficial (`git rev-parse --is-shallow-repository` = `true`; `git log` muestra un único commit), así que no hay historial para medir churn. Maven no se ejecutó en esta sesión (no está entre los comandos permitidos del workflow); los tests no se han corrido.

## 1) Principales riesgos (priorizados)

| Severidad | Preocupación | Evidencia | Impacto | Acción sugerida |
|-----------|--------------|-----------|---------|-----------------|
| Alta | Sin autenticación ni autorización | `pom.xml:6-12` (sin dependencia de seguridad); `api/AccountController.java:37-49` | Cualquiera con acceso de red puede consultar y operar cuentas | Definir mecanismo de acceso. [ASK USER] 2 |
| Alta | Lectura de saldo y movimientos sin comprobar titular | `api/AccountController.java:42-45`; `service/AccountService.java:28-37` | Exposición de datos de cuenta por identificador | Exigir titular en lectura. [ASK USER] 1 |
| Media | Identificador de titular enviado por el cliente como única comprobación de propiedad | `api/AccountController.java:26-27,30-31`; `service/AccountService.java:53-55` | Quien conozca cuenta y `customerId` puede debitar | Vincular la operación a identidad autenticada |
| Media | Movimientos sin paginación ni límite | `service/AccountService.java:36`; `api/AccountController.java:45` | Respuestas grandes a medida que crece el historial | Paginación. [ASK USER] 7 |
| Media | Entidad JPA devuelta directamente por la API | `api/AccountController.java:40,43`; `domain/Account.java:38-44` | El contrato incluye `version` y `status`; cambios en la entidad rompen la API | DTO de respuesta. [ASK USER] 6 |
| Media | Apertura no atómica: comprobación `existsById` seguida de `save` | `service/AccountService.java:24-25` | Dos aperturas concurrentes con el mismo `id` pueden producir un error no controlado | Restricción única con manejo de conflicto |
| Media | Esquema gestionado con `ddl-auto=update` sobre H2 en fichero | `application.properties:3-4` | Cambios de esquema implícitos y datos en ruta relativa | Migraciones explícitas. [ASK USER] 8 |
| Baja | Estados `BLOCKED` y `CLOSED` sin uso | `domain/Account.java:16`; `domain/Account.java:28` asigna solo `OPEN` | Código muerto o funcionalidad pendiente | Confirmar intención. [ASK USER] 3 |
| Baja | Sin logs de aplicación ni métricas | Búsqueda de `Logger` sin resultados; `pom.xml:6-12` sin actuator | Diagnóstico difícil en producción | Definir logging y métricas. [ASK USER] 10 |

## 2) Deuda técnica

| Elemento | Motivo probable | Dónde | Riesgo si se ignora | Corrección sugerida |
|----------|-----------------|-------|---------------------|---------------------|
| Servicio con tipos HTTP | Conveniencia para lanzar estados | `service/AccountService.java:9,12,24,30,43,49,54,59` | Acoplamiento de la lógica a la capa web | Excepciones de dominio y mapeo con `@ControllerAdvice` |
| Entidades como contrato de API | Respuesta directa sin DTO | `api/AccountController.java:40-48` | Cambios de modelo rompen clientes | DTO de respuesta |
| Doble control de concurrencia | Bloqueo pesimista (`repository/AccountRepository.java:12`) y `@Version` (`domain/Account.java:23`) | `repository/AccountRepository.java`, `domain/Account.java` | Confusión sobre qué protege cada uno | Documentar o retirar uno de los dos |
| Movimiento sin clave foránea | `accountId` como texto | `domain/AccountMovement.java:17` | Integridad delegada en la aplicación | Relación JPA o restricción de clave foránea |
| Moneda sin uso en operaciones | `currency` se valida y guarda pero no interviene en saldos ni movimientos | `api/AccountController.java:28`; `domain/Account.java:19`; `domain/AccountMovement.java` (sin moneda) | Cuentas en distintas monedas se tratan igual | Definir regla de moneda. [ASK USER] 4 |
| Límite de crédito ausente | `apply` solo impide saldo negativo | `domain/Account.java:33-34` | Crédito sin tope | Definir máximo. [ASK USER] 5 |

## 3) Riesgos de seguridad

| Riesgo | Categoría OWASP | Evidencia | Mitigación actual | Brecha |
|--------|-----------------|-----------|-------------------|--------|
| Control de acceso ausente en lectura y escritura | A01 Broken Access Control | `api/AccountController.java:42-49` | Ninguna en el código | Autenticación y titularidad en todas las rutas |
| Identidad del titular proporcionada por el cliente | A07 Identification and Authentication Failures | `api/AccountController.java:26-27,30-31`; `service/AccountService.java:53` | Comparación con el `customerId` almacenado | No hay prueba de identidad |
| Mensaje de error derivado de excepción | A05 Security Misconfiguration (bajo) | `service/AccountService.java:59` (`ex.getMessage()`) | Los mensajes de dominio son constantes (`domain/Account.java:32,34`) | Sin mapeo explícito de errores |
| Sin configuración de TLS ni cabeceras de seguridad | N/A (no verificado) | `application.properties` (sin propiedades de servidor seguro) | Ninguna | [TODO] confirmar la exposición en despliegue |

Mitigaciones existentes: validación de formatos con expresiones regulares en los DTO (`api/AccountController.java:26-33`) y bloqueo pesimista en movimientos (`repository/AccountRepository.java:12-14`).

## 4) Rendimiento y escalado

| Preocupación | Evidencia | Síntoma actual | Riesgo de escalado | Mejora sugerida |
|--------------|-----------|----------------|--------------------|-----------------|
| Historial sin paginación | `service/AccountService.java:36` | Lista completa por cuenta | Latencia y memoria crecen con el historial | Paginación. [ASK USER] 7 |
| Bloqueo pesimista por cuenta | `repository/AccountRepository.java:12-14` | Operaciones sobre la misma cuenta se serializan | Contención en cuentas muy activas | [TODO] medir antes de cambiar |
| H2 en fichero local | `application.properties:3` | Una sola instancia accede al fichero | No escala horizontalmente | Base de datos compartida. [ASK USER] 8 |

## 5) Zonas frágiles y de alto churn

- Historial: [TODO] no medible en el clon superficial actual (un solo commit).
- Zonas frágiles por complejidad:
  - `service/AccountService.java:39-62` concentra idempotencia, bloqueo, comprobación de titular y aplicación de saldo.
  - `domain/Account.java:31-36` contiene la regla de saldo.
- Estrategia de cambio segura: modificar `book` solo con tests que cubran replay, titular distinto y saldo insuficiente (ver TESTING.md, casos sin cubrir).
- TODO/FIXME/HACK: ninguno en código de producción de `src/main/` (scan: las coincidencias están solo en `.github/skills/`).

## 6) `[ASK USER]` preguntas pendientes

1. [ASK USER] ¿Los endpoints de lectura (`GET /api/v1/accounts/{id}` y `/movements`) deben restringirse al titular de la cuenta? (`api/AccountController.java:42-45`)
2. [ASK USER] ¿Qué mecanismo de autenticación y autorización debe tener el servicio? No hay dependencia de seguridad en `pom.xml`.
3. [ASK USER] ¿Qué transiciones deben existir para `BLOCKED` y `CLOSED`? Están definidos (`domain/Account.java:16`) pero nada los asigna ni hay endpoint.
4. [ASK USER] ¿Qué papel tiene `currency`? Se valida (`api/AccountController.java:28`) y se guarda (`domain/Account.java:19`), pero no interviene en los movimientos.
5. [ASK USER] ¿Hay un importe máximo para créditos o para el saldo? `Account.apply` solo impide saldo negativo (`domain/Account.java:33-34`).
6. [ASK USER] ¿La API debe devolver la entidad `Account` (con `version` y `status`) o un DTO de respuesta? (`api/AccountController.java:37-43`)
7. [ASK USER] ¿Los movimientos deben paginarse o tener un límite de consulta? (`service/AccountService.java:36`)
8. [ASK USER] ¿Está previsto usar H2 en fichero con `ddl-auto=update` fuera de desarrollo? (`application.properties:3-4`)
9. [ASK USER] ¿Cuánto debe durar un `operationId` para la idempotencia? Hoy no caduca ni se borra (`domain/AccountMovement.java:16`).
10. [ASK USER] ¿Qué versión de Java se usa al desplegar y cuáles son los comandos oficiales de build, test y logging? (`pom.xml:5`; no verificado)

## 7) Divergencias entre intención y código

- No hay documentos de intención en el repositorio, así que no hay contraste formal. Las divergencias observadas son:
  - Estados `BLOCKED` y `CLOSED` definidos pero sin uso (`domain/Account.java:16`).
  - `currency` aceptada pero sin efecto en operaciones (`api/AccountController.java:28`).

## 8) Evidencia

- `src/main/java/com/example/bank/account/api/AccountController.java`
- `src/main/java/com/example/bank/account/service/AccountService.java`
- `src/main/java/com/example/bank/account/domain/Account.java`
- `src/main/java/com/example/bank/account/domain/AccountMovement.java`
- `src/main/java/com/example/bank/account/repository/AccountRepository.java`
- `src/main/resources/application.properties`
- `pom.xml`
- `src/test/java/com/example/bank/account/AccountServiceTest.java`
- Scan: secciones `TODO / FIXME / HACK`, `HIGH-CHURN FILES`, `SECURITY & COMPLIANCE` y `CODE METRICS`

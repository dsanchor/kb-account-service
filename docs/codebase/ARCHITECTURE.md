# Arquitectura

> Código analizado: `0e9f2b6f5850386135f0bd510af4873a43a06905` · Skill: `0205208ddd355a41ddf4936838748f74047f08fa`
>
> Rutas de código relativas a `src/main/java/com/example/bank/account/` salvo indicación.

## 0) Intención declarada

- Documentos de intención (README, PRD, TRD, SPEC, ROADMAP, DESIGN): ninguno en los ficheros rastreados. [ASK USER] confirmar si existe documentación fuera del repositorio.
- Únicas descripciones textuales: el artefacto `account-service` (`pom.xml:4`) y `spring.application.name=account-service` (`application.properties:1`).
- Lo que el código implementa: apertura de cuentas con saldo inicial, consulta de cuenta y de movimientos, y movimientos de débito y crédito idempotentes por `operationId`.

## 1) Estilo arquitectónico

- Estilo principal: en capas (controlador, servicio, repositorio, entidad), organizado por paquete técnico.
- Justificación: `api/` solo depende de `AccountService` (`api/AccountController.java:35,39,43,45,48`); `service/` depende de repositorios (`service/AccountService.java:16-19`); `repository/` extiende `JpaRepository` (`repository/AccountRepository.java:11`, `repository/MovementRepository.java:7`).
- Restricciones principales:
  1. Las transacciones las gestiona Spring en la capa de servicio (`service/AccountService.java:22,28,33,39`).
  2. Concurrencia por bloqueo pesimista en la consulta de cuenta para movimientos (`repository/AccountRepository.java:12-14`).
  3. Sin relaciones JPA entre entidades: no hay `@OneToMany`, `@ManyToOne` ni equivalentes en `domain/`; `AccountMovement` guarda `accountId` como texto (`domain/AccountMovement.java:17`). `spring.jpa.open-in-view=false` está definido en `application.properties:5`.

## 2) Flujo del sistema

Movimiento de cuenta:

```text
POST /api/v1/accounts/{id}/movements        (api/AccountController.java:46-48)
  -> validación @Valid de BookMovement      (api/AccountController.java:30-33, 47)
  -> AccountService.book, @Transactional    (service/AccountService.java:39-40)
  -> findForUpdate, bloqueo PESSIMISTIC_WRITE (repository/AccountRepository.java:12-14)
  -> idempotencia: movements.findById(operationId) (service/AccountService.java:44-52)
  -> Account.apply: estado y saldo no negativo (domain/Account.java:31-36)
  -> movements.saveAndFlush                 (service/AccountService.java:61)
  -> respuesta JSON con AccountMovement
```

Apertura de cuenta: `POST /api/v1/accounts` (`api/AccountController.java:37-41`) -> `AccountService.open` comprueba `existsById` y guarda (`service/AccountService.java:22-26`) -> respuesta 201 con cabecera `Location`.

## 3) Responsabilidades por capa

| Capa | Posee | Observación | Evidencia |
|------|-------|-------------|-----------|
| `api` | Rutas, DTO de petición, código 201 en apertura | No contiene reglas de saldo | `api/AccountController.java:23-49` |
| `service` | Transacciones, existencia de cuenta, idempotencia, comprobación de titular, traducción de errores a HTTP | Importa tipos HTTP (`HttpStatus`, `ResponseStatusException`) | `service/AccountService.java:9,12,24-59` |
| `domain` | Estado (`Status`), saldo, regla de saldo no negativo, creación de movimiento | Sin dependencias de Spring; usa anotaciones `jakarta.persistence` | `domain/Account.java:31-36`, `domain/AccountMovement.java:25-28` |
| `repository` | Consultas Spring Data y bloqueo pesimista | Sin lógica de negocio | `repository/AccountRepository.java:11-14`, `repository/MovementRepository.java:7-8` |

## 4) Patrones reutilizados

| Patrón | Dónde | Motivo observable |
|--------|-------|-------------------|
| Repositorio (Spring Data JPA) | `repository/AccountRepository.java:11`, `repository/MovementRepository.java:7` | Acceso a datos sin implementación manual |
| Servicio transaccional | `service/AccountService.java:15,22,28,33,39` | Movimiento y actualización de saldo en una misma transacción |
| DTO como `record` anidado | `api/AccountController.java:26-33` | Validación declarativa de la entrada |
| Regla de dominio en la entidad | `domain/Account.java:31-36` | Regla de saldo junto al dato |
| Idempotencia por clave natural | `domain/AccountMovement.java:16`, `service/AccountService.java:44-52` | Repetir un `operationId` devuelve el movimiento existente |
| Bloqueo pesimista y versión | `repository/AccountRepository.java:12`, `domain/Account.java:23` | Coexisten ambos mecanismos (ver CONCERNS) |

## 5) Riesgos arquitectónicos

- Modelo expuesto como contrato: el controlador devuelve `Account` y `AccountMovement` directamente (`api/AccountController.java:40,43,45,48`). Impacto: cambios en las entidades alteran la API.
- Servicio acoplado a HTTP (`service/AccountService.java:9,12`). Impacto: reutilizar el servicio fuera de la capa web requiere cambios.
- Sin control de acceso en la arquitectura: no hay dependencia de seguridad en `pom.xml:6-12`. Impacto: ver CONCERNS.
- Integridad sin clave foránea: `AccountMovement.accountId` es texto (`domain/AccountMovement.java:17`). Impacto: la consistencia depende del servicio.
- Esquema gestionado por `ddl-auto=update` (`application.properties:4`). Impacto: cambios de esquema implícitos al arrancar.

## 6) Evidencia

- `src/main/java/com/example/bank/account/AccountApplication.java`
- `src/main/java/com/example/bank/account/api/AccountController.java`
- `src/main/java/com/example/bank/account/service/AccountService.java`
- `src/main/java/com/example/bank/account/domain/Account.java`
- `src/main/java/com/example/bank/account/domain/AccountMovement.java`
- `src/main/java/com/example/bank/account/repository/AccountRepository.java`
- `src/main/java/com/example/bank/account/repository/MovementRepository.java`
- `src/main/resources/application.properties`
- `pom.xml`

# Relaciones del repositorio (entidades y relaciones)

> Estado: **pendiente de revisión humana**. Documento propuesto por el workflow; no aprobado.
> Contrato: `map-repository-relationships` versión `1.0` · Skill SHA: `006318fa22ded6e9c3336798c18ad1399cc4c3f7`

## 1) Identidad y procedencia

| Campo | Valor | Evidencia |
|-------|-------|-----------|
| ID de documento | `github:dsanchor/kb-account-service:RELATIONSHIPS` | Identificador provisional; sin identificador canónico en el repositorio |
| Versión de contrato | `1.0` | Skill `map-repository-relationships` |
| Tipo de fuente | `github` | Workflow `generate-codebase-knowledge.md` |
| Propietario/repositorio | `dsanchor/kb-account-service` | Contexto del workflow (`repository`) |
| URL | `https://github.com/dsanchor/kb-account-service` | Contexto del workflow |
| Ruta del documento fuente | `docs/graph/RELATIONSHIPS.md` | Este documento |
| Commit analizado (código) | `0e9f2b6f5850386135f0bd510af4873a43a06905` | `git rev-parse HEAD` |
| Rama de publicación | [TODO] pendiente: rama local de la ejecución; se fijará al crear la PR | — |
| Commit de documentación | [TODO] pendiente de creación | — |
| Fecha de extracción | 2026-12-24 | Fecha de la ejecución de análisis |
| Estado de revisión | Pendiente; no aprobado | — |

## 2) Entidades

| Tipo | Identificador | Nombre | Alias / tipo técnico | Evidencia |
|------|---------------|--------|----------------------|-----------|
| `Sistema` | `sistema:account-service` [provisional] | Account service | Artefacto Maven `com.example.bank:account-service` | `pom.xml:4`; `src/main/resources/application.properties:1` |
| `Componente` | `componente:account-service-app` [provisional] | Aplicación Spring Boot del servicio de cuentas | `@SpringBootApplication`, `main` | `src/main/java/com/example/bank/account/AccountApplication.java:6-8` |
| `Componente` | `componente:account-api` [provisional] | Controlador REST | `@RestController`, `/api/v1/accounts` | `src/main/java/com/example/bank/account/api/AccountController.java:23-24` |
| `Componente` | `componente:account-service-layer` [provisional] | Servicio de cuentas | `@Service`, `@Transactional` | `src/main/java/com/example/bank/account/service/AccountService.java:14-15` |
| `Componente` | `componente:account-entities` [provisional] | Entidades de dominio `Account` y `AccountMovement` | `@Entity` | `src/main/java/com/example/bank/account/domain/Account.java:13-15`; `domain/AccountMovement.java:12-14` |
| `Componente` | `componente:account-repositories` [provisional] | Repositorios Spring Data | `JpaRepository` | `src/main/java/com/example/bank/account/repository/AccountRepository.java:11`; `repository/MovementRepository.java:7` |
| `Componente` | `componente:account-service-tests` [provisional] | Test de integración del servicio | `@SpringBootTest` | `src/test/java/com/example/bank/account/AccountServiceTest.java:14-15` |
| `Componente` | `componente:publish-codebase-docs` [provisional] | Workflow de publicación de documentación (tooling, no del servicio) | GitHub Actions | `.github/workflows/publish-codebase-docs.yml:1` |
| `Interfaz` | `interfaz:accounts-rest-v1` [provisional] | API REST de cuentas bajo `/api/v1/accounts` | HTTP/JSON | `api/AccountController.java:23-49` |
| `AlmacenDatos` | `almacen:h2-account-service-file` [provisional] | Base de datos H2 en fichero `./data/account-service` | JDBC, H2 | `src/main/resources/application.properties:3` |
| `AlmacenDatos` | `almacen:bank-accounts` [provisional] | Tabla `bank_accounts` (entidad `Account`) | Tabla JPA | `domain/Account.java:14` |
| `AlmacenDatos` | `almacen:account-movements` [provisional] | Tabla `account_movements` (entidad `AccountMovement`) | Tabla JPA | `domain/AccountMovement.java:13` |
| `Interfaz` | `interfaz:azure-blob-publish` [provisional] | Destino de publicación en Azure Blob Storage (solo CI) | Azure Blob, OIDC | `.github/workflows/publish-codebase-docs.yml:44-48,81-89,132-134` |

Notas: los identificadores son provisionales porque el repositorio no define identificadores canónicos. No se asume identidad global con entidades de otras fuentes.

## 3) Relaciones respaldadas por evidencia

Cada relación indica origen, destino, predicado y evidencia. Commit analizado: `0e9f2b6f5850386135f0bd510af4873a43a06905`.

| # | Origen (tipo, id) | Predicado | Destino (tipo, id) | Evidencia | Estado (commit `0e9f2b6`) |
|---|-------------------|-----------|--------------------|-----------|--------|
| R1 | Componente `componente:account-api` | `perteneceA` | Sistema `sistema:account-service` | Mismo paquete raíz `com.example.bank.account` y artefacto `pom.xml:4`; `api/AccountController.java:3-5` | Respaldada · `0e9f2b6` |
| R2 | Componente `componente:account-service-layer` | `perteneceA` | Sistema `sistema:account-service` | `service/AccountService.java:3-6`; `pom.xml:4` | Respaldada · `0e9f2b6` |
| R3 | Componente `componente:account-repositories` | `perteneceA` | Sistema `sistema:account-service` | `repository/AccountRepository.java:3`; `pom.xml:4` | Respaldada · `0e9f2b6` |
| R4 | Componente `componente:account-entities` | `perteneceA` | Sistema `sistema:account-service` | `domain/Account.java:1`; `pom.xml:4` | Respaldada · `0e9f2b6` |
| R5 | Componente `componente:account-service-app` | `perteneceA` | Sistema `sistema:account-service` | `AccountApplication.java:1,6-8`; `pom.xml:4` | Respaldada · `0e9f2b6` |
| R6 | Componente `componente:account-api` | `llamaA` | Componente `componente:account-service-layer` | Llamadas a `service.open`, `service.get`, `service.movements`, `service.book` en `api/AccountController.java:39,43,45,48`; destino identificado por el campo `private final AccountService service` en `api/AccountController.java:34` | Respaldada · `0e9f2b6` |
| R7 | Componente `componente:account-service-layer` | `llamaA` | Componente `componente:account-repositories` | Campos `AccountRepository accounts` y `MovementRepository movements` en `service/AccountService.java:16-19`; llamadas en `service/AccountService.java:24-25,30,36,42,44,61` | Respaldada · `0e9f2b6` |
| R8 | Componente `componente:account-service-layer` | `llamaA` | Componente `componente:account-entities` | Crea `new Account(...)` y `new AccountMovement(...)`, y llama a `account.apply` en `service/AccountService.java:25,57,61` | Respaldada · `0e9f2b6` |
| R9 | Componente `componente:account-api` | `expone` | Interfaz `interfaz:accounts-rest-v1` | `@RequestMapping("/api/v1/accounts")` y métodos `@PostMapping`, `@GetMapping`, `@PostMapping` en `api/AccountController.java:24,37,42,44,46` | Respaldada · `0e9f2b6` |
| R10 | Componente `componente:account-entities` | `usaAlmacen` | Almacén `almacen:bank-accounts` | `@Entity @Table(name = "bank_accounts")` en `domain/Account.java:13-14` | Respaldada · `0e9f2b6` |
| R11 | Componente `componente:account-entities` | `usaAlmacen` | Almacén `almacen:account-movements` | `@Entity @Table(name = "account_movements")` en `domain/AccountMovement.java:12-13` | Respaldada · `0e9f2b6` |
| R12 | Componente `componente:account-repositories` | `usaAlmacen` | Almacén `almacen:bank-accounts` | Repositorio `AccountRepository` sobre `Account` en `repository/AccountRepository.java:11`, con bloqueo `PESSIMISTIC_WRITE` en `:12-14` | Respaldada · `0e9f2b6` |
| R13 | Componente `componente:account-repositories` | `usaAlmacen` | Almacén `almacen:account-movements` | Repositorio `MovementRepository` sobre `AccountMovement` en `repository/MovementRepository.java:7-8` | Respaldada · `0e9f2b6` |
| R14 | Componente `componente:publish-codebase-docs` | `invoca` | Interfaz `interfaz:azure-blob-publish` | `azure/login@v2` en `.github/workflows/publish-codebase-docs.yml:44`; `az storage blob upload` en `:81-89` y `:132-134` | Respaldada · `0e9f2b6` |

Relaciones con dirección de lectura/escritura según evidencia: R12 y R13 son de acceso a través de repositorios; no se asigna dirección de lectura o escritura concreta, salvo que `AccountService.book` persiste con `saveAndFlush` (`service/AccountService.java:61`) y `Account` cambia por `apply` (`domain/Account.java:31-36`). Los métodos de consulta solo leen (`service/AccountService.java:29-30,34-36`).

### 3.1) Relaciones pendientes de revisión

| # | Relación propuesta | Motivo de no asertarla | Evidencia parcial |
|---|--------------------|------------------------|-------------------|
| P1 | `componente:account-service-app` `usaAlmacen` `almacen:h2-account-service-file` | La URL está en `application.properties`; el enlace de la aplicación con esa base de datos depende de la autoconfiguración de Spring Boot y no se verifica con ejecución (ver 4.1, pregunta 6) | `application.properties:3`, `AccountApplication.java:6-8` |
| P2 | Relación de consistencia entre `AccountMovement.accountId` y `Account.id` | No hay clave foránea ni relación JPA; solo un campo de texto | `domain/AccountMovement.java:17`; `domain/Account.java:17` |

No se asserta `componente:account-service-layer` `usaAlmacen` almacenes: el acceso a datos ocurre a través de `componente:account-repositories` (R12, R13); el servicio solo llama a esos repositorios (R7).

## 4) Preguntas abiertas y limitaciones

### 4.1) Preguntas [ASK USER]

1. [ASK USER] ¿Existe un cliente o consumidor de la API `interfaz:accounts-rest-v1` dentro de este repositorio o fuera de él? No hay cliente en `src/` (sin `RestTemplate`, `WebClient`, `HttpClient` ni `Feign`); no se puede asignar una relación `invoca` ni `llamaA` hacia este servicio.
2. [ASK USER] ¿El servicio llama a algún sistema externo en runtime? No se encontró código saliente en `src/`. Confirmar.
3. [ASK USER] ¿Hay proveedores de eventos, colas o mensajería? No se encontraron (`pom.xml:6-12`; sin `@Scheduled`, `@Async` ni clientes de mensajería). Confirmar.
4. [ASK USER] ¿Qué base de datos se usa en despliegue? `application.properties:3` apunta a H2 en fichero. Confirmar si existe otro datasource fuera del repositorio.
5. [ASK USER] ¿El destino de publicación `interfaz:azure-blob-publish` debe modelarse como `Componente` o como `Interfaz`, y con qué identidad? La identidad concreta de la cuenta de almacenamiento proviene de variables del repositorio (`publish-codebase-docs.yml:29-33`) y no está en el código. Además, el workflow de CI se ha modelado como `Componente` pese a ser tooling; confirmar si debe excluirse del grafo.
6. [ASK USER] ¿Qué proceso de runtime abre la conexión H2 configurada en `application.properties:3`? La apertura depende de la autoconfiguración de Spring Boot y no se verificó ejecutando la aplicación. Confirmar si el datasource lo define otro fichero o perfil no rastreado.

### 4.2) Limitaciones del análisis

- Sin ejecución: no se ejecutó Maven ni la aplicación; las relaciones de runtime (conexión a H2, mapeo de entidades) se basan en configuración y anotaciones.
- Sin historial: clon superficial de un solo commit; no se miden cambios entre commits.
- `Interfaz` de publicación: el destino de Azure Blob se identifica por el workflow; el nombre de cuenta de almacenamiento es una variable y no se resuelve.
- Identificadores provisionales: ninguno tiene identidad global; no se asume correspondencia con entidades de otras fuentes.
- Sin relaciones con otros repositorios: el análisis se limita a este repositorio.

## 5) Actualización y retirada

- Este documento es un candidato a reemplazar el documento estable `github:dsanchor/kb-account-service:RELATIONSHIPS` en la próxima versión aprobada.
- Retirar entidades o relaciones que dejen de estar en el código requiere un proceso de reconciliación externo. La eliminación en el grafo no ocurre automáticamente con este documento.
- La fecha de extracción se conservará mientras el commit analizado y los hallazgos no cambien.

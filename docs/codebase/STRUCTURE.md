# Estructura del código

> Código analizado: `94967903de859d312fff8e9f77cea76c373c083b` · Skill: `0205208ddd355a41ddf4936838748f74047f08fa`
>
> Rutas de código relativas a `src/main/java/com/example/bank/account/` salvo indicación.

## 1) Mapa de primer nivel

| Ruta | Propósito | Evidencia |
|------|-----------|-----------|
| `src/main/java/com/example/bank/account/` | Código de producción: 7 clases Java | `git ls-files` |
| `src/main/resources/` | Configuración (`application.properties`) | `git ls-files` |
| `src/test/java/com/example/bank/account/` | Un test de integración del servicio | `git ls-files` |
| `pom.xml` | Build Maven y dependencias | `pom.xml:1-14` |
| `.github/workflows/` | Workflow de generación de documentación. Es tooling, no parte del servicio | `generate-codebase-knowledge.md`, `generate-codebase-knowledge.lock.yml` |
| `.github/workflows/publish-codebase-docs.yml` | Publica en Azure Blob cinco documentos de `docs/codebase/` (ARCHITECTURE, CONVENTIONS, INTEGRATIONS, STACK, STRUCTURE) y `docs/graph/RELATIONSHIPS.md`. Se dispara con push a `main` que toque `docs/codebase/**` o `docs/graph/**`, o manualmente. No publica TESTING ni CONCERNS. Es tooling | `publish-codebase-docs.yml:3-9`, `publish-codebase-docs.yml:58-64` |
| `.github/aw/actions-lock.json` | Pines SHA de las acciones usadas por el workflow | `git ls-files` |
| `.github/skills/` | Skills `acquire-codebase-knowledge` y `map-repository-relationships` instalados para esta ejecución. Aparecen como no rastreados en `git status` | `git status --short` |
| `.gitattributes` | Marca `*.lock.yml` como `linguist-generated=true` | `.gitattributes` |
| `docs/codebase/` | Destino de los siete documentos de conocimiento | Pre-steps del workflow |
| No presentes | `README.md`, `.gitignore`, `mvnw`, `Dockerfile`, configuración de lint | `git ls-files` |

## 2) Puntos de entrada

- Entrada principal: `AccountApplication` con `@SpringBootApplication` y método `main` (`AccountApplication.java:6-8`).
- Entradas secundarias: ninguna. Es el único `main` entre los ficheros Java rastreados.
- Selección de entrada: no hay `mainClass` explícito en `pom.xml`. [TODO] confirmar la clase detectada al construir.

## 3) Límites entre paquetes

| Paquete | Contiene (observado) | Observación |
|---------|----------------------|-------------|
| `api/` | Endpoints REST y DTO de petición como `record` (`AccountController.java:26-33`) | Solo llama a `AccountService` |
| `service/` | Casos de uso, transacciones, idempotencia y comprobación de titular (`AccountService.java:22-62`) | Importa tipos HTTP (`AccountService.java:9,12`) |
| `domain/` | Entidades JPA `Account` y `AccountMovement`, regla de saldo (`Account.java:31-36`) | Sin relaciones JPA entre entidades |
| `repository/` | Interfaces Spring Data (`AccountRepository.java:11`, `MovementRepository.java:7`) | Incluye consulta con bloqueo (`AccountRepository.java:12-14`) |

## 4) Convenciones de nombres y organización

- Ficheros: un tipo público por fichero, con el nombre del tipo (`AccountService.java` contiene `AccountService`).
- Directorios: organizados por capa técnica (`api`, `service`, `domain`, `repository`), no por funcionalidad.
- Paquetes: minúsculas, raíz `com.example.bank.account`.
- Importaciones: sin alias de rutas ni ficheros barrel (no hay configuración de alias en el repositorio).

## 5) Evidencia

- `src/main/java/com/example/bank/account/AccountApplication.java`
- `src/main/java/com/example/bank/account/api/AccountController.java`
- `src/main/java/com/example/bank/account/service/AccountService.java`
- `src/main/java/com/example/bank/account/domain/Account.java`
- `src/main/java/com/example/bank/account/domain/AccountMovement.java`
- `src/main/java/com/example/bank/account/repository/AccountRepository.java`
- `src/main/java/com/example/bank/account/repository/MovementRepository.java`
- `src/main/resources/application.properties`
- `src/test/java/com/example/bank/account/AccountServiceTest.java`
- `.gitattributes`, salida de `git ls-files` y `git status --short`

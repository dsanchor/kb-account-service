# Relaciones técnicas de account-service

Contract: 3.0
Document ID: github:dsanchor/kb-account-service:RELATIONSHIPS
Source: github, dsanchor/kb-account-service
Repository: https://github.com/dsanchor/kb-account-service
Source document: docs/graph/RELATIONSHIPS.md
Analyzed commit: dc33a57f4d855ff7e4aa904d3355f32289aefae
Extraction date: 2026-12-24

## Sistema y componente de ejecución

El sistema `account-service` (`github:dsanchor/kb-account-service:system:account-service`) es el artefacto Maven declarado en `pom.xml`, línea 4. El componente de ejecución `account-application` (`github:dsanchor/kb-account-service:component:account-application`), que es la aplicación Spring Boot `AccountApplication`, pertenece a ese sistema. El artefacto se empaqueta con `spring-boot-maven-plugin` (`pom.xml`, línea 13), y la clase `AccountApplication` declara el método `main` que arranca la aplicación (`src/main/java/com/example/bank/account/AccountApplication.java`, líneas 6-8). La propiedad `spring.application.name` vale `account-service` (`src/main/resources/application.properties`, línea 1).

## Interfaz REST de cuentas

El componente `account-application` expone la interfaz REST `accounts-rest-v1` (`github:dsanchor/kb-account-service:interface:accounts-rest-v1`), con ruta base `/api/v1/accounts` (`src/main/java/com/example/bank/account/api/AccountController.java`, líneas 23-24). Las operaciones definidas en ese controlador son:

- `POST /api/v1/accounts` abre una cuenta con el cuerpo `OpenAccount`, validado con Bean Validation (`AccountController.java`, líneas 26-29 y 37-41).
- `GET /api/v1/accounts/{id}` devuelve una cuenta (`AccountController.java`, líneas 42-43).
- `GET /api/v1/accounts/{id}/movements` devuelve los movimientos de una cuenta (`AccountController.java`, líneas 44-45).
- `POST /api/v1/accounts/{id}/movements` registra un movimiento con el cuerpo `BookMovement`, validado con Bean Validation (`AccountController.java`, líneas 30-33 y 46-49). El tipo de movimiento es `DEBIT` o `CREDIT` (`src/main/java/com/example/bank/account/domain/AccountMovement.java`, línea 15).

## Almacén de datos H2

El componente `account-application` usa la base de datos H2 en fichero `h2-account-service` (`github:dsanchor/kb-account-service:datastore:h2-account-service`). La URL `jdbc:h2:file:./data/account-service` se define en `src/main/resources/application.properties`, línea 3, con `spring.jpa.hibernate.ddl-auto=update` en la línea 4. El componente incluye Spring Data JPA (`pom.xml`, línea 8) y el driver H2 de ámbito runtime (`pom.xml`, línea 10). Las entidades y los repositorios JPA del componente son las clases que leen y escriben las tablas de esa base de datos, descritas a continuación.

## Tablas usadas por el componente

- **`bank-accounts`** (`github:dsanchor/kb-account-service:datastore:bank-accounts`) es la tabla de la entidad `Account` (`src/main/java/com/example/bank/account/domain/Account.java`, líneas 13-14). El componente escribe en esta tabla al abrir una cuenta, con `accounts.save` (`src/main/java/com/example/bank/account/service/AccountService.java`, línea 25). Al registrar un movimiento, cambia el saldo de la cuenta cargada mediante `Account.apply` (`AccountService.java`, línea 57; `Account.java`, líneas 31-36) dentro del método transaccional `book` (`AccountService.java`, líneas 39-40). Lee esta tabla al consultar una cuenta (`AccountService.java`, líneas 29-30) y al bloquearla para escritura con `findForUpdate` (`src/main/java/com/example/bank/account/repository/AccountRepository.java`, líneas 12-14, bloqueo `PESSIMISTIC_WRITE`).
- **`account-movements`** (`github:dsanchor/kb-account-service:datastore:account-movements`) es la tabla de la entidad `AccountMovement` (`src/main/java/com/example/bank/account/domain/AccountMovement.java`, líneas 12-13). El componente escribe un movimiento nuevo con `movements.saveAndFlush` (`AccountService.java`, línea 61). Lee esta tabla para comprobar si un `operationId` ya existe, con `findById` (`AccountService.java`, línea 44; `src/main/java/com/example/bank/account/repository/MovementRepository.java`, línea 7), y para listar los movimientos de una cuenta del más reciente al más antiguo, con `findByAccountIdOrderByBookedAtDesc` (`AccountService.java`, línea 36; `MovementRepository.java`, línea 8).

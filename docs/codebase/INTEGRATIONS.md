# Integraciones externas

> Código analizado: `0e9f2b6f5850386135f0bd510af4873a43a06905` · Skill: `0205208ddd355a41ddf4936838748f74047f08fa`

## 1) Inventario de integraciones

| Sistema | Tipo | Propósito | Modelo de autenticación | Criticidad | Evidencia |
|---------|------|-----------|-------------------------|------------|-----------|
| Clientes HTTP del servicio | API REST de entrada | Apertura, consulta y movimientos de cuentas | Ninguno. No hay dependencia de seguridad | Alta (es la única interfaz) | `api/AccountController.java:23-49`, `pom.xml:6-12` |
| Base de datos H2 en fichero | Base de datos embebida | Persistencia de cuentas y movimientos | Usuario y contraseña no definidos en el fichero | Alta (única persistencia) | `src/main/resources/application.properties:3` |
| Azure Blob Storage (solo CI) | Almacenamiento de objetos, desde GitHub Actions, no desde el servicio | Publicar los documentos de `docs/codebase/` y `docs/graph/RELATIONSHIPS.md` | OIDC con `azure/login@v2`; nombres de cuenta en variables del repositorio | Baja para el servicio (fuera de runtime) | `.github/workflows/publish-codebase-docs.yml:14,29-33,44-48,58,121` |
| APIs HTTP salientes | No encontradas | — | — | — | Búsqueda de `RestTemplate`, `WebClient`, `HttpClient` y `Feign` en `src/`: sin resultados |
| Colas, mensajería, caché | No encontradas | — | — | — | `pom.xml:6-12`, búsqueda de `@Cacheable`, `@Async`, `@Scheduled` sin resultados |

## 2) Almacenes de datos

| Almacén | Rol | Capa de acceso | Riesgo clave | Evidencia |
|---------|-----|----------------|--------------|-----------|
| H2 en fichero `./data/account-service` | Cuentas (`bank_accounts`) y movimientos (`account_movements`) | `repository/AccountRepository.java`, `repository/MovementRepository.java` | Ruta relativa al directorio de trabajo; esquema con `ddl-auto=update`; sin copias de seguridad definidas [TODO] | `application.properties:3-4`, `domain/Account.java:14`, `domain/AccountMovement.java:13` |

## 3) Secretos y credenciales

- Fuentes de credenciales: ninguna definida para el servicio. `application.properties` no declara usuario ni contraseña del datasource (`application.properties:3`).
- Workflow de publicación: sin secretos. Usa OIDC (`id-token: write`, `publish-codebase-docs.yml:14`) y variables del repositorio (`publish-codebase-docs.yml:29-33`).
- Comprobación de credenciales codificadas: el único fichero de configuración tiene 5 líneas y ningún secreto (`application.properties:1-5`).
- Rotación y ciclo de vida: [TODO] no aplica en el código actual; confirmar si el datasource cambiará a un servidor externo. [ASK USER] 8 (ver `CONCERNS.md`).

## 4) Fiabilidad y comportamiento ante fallos

- Reintentos: ninguno implementado (no hay clientes salientes).
- Timeouts: ninguno configurado.
- Circuit breaker o fallback: ninguno.
- Control de concurrencia: bloqueo pesimista al movimiento (`repository/AccountRepository.java:12-14`) y `@Version` en `Account` (`domain/Account.java:23`).
- Conflictos de idempotencia: devuelven `409 CONFLICT` (`service/AccountService.java:47-50`).

## 5) Observabilidad

- Logs alrededor de llamadas externas: no aplica; no hay llamadas externas. Tampoco hay logs de aplicación (búsqueda de `Logger` sin resultados).
- Métricas y trazas: no hay `spring-boot-starter-actuator` en `pom.xml:6-12`.
- Huecos de visibilidad: sin logs de aplicación, sin métricas, sin endpoint de salud expuesto. [TODO] decidir si se requiere.

## 6) Evidencia

- `src/main/java/com/example/bank/account/api/AccountController.java`
- `src/main/java/com/example/bank/account/repository/AccountRepository.java`
- `src/main/java/com/example/bank/account/domain/Account.java`
- `src/main/java/com/example/bank/account/domain/AccountMovement.java`
- `src/main/java/com/example/bank/account/service/AccountService.java`
- `src/main/resources/application.properties`
- `pom.xml`

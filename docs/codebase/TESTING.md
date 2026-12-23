# Patrones de test

> Código analizado: `66ce3bd31cbef2549e64334ef5a2847de0778c0d` · Skill: `0205208ddd355a41ddf4936838748f74047f08fa`

## 1) Stack de test y comandos

- Framework principal: JUnit 5 mediante `spring-boot-starter-test` (`pom.xml:11`; `src/test/java/com/example/bank/account/AccountServiceTest.java:9`).
- Aserciones y mocks: AssertJ (`AccountServiceTest.java:3-4`). Mockito está incluido en el starter pero no se usa.
- Comandos (derivados de `pom.xml`, **no ejecutados** en esta sesión):

```bash
mvn -B test                              # todos los tests [TODO verificar]
mvn -B -Dtest=AccountServiceTest test    # test único [TODO verificar]
# integración/e2e: [TODO] no separados del resto
# cobertura: [TODO] no hay herramienta configurada
```

## 2) Organización de tests

- Ubicación: `src/test/java/com/example/bank/account/`, paquete espejo del código de producción (`AccountServiceTest.java:1`).
- Nomenclatura: sufijo `Test` (`AccountServiceTest`).
- Configuración de test: se define en la anotación del propio test (`AccountServiceTest.java:14`). No hay `application-test.properties` ni fixtures compartidas.

## 3) Matriz de alcance

| Alcance | Cubierto | Objetivo típico | Notas |
|---------|----------|-----------------|-------|
| Unitario | No | Entidades (`Account.apply`) y controlador | Sin tests dedicados |
| Integración | Sí (parcial) | `AccountService` con JPA y H2 | Un único método de test (`AccountServiceTest.java:18-30`) |
| E2E / HTTP | No | Endpoints de `AccountController` | Sin `@WebMvcTest` ni `MockMvc` |

## 4) Estrategia de mocks y aislamiento

- Enfoque principal: sin mocks. Los tests usan el contexto real de Spring Boot con H2 en memoria mediante `spring.datasource.url=jdbc:h2:mem:accounts-test;DB_CLOSE_DELAY=-1` (`AccountServiceTest.java:14`).
- Aislamiento: el contexto y la base de datos no se reinician entre métodos. No hay `@Transactional` en el test ni `@DirtiesContext`.
- Fallo frecuente: los tests comparten estado. Hoy hay un único método, así que no hay conflicto; con más tests que usen el mismo identificador `A100` (`AccountServiceTest.java:20`) el resultado dependería del orden.

## 5) Cobertura y señales de calidad

- Herramienta de cobertura y umbral: [TODO] no configurados.
- Cobertura actual: [TODO] no medida.
- Casos cubiertos (`AccountServiceTest.java:19-29`):
  - Movimiento repetido con el mismo `operationId` no duplica el saldo ni el movimiento.
  - Reutilizar `operationId` con importe distinto devuelve error.
  - Débito que deja saldo negativo devuelve error y el saldo no cambia.
- Casos sin cubrir observados:
  - Apertura de cuenta duplicada (`service/AccountService.java:24`).
  - Titular distinto en movimiento (`service/AccountService.java:53-55`).
  - Crédito, cuenta no encontrada (`service/AccountService.java:30`), validación de DTO.
  - Endpoints HTTP y códigos de respuesta.
  - Concurrencia del bloqueo pesimista.
- Zonas frágiles: el test depende de identificadores fijos (`A100`, `C100`, `op-1`).

## 6) Evidencia

- `pom.xml` (línea 11)
- `src/test/java/com/example/bank/account/AccountServiceTest.java`
- `src/main/java/com/example/bank/account/service/AccountService.java`
- `src/main/java/com/example/bank/account/domain/Account.java`
- Scan: sección `PERFORMANCE & TESTING` (sin configuración de rendimiento)

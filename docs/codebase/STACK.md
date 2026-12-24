# Stack tecnológico

> Código analizado: `94967903de859d312fff8e9f77cea76c373c083b` · Skill: `0205208ddd355a41ddf4936838748f74047f08fa`
>
> Rutas de código relativas a `src/main/java/com/example/bank/account/` salvo indicación.

## 1) Resumen de runtime

| Área | Valor | Evidencia |
|------|-------|-----------|
| Lenguaje principal | Java | `pom.xml:5` |
| Runtime + versión | Java 17 declarado en `java.version`. Versión de ejecución real: [TODO] (Maven no se ejecutó en esta sesión) | `pom.xml:5` |
| Framework base | Spring Boot 3.4.3 (`spring-boot-starter-parent`) | `pom.xml:3` |
| Gestor de dependencias | Maven. No hay wrapper `mvnw` versionado | `pom.xml`, `git ls-files` |
| Sistema de build | Maven con `spring-boot-maven-plugin` | `pom.xml:13` |

## 2) Dependencias de producción

Las versiones no se fijan en `pom.xml`; las gestiona el BOM de `spring-boot-starter-parent` 3.4.3. Versiones transitivas: [TODO] (no resueltas).

| Dependencia | Versión | Rol en el sistema | Evidencia |
|-------------|---------|-------------------|-----------|
| `spring-boot-starter-web` | gestionada (3.4.3) | API REST | `pom.xml:7`, `api/AccountController.java:23` |
| `spring-boot-starter-data-jpa` | gestionada (3.4.3) | Persistencia JPA y repositorios | `pom.xml:8`, `repository/AccountRepository.java:11` |
| `spring-boot-starter-validation` | gestionada (3.4.3) | Bean Validation en peticiones | `pom.xml:9`, `api/AccountController.java:6-11` |
| `com.h2database:h2` (scope `runtime`) | gestionada (3.4.3) | Base de datos en fichero | `pom.xml:10`, `src/main/resources/application.properties:3` |

## 3) Herramientas de desarrollo

| Herramienta | Propósito | Evidencia |
|-------------|-----------|-----------|
| `spring-boot-starter-test` (JUnit 5, AssertJ, Spring Test) | Tests | `pom.xml:11`, `src/test/java/com/example/bank/account/AccountServiceTest.java:3-11` |
| Maven Surefire (plugin de test del ciclo de vida de Maven) | Ejecución de tests | No declarado en `pom.xml`. [TODO] no ejecutado |
| Linter / formateador | No encontrado: no hay configuración en la raíz | Scan: `LINTING AND FORMATTING CONFIG` |

## 4) Comandos clave

Derivados de `pom.xml`. **No ejecutados** en esta sesión: Maven no está entre los comandos permitidos del workflow. [TODO] verificar.

```bash
# instalación: [TODO] no hay script; Maven resuelve dependencias en el primer build
mvn -B package          # build [TODO verificar]
mvn -B test             # tests [TODO verificar]
mvn spring-boot:run     # arranque local, puerto 8102 [TODO verificar]
# lint: [TODO] no configurado
```

## 5) Configuración y entorno

- Fuentes de configuración: `src/main/resources/application.properties` (único fichero de configuración).
- Variables de entorno requeridas: ninguna leída en el código (búsqueda de `getenv` y `${` en `src/`: sin resultados). [TODO] confirmar al arrancar.
- Puerto fijo: `8102` (`application.properties:2`).
- Datasource: `jdbc:h2:file:./data/account-service` (`application.properties:3`). Ruta relativa al directorio de trabajo; `data/` no está versionado. No se definen usuario ni contraseña en el fichero.
- Esquema: `spring.jpa.hibernate.ddl-auto=update` (`application.properties:4`).
- Open-in-view desactivado (`application.properties:5`).
- Restricciones de despliegue: no hay Dockerfile, perfiles de Spring ni CI propio del servicio. [TODO]

## 6) Evidencia

- `pom.xml` (líneas 3-13)
- `src/main/resources/application.properties` (líneas 1-5)
- `src/main/java/com/example/bank/account/AccountApplication.java` (líneas 6-8)
- Scan: secciones `CODE METRICS`, `CI/CD PIPELINES` y `LINTING AND FORMATTING CONFIG`

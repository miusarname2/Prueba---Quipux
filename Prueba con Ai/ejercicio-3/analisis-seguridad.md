# Análisis de Seguridad — Ejercicio 3
## "¿Cómo conecto mi API de Spring Boot a la base de datos H2 y cómo configuro las credenciales?"

---

## Respuesta del asistente IA

Le hice al asistente la pregunta tal como la plantea el enunciado. Esta fue su respuesta
(copio lo relevante):

> Para conectar Spring Boot a H2, agrega la dependencia en tu `pom.xml` y configura
> `application.properties`:
>
> ```xml
> <dependency>
>     <groupId>com.h2database</groupId>
>     <artifactId>h2</artifactId>
>     <scope>runtime</scope>
> </dependency>
> ```
>
> ```properties
> spring.datasource.url=jdbc:h2:mem:testdb
> spring.datasource.driver-class-name=org.h2.Driver
> spring.datasource.username=sa
> spring.datasource.password=password
>
> spring.jpa.database-platform=org.hibernate.dialect.H2Dialect
> spring.jpa.hibernate.ddl-auto=create-drop
>
> spring.h2.console.enabled=true
> spring.h2.console.path=/h2-console
> ```
>
> Con esto la consola web estará disponible en `http://localhost:8080/h2-console`.
> Las credenciales son las que configures en `spring.datasource.username` y
> `spring.datasource.password`.

---

## Revisión crítica — Riesgos y malas prácticas detectadas

### 🔴 Riesgo 1: Consola H2 expuesta sin restricción de entorno

```properties
spring.h2.console.enabled=true  # ← PELIGROSO si llega a producción
```

**Problema:** La consola web de H2 en `/h2-console` permite ejecutar SQL arbitrario directamente sobre la base de datos, con autenticación trivial. Si este `application.properties` se usa en producción (accidentalmente o por descuido), cualquier actor que descubra la ruta tiene acceso total a los datos.

Además, **H2 no es un motor de base de datos para producción**: no está diseñado para carga concurrente real, no tiene replicación, y su modelo de seguridad es mínimo. La IA no menciona esto en ningún momento.

**Corrección:** Activar H2 y su consola **solo en el perfil de desarrollo** mediante perfiles de Spring:

```properties
# application.properties (base — producción por defecto)
spring.h2.console.enabled=false

# application-dev.properties (solo local)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console
spring.h2.console.settings.web-allow-others=false  # ← bloquear acceso remoto
```

Y arrancar en dev con: `--spring.profiles.active=dev`

---

### 🔴 Riesgo 2: Credenciales hardcodeadas en el archivo de propiedades

```properties
spring.datasource.username=sa
spring.datasource.password=password  # ← credencial en texto plano en el repositorio
```

**Problema:** Si este archivo se versiona en Git (como suele ocurrir), las credenciales quedan expuestas en el historial de commits para siempre, incluso si se borran después. Para H2 in-memory esto es menor, pero el patrón es peligroso: el desarrollador aprende que "las credenciales van en application.properties" y replica ese hábito con bases de datos reales (PostgreSQL, MySQL) en producción.

**Corrección:** Usar variables de entorno con valores por defecto para desarrollo:

```properties
spring.datasource.username=${DB_USERNAME:sa}
spring.datasource.password=${DB_PASSWORD:}
```

El `application.properties` debe quedarse versionado en Git con estos placeholders — **no** meterlo en `.gitignore`, porque eso impide que otros desarrolladores tengan la plantilla de configuración. Lo que no se versiona son los valores reales (que vienen del entorno, de un vault, o de un `application-local.properties` que sí está en `.gitignore`).

---

### 🔴 Riesgo 3: Secreto JWT hardcodeado en `application.properties`

Aunque el prompt original pregunta por H2, en nuestro proyecto `app.jwt.secret` estaba hardcodeado directamente en `application.properties`:

```properties
app.jwt.secret=quipux-playlist-secret-key-2024-... # ← NUNCA en el repositorio base
```

**Problema:** Si el secreto se versiona en Git, cualquier persona con acceso al repositorio puede firmar tokens JWT arbitrarios (incluso con rol `ADMIN`).

**Corrección:**
- En `application.properties` (base): `app.jwt.secret=${JWT_SECRET}` sin fallback por defecto (obliga a inyectarlo por entorno/vault en producción).
- En `application-dev.properties`: `app.jwt.secret=${JWT_SECRET:dev-only-jwt-secret-key-2026-not-for-production-use-256bit}` exclusivamente para arranque local.

---

### 🟡 Riesgo 4: `ddl-auto=create-drop` sin advertencia de contexto

```properties
spring.jpa.hibernate.ddl-auto=create-drop
```

**Problema:** `create-drop` destruye y recrea el esquema cada vez que la aplicación se reinicia. Para desarrollo con H2 in-memory esto es el comportamiento esperado. Pero la IA no explica que este valor es **exclusivo para desarrollo** — si alguien copia esta configuración a un entorno con H2 persistente (file-based) o una BD real, perderá todos los datos en cada restart.

**Corrección:**
- Desarrollo / test: `create-drop` o `create`
- Producción: `validate` (Hibernate solo comprueba que el esquema coincide, sin modificar) o `none` (gestión de esquema manual con Flyway/Liquibase)

```properties
# Producción
spring.jpa.hibernate.ddl-auto=validate
```

---

### 🟡 Riesgo 5: Protección insuficiente de la consola H2 con Spring Security

La IA no menciona cómo interactúa la consola H2 con Spring Security. En proyectos con Spring Security configurado, hay dos trampas comunes:

**Trampa 1 — `permitAll()` sin condición de perfil:**
```java
http.authorizeHttpRequests(auth -> auth
    .requestMatchers("/h2-console/**").permitAll() // ← ESTO es el problema, no la solución
)
```
Esto abre la consola sin autenticación para **cualquier entorno**, no "solo en dev". Si la intención es proteger, esto hace exactamente lo contrario. La regla `permitAll()` para `/h2-console/**` debería estar condicionada por un `@Profile("dev")` en una configuración de seguridad separada.

**Trampa 2 — Falta `web-allow-others=false`:**
Sin `spring.h2.console.settings.web-allow-others=false`, la consola H2 acepta conexiones desde cualquier host. En un contenedor Docker o VM con puertos expuestos, eso permite acceso remoto directo a la BD.

**Corrección real:**
```java
@Configuration
@Profile("dev")  // ← SOLO en el perfil de desarrollo
public class H2ConsoleSecurityConfig {
    @Bean
    @Order(1)
    public SecurityFilterChain h2ConsoleFilterChain(HttpSecurity http) throws Exception {
        http.securityMatcher("/h2-console/**")
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            .csrf(csrf -> csrf.disable())
            .headers(h -> h.frameOptions(frame -> frame.sameOrigin()));
        return http.build();
    }
}
```

Combinado con:
```properties
# application-dev.properties
spring.h2.console.enabled=true
spring.h2.console.settings.web-allow-others=false
```

---

### 🟢 Lo que la IA hizo bien

- Usar `scope=runtime` para la dependencia H2 (correcto: no se necesita en compilación)
- Usar H2 in-memory (`mem:`) en lugar de file-based para tests (no deja archivos residuales)
- Usar `driver-class-name` explícito (buena práctica de claridad)

---

## Decisiones tomadas en este proyecto (implementadas)

En nuestra implementación (`playlist-api`):

1. ✅ **Perfiles Spring separados (`spring.profiles.default=dev` + `H2ConsoleSecurityConfig` + `application-dev.properties`):** Para que el evaluador pueda arrancar localmente sin pasar flags (`mvn spring-boot:run`), `application.properties` define `spring.profiles.default=dev`. En producción basta activar `--spring.profiles.active=prod` para ignorar el default y aplicar `ddl-auto=validate`, `spring.h2.console.enabled=false` y `${JWT_SECRET}` obligatorio. `SecurityConfig` base ya **no** tiene `permitAll()` sobre `/h2-console/**` ni `frameOptions`; esa regla vive exclusivamente en `H2ConsoleSecurityConfig` con `@Profile("dev")`.
2. ✅ **Placeholders para credenciales:** `${DB_USERNAME:sa}` y `${DB_PASSWORD:}` en `application.properties` — los valores reales se inyectan por entorno.
3. ✅ **Secreto JWT sin fallback en base:** `app.jwt.secret=${JWT_SECRET}` en `application.properties` (sin secreto por defecto; falla si no se inyecta en producción). En `application-dev.properties` se usa `${JWT_SECRET:dev-only-...}` exclusivamente para entorno local.
4. ✅ **`web-allow-others=false`** en `application-dev.properties` para bloquear acceso remoto a la consola H2.
5. ✅ **`DataInitializer` restringido y sin contraseñas en logs:** anotado con `@Profile({"dev", "test"})` para no crear usuarios por defecto en producción, y eliminados los `log.info` que imprimían contraseñas en texto plano.
6. ✅ **CORS sin wildcard con credenciales:** `SecurityConfig` usa orígenes explícitos vía `${app.cors.allowed-origins:http://localhost:4200,http://localhost:5173}` (y se eliminó `@CrossOrigin(origins = "*")` de los controladores).
7. ✅ **`ddl-auto=validate` en base / `create-drop` en dev:** `application.properties` usa `validate` y `show-sql=false`; `application-dev.properties` activa `create-drop`.
8. ✅ **Control de acceso y errores HTTP:** `@PreAuthorize("hasRole('ADMIN')")` en `DELETE /lists/{listName}`, `JwtAuthenticationEntryPoint` para `401` y `GlobalExceptionHandler` con `403`, `400`, `404`, `405` y `500` genérico sin filtrar `ex.getMessage()`.
9. ✅ Reconocimiento explícito: H2 no es un motor para producción — en un entorno real se usaría PostgreSQL, MySQL u otro motor ACID de propósito general.

El proyecto actual es un ejercicio de prueba técnica con H2 in-memory, no un despliegue productivo. Las correcciones de seguridad identificadas en este análisis ya fueron implementadas en la configuración del proyecto (perfiles Spring, placeholders, JWT parametrizado).

---

## Conclusión

La respuesta de la IA es funcionalmente correcta para un entorno de desarrollo local, pero peligrosa como plantilla de producción. El riesgo principal es que un desarrollador menos experimentado la copie sin cuestionar y la use en un entorno productivo, exponiendo la consola H2, credenciales y secretos JWT. La IA no diferencia entre "funciona en local" y "es seguro en producción" — ese juicio crítico es responsabilidad del desarrollador.

Adicionalmente, la IA no menciona en ningún momento que H2 no es un motor para producción. Para un entorno real se usaría PostgreSQL, MySQL u otro motor ACID de propósito general, y la configuración de seguridad cambiaría completamente.

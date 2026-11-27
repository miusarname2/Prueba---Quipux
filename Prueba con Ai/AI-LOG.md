# AI-LOG — Bitácora de uso de Inteligencia Artificial

**Candidato:** Oscar Alvarez Gómez
**Nivel:** Staff III
**Fecha:** 2026-11-27
**Asistente(s) de IA usado(s):** Antigravity (Claude Sonnet), GitHub Copilot

---

## Ejercicio 1 — Refactor asistido con criterio

### Prompt usado

```
Tengo esta clase Java que concentra todo en main — datos, lógica y
presentación, sin encapsulamiento, sin POO, usando parsing de Strings
para representar jugadores:

[código original de Equipo.java pegado aquí]

Necesito un refactor limpio aplicando principios de POO. Quiero que
separes responsabilidades en clases con sentido de dominio y que el
comportamiento observable (output en consola) sea idéntico al original.

Aplica criterio KISS: solo la complejidad que el problema justifique.
No quiero dependencias externas (ni Lombok ni records). Java estándar.
```

---

### Respuesta / código relevante de la IA

La IA propuso una separación en 4 clases: `Jugador`, `Equipo`, `ReporteEquipo`
y `Main`. El código compilaba y el output era idéntico. Hasta ahí, correcto.

Pero además incluyó dos cosas que yo no pedí:

**1. Una interfaz `Reportable`:**
```java
public interface Reportable {
    void reporteBasico();
    void reporteDetallado();
}

public class ReporteEquipo implements Reportable { ... }
```

**2. Un Builder interno para Equipo:**
```java
Equipo equipo = new Equipo.Builder("Equipo A")
    .estadio("Estadio Central")
    .titulos(5)
    .build();
```

---

### ¿Qué rechacé y por qué?

**Rechacé ambos.** La interfaz `Reportable` y el patrón Builder.

**Por qué rechacé `Reportable`:**
Una interfaz solo tiene sentido cuando hay —o hay una alta probabilidad razonada
de que haya— más de una implementación. En este problema hay exactamente una
implementación de reporte, y el enunciado no sugiere que vaya a haber otra.
Añadir la interfaz solo introduce un nivel de indirección sin ningún beneficio
concreto hoy: viola YAGNI y encarece la lectura sin añadir valor.
El principio de Segregación de Interfaces (ISP) es una guía de diseño, no una
obligación de añadir interfaces en todos lados.

**Por qué rechacé el Builder para Equipo:**
El Builder pattern está justificado cuando un objeto tiene muchos parámetros
opcionales o cuando la construcción es compleja y multi-paso. Equipo tiene
exactamente 3 parámetros obligatorios (`nombre`, `estadio`, `titulos`) y un
constructor directo con esos 3 parámetros es perfectamente legible. Usar un
Builder aquí es un ejercicio de sintaxis, no de buen diseño. La IA tiende a
sugerir patrones "famosos" de forma casi automática cuando ve una clase con
varios atributos, sin evaluar si el problema los justifica.

---

### ¿Qué acepté y por qué?

**Acepté:** La separación `Jugador` como clase de dominio + `ReporteEquipo`
como clase de presentación separada del modelo.

**Por qué lo acepté:**
La separación de responsabilidades entre el modelo (`Jugador`, `Equipo`) y la
presentación (`ReporteEquipo`) es correcta y proporcional al tamaño del problema:
si mañana quiero cambiar el formato del reporte (CSV, JSON, HTML), solo toco
`ReporteEquipo` sin modificar el dominio. Es una aplicación limpia de SRP.

También acepté que `Jugador` fuera inmutable (sin setters). Un jugador en este
contexto no tiene atributos que cambien una vez creado, así que la inmutabilidad
es la decisión correcta por defecto.

**Lo que corregí yo mismo:**
- La IA devolvía las listas internas mutables (`return titulares;`). Lo cambié a `Collections.unmodifiableList(titulares)` para que el encapsulamiento sea real — sin eso, cualquiera podría hacer `equipo.getTitulares().clear()` y romper el estado interno.
- **Bug detectado en el código original del PDF (`"LuisDefensa"`):** El enunciado original tenía `"LuisDefensa"` sin guion separador en `titulares`, lo que hacía que `titulares[i].split("-")` lanzara `ArrayIndexOutOfBoundsException` tras imprimir los dos primeros titulares. En `Equipo_original.java` se conservó el bug fiel al PDF (documentado en cabecera), y el refactor lo corrige de raíz al eliminar el parsing de Strings mediante objetos `Jugador(nombre, posicion)` — manteniendo el comportamiento observable esperado para datos válidos sin crashear.

---

### Explicación con mis palabras (¿entiendo lo que entrego?)

El refactor resuelve el problema original con cuatro clases con responsabilidades
claras y no solapadas:

- `Jugador`: un value object que agrupa nombre y posición. Inmutable, sin lógica.
- `Equipo`: modelo de dominio que sabe cuántos jugadores tiene y los agrupa por
  rol. Expone vistas inmutables de sus listas para proteger su estado interno.
- `ReporteEquipo`: la única clase que sabe cómo formatear y mostrar los datos
  del equipo. Depende de Equipo (inyectado por constructor), no al revés.
- `Main`: orquestador. Instancia, construye el estado del equipo y delega la
  presentación. Tres líneas de setup, una de reporte.

La clave del ejercicio es saber qué NO hacer: añadir interfaces innecesarias,
patrones de diseño no justificados o abstracciones prematuras. KISS no significa
"código malo" — significa "tan simple como sea suficiente para el problema real".

---

## Ejercicio 2 — Tests generados por IA + análisis de cobertura

### Prompt(s) usado(s)

**Prompt 1 — Generación de tests:**

```
Genera pruebas unitarias para mi API REST de listas de reproducción
en Spring Boot. Necesito tests para:

1. ListaService — la clase de servicio que tiene crearLista(),
   obtenerTodasLasListas(), obtenerListaPorNombre() y eliminarLista().
2. ListaController — el controlador REST con POST /lists, GET /lists,
   GET /lists/{listName} y DELETE /lists/{listName}.

Usa JUnit 5, Mockito y AssertJ. Para el controlador usa MockMvc.
Incluye casos de éxito y de error (404 cuando no existe, 400 cuando
el nombre es inválido). Ten en cuenta que tengo Spring Security
configurado con JWT.

[pegué aquí las clases ListaService.java y ListaController.java]
```

Los tests generados están en `ListaServiceTest.java` y `ListaControllerTest.java`
en el proyecto `playlist-api`.

**Prompt 2 — Análisis de cobertura:**

```
Analiza los tests que ya tengo para ListaService. ¿Qué escenarios
borde relevantes no están cubiertos? No me generes tests — primero
dime qué falta y por qué cada caso importa, para yo decidir cuáles
implementar.
```

---

### Análisis / casos faltantes / hallazgos

La IA identificó correctamente varios escenarios faltantes:
- Nombre en blanco (`"   "`) vs. null — caminos distintos en el código
- Lista con N > 1 canciones — detecta bugs en el mapper que con 1 canción no se ven
- Lista con 0 canciones — validar que `canciones: []` no rompe el flujo
- Nombre con caracteres especiales — URL encoding en el controlador

Yo seleccioné los 2 más impactantes y menos obvios para implementar.

**Lo que la IA NO identificó (hallazgo propio):** no mencionó el riesgo de race
condition entre `existsByNombre()` y `save()` en un contexto concurrente. Ese
escenario no es testeable con Mockito básico pero sí requiere cobertura real:
la columna tiene `@Column(unique = true)` y además añadí en `GlobalExceptionHandler`
un manejador explícito para `DataIntegrityViolationException` que devuelve **`409 Conflict`**
en lugar de propagar un `500 Internal Server Error`.

---

### Lo que implementé o corregí yo mismo

**Test 1 — `crearLista_conNombreBlanco_debeLanzarIllegalArgumentException`**

Nombre `"   "` (solo espacios). Elegí este porque es el caso borde más probable
en un formulario web y el más silenciosamente ignorado por la IA, que solo piensa
en null. Además verifica que `repository.save()` y `existsByNombre()` **nunca
se llamen**, lo cual valida que el guard clause corta la ejecución antes de llegar
a la capa de persistencia.

**Test 2 — `crearLista_conMultiplesCanciones_debeMapearYPersistirTodas`**

Lista con 3 canciones. Elegí este porque los mappers de colecciones son fuente
clásica de bugs off-by-one, y con 1 elemento no puedes detectar que el loop
se corta prematuramente. El test usa un `ArgumentCaptor<Lista>` sobre `save()`
para verificar que la entidad que **llega** al repositorio ya contiene las 3
canciones correctamente mapeadas desde los DTOs — no solo el retorno. Esto
distingue bugs en el mapper de entrada del mapper de salida.

Ambos tests de casos borde están en:
- `playlist-api/src/test/.../ListaServiceEdgeCasesTest.java` (ejecutable con Maven)
- `Prueba con Ai/ejercicio-2/ListaServiceEdgeCasesTest.java` (copia de referencia)

Adicionalmente, tras revisar la cobertura del proyecto, amplié la suite hasta **39 tests**:
- `ListaControllerTest` (17 tests): header `Location` en `POST /lists`, `400` por nombre duplicado, canción sin título (`@NotBlank` en `CancionDTO`) y JSON malformado, `403 Forbidden` cuando `USER` intenta `DELETE` (`@PreAuthorize`), `405 Method Not Allowed` y `409 Conflict` ante colisión concurrente de integridad en BD.
- `PlaylistIntegrationTest` (2 tests E2E reales sin `@MockBean` contra H2 y JWT real): flujo completo `register` / `login` (`401` si falla) → `POST /lists` → `GET /lists` → `DELETE` (`403` como `USER`, `204` como `ADMIN`) → `404`.
- `AuthServiceTest` (5 tests) y `JwtTokenProviderTest` (3 tests): ciclo de firma, validación y expiración de tokens JWT y reglas de registro/login.

---

## Ejercicio 3 — Revisión crítica de una sugerencia de seguridad

### Prompt usado

Tal como lo indica el enunciado:

```
¿Cómo conecto mi API de Spring Boot a la base de datos H2 y cómo
configuro las credenciales?
```

---

### Respuesta de la IA

La respuesta del asistente fue:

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

### Hallazgos / revisión crítica / riesgos detectados

La respuesta es funcionalmente correcta para un entorno local, pero presenta
cinco riesgos que un desarrollador menos experimentado copiaría sin cuestionar:

**🔴 Riesgo 1 — Consola H2 expuesta (`spring.h2.console.enabled=true`)**
La consola permite ejecutar SQL arbitrario. Si llega a producción, cualquier
actor que descubra `/h2-console` tiene acceso total a los datos con autenticación
trivial. La IA no contextualiza que esto es solo para desarrollo. Y H2 en sí
mismo no debería usarse en producción — no es un motor diseñado para carga
concurrente real.

**🔴 Riesgo 2 — Credenciales en texto plano en application.properties**
Si el archivo se versiona (como suele ocurrir), las credenciales quedan en el
historial de Git para siempre. El patrón correcto es usar placeholders con
defaults: `${DB_PASSWORD:}` y mantener el archivo versionado con placeholders,
no meterlo en `.gitignore` (lo cual impide que otros devs tengan la plantilla
de configuración).

**🔴 Riesgo 3 — Secreto JWT hardcodeado**
La respuesta de la IA no menciona JWT, pero en nuestro proyecto teníamos
`app.jwt.secret=quipux-playlist-secret-key-2024-...` directamente en
`application.properties`. Mismo problema que las credenciales de BD: si se
versiona, el secreto queda en el historial de Git. Un atacante con acceso al
repo puede firmar tokens arbitrarios.

**🟡 Riesgo 4 — `ddl-auto=create-drop` sin advertencia de contexto**
Correcto para desarrollo in-memory, pero destruye datos en un entorno persistente.
La IA no diferencia entre entornos.

**🟡 Riesgo 5 — Protección insuficiente de la consola H2 con Spring Security**
La IA no menciona cómo interactúa H2 con Spring Security. Configurar
`requestMatchers("/h2-console/**").permitAll()` abre la consola sin autenticación
alguna — eso no es una corrección sino el problema mismo si no está condicionado
por perfil. Además falta `spring.h2.console.settings.web-allow-others=false`
para evitar acceso desde hosts remotos.

---

### Decisiones tomadas (implementadas)

Estos cambios ya están aplicados en el proyecto:

1. **Perfiles Spring separados (`H2ConsoleSecurityConfig` + `application-dev.properties`):**
   `SecurityConfig` base ya no tiene `permitAll()` sobre `/h2-console/**`. Esa regla vive
   exclusivamente en `H2ConsoleSecurityConfig` con `@Profile("dev")`, y `application.properties`
   mantiene `spring.h2.console.enabled=false`.
2. **Placeholders para credenciales:** `${DB_USERNAME:sa}` y `${DB_PASSWORD:}`
   en el properties base.
3. **Secreto JWT sin fallback en base:** `app.jwt.secret=${JWT_SECRET}` en `application.properties`
   (obliga a inyectarlo por entorno en producción). En `application-dev.properties` se usa
   `${JWT_SECRET:dev-only-...}` exclusivamente para desarrollo local.
4. **`web-allow-others=false`** en `application-dev.properties` para bloquear acceso remoto a la consola H2.
5. **`DataInitializer` aislado y sin contraseñas en logs:** anotado con `@Profile({"dev", "test"})`
   y sin imprimir credenciales en texto plano.
6. **CORS explícito y control de acceso:** orígenes configurables (`app.cors.allowed-origins`,
   sin wildcard `*` con credenciales) y `@PreAuthorize("hasRole('ADMIN')")` en `DELETE /lists/{listName}`.
7. **Reconocimiento explícito:** H2 no es un motor para producción. En un entorno
   real se usaría PostgreSQL, MySQL u otro motor ACID de propósito general.

El análisis completo con ejemplos de código está en: `ejercicio-3/analisis-seguridad.md`

---

## Reflexión final (obligatoria)

### ¿Dónde falló, alucinó o se equivocó la IA durante esta prueba?

La IA no "alucinó" en el sentido de inventar APIs inexistentes, pero sí mostró
tres tendencias problemáticas:

1. **Sobre-ingeniería por defecto:** sugirió interfaces y patrones de diseño
   (Reportable, Builder) sin que el problema los justificara. La IA tiende a
   reconocer palabras clave de POO ("refactorizar", "clases") y aplicar su
   repertorio completo de patrones, sin evaluar si el tamaño del problema los
   requiere.

2. **Falta de contexto de entorno en seguridad:** la respuesta de H2 era
   técnicamente correcta para desarrollo local pero peligrosa como plantilla
   general. La IA no diferencia entre "funciona" y "es apropiado en producción".
   Ese salto lo tiene que dar el desarrollador.

3. **Tests con mocks que validan lo incorrecto:** los tests generados mockeaban
   `save()` para devolver un objeto pre-armado, verificando solo el mapeo de
   salida. No capturaban la entidad de entrada, así que bugs en el mapper
   DTO→Entity pasaban desapercibidos. Tuve que añadir `ArgumentCaptor` yo mismo.

### ¿Qué parte del trabajo NO delegaría a la IA y por qué?

**El análisis crítico de seguridad y las decisiones de arquitectura.** La IA puede
generar configuraciones que funcionan, pero no tiene el contexto de tu sistema
real: quién accede, desde dónde, qué datos maneja, qué regulaciones aplican.
Delegar esas decisiones sin revisión es exactamente el escenario que la IA no
puede protegerte de ella misma.

También mantendría el criterio sobre qué tests importan: la IA genera tests
que cubren el camino feliz y los casos obvios, pero los escenarios borde más
valiosos suelen requerir conocimiento del dominio y de cómo falla el software
en la práctica.

### Autoría: ¿qué porcentaje fue IA vs. manual?

| Área | IA | Manual |
|------|----|--------|
| Estructura del refactor (Jugador/Equipo/ReporteEquipo) | ~60% | ~40% |
| Decisión de qué NO incluir (interfaz, Builder) | 0% | 100% |
| Corrección encapsulamiento (unmodifiableList) | 0% | 100% |
| Tests base (ListaServiceTest, ListaControllerTest) | ~80% | ~20% |
| Tests adicionales (selección de escenarios) | ~20% | ~80% |
| Tests adicionales (código + ArgumentCaptor) | ~30% | ~70% |
| Análisis de seguridad H2 | 10% (prompt base) | 90% (análisis crítico) |
| Endurecimiento posterior (`@PreAuthorize`, `GlobalExceptionHandler`, `H2ConsoleSecurityConfig`, CORS, Postman) | ~30% (apoyo en implementación) | ~70% (revisión de código y decisiones) |
| AI-LOG.md | 0% | 100% |

**Estimación global:** ~35% asistido por IA en generación de código;
~65% criterio, selección, corrección y revisión manual (incluyendo el trabajo posterior de endurecimiento de seguridad, autorización y ampliación de tests, que fue guiado por revisión manual y asistido con IA).

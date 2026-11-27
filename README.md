# Prueba Técnica Quipux — Desarrollador Java | Staff III

**Candidato:** Oscar Mauricio Álvarez Gómez  
**Fecha:** 27/11/2026  

Este repositorio centraliza las tres entregas de la prueba técnica (**Prueba Práctica Java**, **Prueba Teórica** y **Módulo de IA**) junto con los enunciados originales en PDF y una guía de trazabilidad punto por punto para facilitar su revisión.

---

## 📁 Estructura del repositorio

```text
Prueba - Quipux/
├── README.md                          # Este índice general y mapa de trazabilidad
├── .gitignore
├── Prueba Java/                       # API REST Spring Boot + Frontend Vite/TS + Postman
│   ├── README.md                      # Guía detallada de ejecución, endpoints, seguridad y Autoría IA
│   ├── Prueba Java III (2).pdf        # Enunciado de la prueba práctica
│   ├── PLANTILLA-AI-LOG.pdf           # Plantilla oficial del registro de IA
│   ├── playlist-api/                  # Backend Spring Boot 3 + JPA + H2 + JWT (39 tests)
│   │   ├── mvnw / mvnw.cmd            # Maven Wrapper portable
│   │   └── postman/                   # Colección Postman lista para importar
│   └── playlist-frontend/             # SPA en Vite 5 + TypeScript
├── Prueba teorica/                    # Prueba teórica diligenciada + documentación D y E
│   ├── Teorica-Staff-III.pdf          # PDF respondido (Partes A, B, C, D y E)
│   └── Documentacion-Parte-D-E.md     # SQL, diagramas Mermaid y código Java de Biblioteca
└── Prueba con Ai/                     # Módulo de IA
    ├── Modulo-IA-Staff-III.pdf        # Enunciado del módulo de IA
    ├── AI-LOG.md                      # Bitácora diligenciada según PLANTILLA-AI-LOG.pdf
    ├── ejercicio-1/                   # Refactor POO/KISS (Equipo_original.java + refactor/)
    ├── ejercicio-2/                   # Análisis de cobertura + copia de tests borde
    └── ejercicio-3/                   # Revisión crítica de seguridad (H2, JWT, perfiles, CORS)
```

---

## 🚀 Verificación rápida (para evaluadores)

### 1. Ejecutar todas las pruebas del Backend (39 tests)
Gracias a `spring.profiles.default=dev`, no requiere flags adicionales para arrancar o probar localmente:

```bash
cd "Prueba Java/playlist-api"
./mvnw test          # Linux / macOS / Git Bash
# o en Windows PowerShell / CMD:
.\mvnw.cmd test
```

### 2. Levantar el Backend y probar en Postman
```bash
cd "Prueba Java/playlist-api"
./mvnw spring-boot:run
```
- API disponible en `http://localhost:8080`
- Importar la colección [`Playlist-API-Quipux.postman_collection.json`](Prueba%20Java/playlist-api/postman/Playlist-API-Quipux.postman_collection.json) (el login guarda automáticamente el token JWT en `{{token}}`)
- Consola H2 (solo perfil `dev`): `http://localhost:8080/h2-console` (`jdbc:h2:mem:playlistdb`, usuario `sa`, sin contraseña)

### 3. Levantar el Frontend (Vite + TypeScript)
```bash
cd "Prueba Java/playlist-frontend"
npm install
npm run dev
```
- Disponible en `http://localhost:4200` (con proxy hacia `:8080` para `/lists` y `/api`)

---

## 🗺️ Trazabilidad por PDF (dónde se responde cada requisito)

### 1. Prueba Práctica Java — [`Prueba Java/Prueba Java III (2).pdf`](Prueba%20Java/Prueba%20Java%20III%20(2).pdf)

| Requisito del PDF | Dónde se implementa / responde | Detalles clave |
|---|---|---|
| API REST Maven + JPA (`POST /lists`, `GET /lists`, `GET /lists/{listName}`, `DELETE /lists/{listName}`) | [`ListaController.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/controller/ListaController.java)<br>[`ListaService.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/service/ListaService.java)<br>[`GlobalExceptionHandler.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/exception/GlobalExceptionHandler.java) | `201 Created` + header `Location`, `400` en nombre inválido/duplicado, `409` ante colisión concurrente en BD, `404` si no existe, `204` al eliminar (`@PreAuthorize("hasRole('ADMIN')")`) |
| Modelo JSON `Lista` y `Cancion` | [`Lista.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/model/Lista.java), [`Cancion.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/model/Cancion.java)<br>[`ListaDTO.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/dto/ListaDTO.java), [`CancionDTO.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/dto/CancionDTO.java)<br>[`ListaRepository.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/repository/ListaRepository.java) | Relación bidireccional `@OneToMany` / `@ManyToOne`, validaciones `@NotBlank` / `@Valid` y `@EqualsAndHashCode`/`@ToString` seguros |
| Autenticación y autorización | [`SecurityConfig.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/security/SecurityConfig.java)<br>[`H2ConsoleSecurityConfig.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/security/H2ConsoleSecurityConfig.java)<br>[`JwtTokenProvider.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/security/JwtTokenProvider.java), [`JwtAuthenticationFilter.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/security/JwtAuthenticationFilter.java)<br>[`AuthController.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/controller/AuthController.java), [`AuthService.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/service/AuthService.java)<br>[`DataInitializer.java`](Prueba%20Java/playlist-api/src/main/java/com/quipux/playlist/DataInitializer.java) | JWT stateless (`401` con `JwtAuthenticationEntryPoint`), roles `USER`/`ADMIN`, `DELETE` exclusivo para `ADMIN` (`403` para `USER`), `@Profile({"dev", "test"})` en seed sin contraseñas en logs, CORS explícito |
| Base de datos runtime (H2) | [`application.properties`](Prueba%20Java/playlist-api/src/main/resources/application.properties)<br>[`application-dev.properties`](Prueba%20Java/playlist-api/src/main/resources/application-dev.properties) | H2 in-memory con perfiles separados (`spring.profiles.default=dev` para arranque local; `prod` exige `${JWT_SECRET}` y `ddl-auto=validate`) |
| Cliente REST configurado (Postman) | [`Playlist-API-Quipux.postman_collection.json`](Prueba%20Java/playlist-api/postman/Playlist-API-Quipux.postman_collection.json) | Flujo completo Auth (`admin`/`user`/credenciales inválidas) + CRUD de `/lists` + aserciones de `201`, `Location`, `400`, `401`, `403`, `404` |
| Pruebas unitarias y de integración | [`ListaServiceTest.java`](Prueba%20Java/playlist-api/src/test/java/com/quipux/playlist/service/ListaServiceTest.java) (9)<br>[`ListaControllerTest.java`](Prueba%20Java/playlist-api/src/test/java/com/quipux/playlist/ListaControllerTest.java) (17)<br>[`ListaServiceEdgeCasesTest.java`](Prueba%20Java/playlist-api/src/test/java/com/quipux/playlist/ListaServiceEdgeCasesTest.java) (2)<br>[`AuthServiceTest.java`](Prueba%20Java/playlist-api/src/test/java/com/quipux/playlist/service/AuthServiceTest.java) (5)<br>[`JwtTokenProviderTest.java`](Prueba%20Java/playlist-api/src/test/java/com/quipux/playlist/security/JwtTokenProviderTest.java) (3)<br>[`PlaylistIntegrationTest.java`](Prueba%20Java/playlist-api/src/test/java/com/quipux/playlist/PlaylistIntegrationTest.java) (2 E2E reales)<br>[`DefaultProfileBootTest.java`](Prueba%20Java/playlist-api/src/test/java/com/quipux/playlist/DefaultProfileBootTest.java) (1) | **39 tests en total** ejecutables con `./mvnw test`, incluyendo flujo E2E real contra H2 y JWT real sin `@MockBean` |
| Proyecto Web con formularios | [`Prueba Java/playlist-frontend/`](Prueba%20Java/playlist-frontend/) | SPA en Vite + TypeScript con login, registro, listado, detalle, creación/eliminación y escape XSS |
| Documentación y evidencia de commits | [`Prueba Java/README.md`](Prueba%20Java/README.md) | Instrucciones completas, endpoints, seguridad y sección **Autoría IA** |

---

### 2. Prueba Teórica — [`Prueba teorica/Teorica-Staff-III.pdf`](Prueba%20teorica/Teorica-Staff-III.pdf)

| Sección del PDF | Dónde se responde | Contenido |
|---|---|---|
| **Parte A** — Java intermedio (preguntas 1–5) | [`Prueba teorica/Teorica-Staff-III.pdf`](Prueba%20teorica/Teorica-Staff-III.pdf) | Respondido directamente en el PDF (`Integer` cache, inmutabilidad de `String`, abstractas vs interfaces, `checked`/`unchecked`, `removeIf`) |
| **Parte B** — Colecciones y rendimiento (preguntas 6–8) | [`Prueba teorica/Teorica-Staff-III.pdf`](Prueba%20teorica/Teorica-Staff-III.pdf) | Respondido directamente en el PDF (`LinkedHashSet`, `O(1)` en `HashMap`, comparativa `ArrayList` vs `LinkedList`) |
| **Parte C** — Spring / REST / JPA (preguntas 9–12) | [`Prueba teorica/Teorica-Staff-III.pdf`](Prueba%20teorica/Teorica-Staff-III.pdf) | Respondido directamente en el PDF (`201 Created`, `@Autowired`, `@Entity`/`@Id`, problema N+1 y mitigaciones) |
| **Parte D** — SQL con relaciones (preguntas 13–15) | [`Prueba teorica/Documentacion-Parte-D-E.md`](Prueba%20teorica/Documentacion-Parte-D-E.md#parte-d--sql) y [`Teorica-Staff-III.pdf`](Prueba%20teorica/Teorica-Staff-III.pdf) | Modelo ER en Mermaid y consultas SQL (`JOIN`, `LEFT JOIN` / `NOT EXISTS`, `COUNT(p.id_persona)` + `GROUP BY`) |
| **Parte E** — Diseño: sistema de biblioteca (pregunta 16) | [`Prueba teorica/Documentacion-Parte-D-E.md`](Prueba%20teorica/Documentacion-Parte-D-E.md#parte-e--diseño-sistema-de-biblioteca) y [`Teorica-Staff-III.pdf`](Prueba%20teorica/Teorica-Staff-III.pdf) | Diagramas de clases y secuencia en Mermaid, implementación Java (`Libro`, `Usuario`, `Biblioteca`, `LibroNoDisponibleException`) y justificación de validación/concurrencia |

---

### 3. Módulo de IA — [`Prueba con Ai/Modulo-IA-Staff-III.pdf`](Prueba%20con%20Ai/Modulo-IA-Staff-III.pdf)

| Entregable / Ejercicio del PDF | Dónde se responde | Detalles |
|---|---|---|
| **Ejercicio 1** — Refactor asistido con criterio (`Equipo`) | [`Equipo_original.java`](Prueba%20con%20Ai/ejercicio-1/Equipo_original.java)<br>Refactor en [`Prueba con Ai/ejercicio-1/refactor/`](Prueba%20con%20Ai/ejercicio-1/refactor/):<br>• [`Jugador.java`](Prueba%20con%20Ai/ejercicio-1/refactor/Jugador.java)<br>• [`Equipo.java`](Prueba%20con%20Ai/ejercicio-1/refactor/Equipo.java)<br>• [`ReporteEquipo.java`](Prueba%20con%20Ai/ejercicio-1/refactor/ReporteEquipo.java)<br>• [`Main.java`](Prueba%20con%20Ai/ejercicio-1/refactor/Main.java) | Separación POO/SRP/KISS sin sobre-ingeniería (se rechazaron interfaz `Reportable` y `Builder`), listas inmutables en getters y corrección de parsing |
| **Ejercicio 2** — Tests generados por IA + análisis de cobertura + 2 tests propios | [`Prueba con Ai/ejercicio-2/README.md`](Prueba%20con%20Ai/ejercicio-2/README.md)<br>[`ListaServiceEdgeCasesTest.java`](Prueba%20Java/playlist-api/src/test/java/com/quipux/playlist/ListaServiceEdgeCasesTest.java) (ejecutable)<br>[`Copia de referencia`](Prueba%20con%20Ai/ejercicio-2/ListaServiceEdgeCasesTest.java) | Tests base en `playlist-api`, brechas detectadas (incluyendo race condition cubierta luego con `409`), test de nombre en blanco `"   "` y test multi-canción con `ArgumentCaptor` |
| **Ejercicio 3** — Revisión crítica de seguridad (H2 + credenciales + JWT) | [`analisis-seguridad.md`](Prueba%20con%20Ai/ejercicio-3/analisis-seguridad.md) | 5 riesgos detectados (consola H2, credenciales en properties, secreto JWT, `ddl-auto`, Spring Security/CORS) y mitigaciones implementadas en `playlist-api` |
| **Entregable 4** — `AI-LOG.md` completo | [`Prueba con Ai/AI-LOG.md`](Prueba%20con%20Ai/AI-LOG.md) | Diligenciado según la plantilla oficial |
| **Entregable 5** — Sección `"Autoría IA"` en README | [`Prueba Java/README.md`](Prueba%20Java/README.md#-autoría-ia) | Desglose de partes asistidas por IA vs. criterio y correcciones manuales |

---

### 4. Plantilla AI-LOG — [`Prueba Java/PLANTILLA-AI-LOG.pdf`](Prueba%20Java/PLANTILLA-AI-LOG.pdf)

| Sección de la plantilla | Dónde está diligenciada |
|---|---|
| Encabezado (Candidato, Nivel Staff III, Fecha, Asistentes) | [`Prueba con Ai/AI-LOG.md`](Prueba%20con%20Ai/AI-LOG.md#ai-log--bitácora-de-uso-de-inteligencia-artificial) |
| Ejercicio 1 (Prompt, respuesta, qué acepté, qué rechacé/corregí, explicación) | [`Prueba con Ai/AI-LOG.md`](Prueba%20con%20Ai/AI-LOG.md#ejercicio-1--refactor-asistido-con-criterio) |
| Ejercicio 2 (Prompts, análisis/hallazgos, tests propios) | [`Prueba con Ai/AI-LOG.md`](Prueba%20con%20Ai/AI-LOG.md#ejercicio-2--tests-generados-por-ia--análisis-de-cobertura) |
| Ejercicio 3 (Prompt, respuesta IA, 5 riesgos detectados, decisiones implementadas) | [`Prueba con Ai/AI-LOG.md`](Prueba%20con%20Ai/AI-LOG.md#ejercicio-3--revisión-crítica-de-una-sugerencia-de-seguridad) |
| Reflexión final obligatoria + desglose de autoría (`~35% IA / ~65% manual`) | [`Prueba con Ai/AI-LOG.md`](Prueba%20con%20Ai/AI-LOG.md#reflexión-final-obligatoria) |

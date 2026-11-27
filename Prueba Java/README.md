# 🎵 Playlist Manager – Prueba Técnica Quipux

Proyecto completo para la gestión de listas de reproducción, compuesto por:

- **`playlist-api/`** → Backend REST con Spring Boot 3 + JPA + H2 + JWT
- **`playlist-frontend/`** → Frontend SPA con Vite + TypeScript

---

## 🚀 Levantar el Backend

### Requisitos
- Java 17+
- Maven 3.x (o usar el wrapper `mvnw` / `mvnw.cmd` incluido)

### Pasos

```bash
cd playlist-api

# Compilar y ejecutar (arranca en perfil dev por defecto gracias a spring.profiles.default=dev)
mvn spring-boot:run
# o con el wrapper:
./mvnw spring-boot:run
# En producción usar perfil explícito con variable JWT_SECRET obligatoria:
# java -jar target/playlist-api-1.0.0.jar --spring.profiles.active=prod
```

La API queda disponible en **http://localhost:8080**

### Usuarios de prueba (pre-cargados)
| Usuario | Contraseña | Rol |
|---------|-----------|-----|
| `admin` | `admin123` | ADMIN, USER |
| `user`  | `user123`  | USER |

---

## 🌐 API Endpoints

### Autenticación (pública)
| Método | URI | Descripción |
|--------|-----|-------------|
| `POST` | `/api/auth/login` | Obtener token JWT |
| `POST` | `/api/auth/register` | Registrar usuario |

### Listas de Reproducción (requieren token JWT)
| Método | URI | Rol requerido | Código exitoso | Error |
|--------|-----|---------------|---------------|-------|
| `POST` | `/lists` | `USER` / `ADMIN` | `201 Created` (+ header `Location`) | `400` si nombre inválido o duplicado; `409` en colisión concurrente |
| `GET` | `/lists` | `USER` / `ADMIN` | `200 OK` | — |
| `GET` | `/lists/{listName}` | `USER` / `ADMIN` | `200 OK` | `404` si no existe |
| `DELETE` | `/lists/{listName}` | **`ADMIN`** (`@PreAuthorize`) | `204 No Content` | `403` si rol `USER`, `404` si no existe |

### Ejemplo de uso con curl

```bash
# 1. Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | python -c "import sys,json; print(json.load(sys.stdin)['token'])")

# 2. Crear lista
curl -X POST http://localhost:8080/lists \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "nombre": "Mi Lista Rock",
    "descripcion": "Clásicos del rock",
    "canciones": [
      {"titulo": "Bohemian Rhapsody", "artista": "Queen", "album": "A Night at the Opera", "anno": "1975", "genero": "Rock"}
    ]
  }'

# 3. Ver todas las listas
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/lists

# 4. Ver lista por nombre
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/lists/Mi%20Lista%20Rock

# 5. Eliminar lista
curl -X DELETE -H "Authorization: Bearer $TOKEN" http://localhost:8080/lists/Mi%20Lista%20Rock
```

### Formato JSON de los recursos

**Lista de Reproducción:**
```json
{
  "nombre": "Lista 1",
  "descripcion": "Lista de canciones de Spotify",
  "canciones": [
    {
      "titulo": "",
      "artista": "",
      "album": "",
      "anno": "",
      "genero": ""
    }
  ]
}
```

---

## 🗄️ Consola H2 (Base de datos)

Accede a: **http://localhost:8080/h2-console**

- **JDBC URL:** `jdbc:h2:mem:playlistdb`
- **Usuario:** `sa`
- **Contraseña:** *(vacía)*

---

## 🧪 Pruebas Unitarias y de Integración

```bash
cd playlist-api
mvn test
```

Cobertura (**39 tests en total**):
- `ListaServiceTest` → 9 tests (lógica de negocio)
- `ListaControllerTest` → 17 tests (controlador REST con MockMvc: CRUD, header `Location`, `400` duplicado/canción sin título/JSON malformado, `401`, `403` rol `USER` en `DELETE`, `405`, `409` colisión concurrente BD)
- `ListaServiceEdgeCasesTest` → 2 tests de casos borde (nombre en blanco + `ArgumentCaptor` para múltiples canciones)
- `AuthServiceTest` → 5 tests (login, credenciales inválidas, registro, duplicados username/email)
- `JwtTokenProviderTest` → 3 tests (generación, validación, token manipulado y token expirado)
- `PlaylistIntegrationTest` → 2 tests de integración End-to-End reales contra H2 y JWT real (sin `@MockBean`)
- `DefaultProfileBootTest` → 1 test verificando arranque directo con `spring.profiles.default=dev`

> **Nota HTTP `400` vs `409` en `POST /lists`:** un duplicado secuencial retorna `400 Bad Request` según el contrato del enunciado (`existsByNombre`), mientras que `409 Conflict` cubre la condición de carrera si dos peticiones simultáneas colisionan contra el constraint `unique` en BD.

---

## 📮 Colección de Postman

Se incluye una colección lista para importar en Postman en:

- [`playlist-api/postman/Playlist-API-Quipux.postman_collection.json`](playlist-api/postman/Playlist-API-Quipux.postman_collection.json)

Incluye login automático (guarda el token JWT en la variable `{{token}}`), registro, CRUD completo de `/lists` y pruebas negativas (`401`, `403` como `USER`, `400`, `404`).

---

## 🖥️ Levantar el Frontend

### Requisitos
- Node.js 18+ y npm

### Pasos

```bash
cd playlist-frontend

# Instalar dependencias
npm install

# Levantar en modo desarrollo (proxy a :8080)
npm run dev
```

Frontend disponible en **http://localhost:4200**

> El proxy de Vite redirige `/lists` y `/api` al backend en `:8080` automáticamente.

### Build de producción

```bash
npm run build
# Output en: dist/
```

---

## 🔐 Seguridad

- Autenticación mediante **JWT Bearer Token** (`spring.profiles.default=dev` para arranque local directo; en `prod`, `app.jwt.secret=${JWT_SECRET}` sin secreto por defecto)
- Autorización basada en roles: `DELETE /lists/{listName}` restringido a `ADMIN` mediante `@PreAuthorize("hasRole('ADMIN')")`
- Todos los endpoints `/lists/**` requieren token válido (`401 Unauthorized` si falta)
- Consola H2 y `DataInitializer` aislados al perfil `dev` (`H2ConsoleSecurityConfig` con `@Profile("dev")` y `web-allow-others=false`)
- CORS configurado con orígenes explícitos (`app.cors.allowed-origins`), sin wildcard `*` con credenciales
- **Almacenamiento del token en el frontend:** la SPA guarda el JWT en `localStorage` por simplicidad de la prueba técnica; para mitigar riesgo de XSS se escapan/renderizan de forma segura los textos dinámicos (`username`, alertas y errores). En un entorno productivo de alta sensibilidad se migraría a cookies `HttpOnly`, `Secure` y `SameSite`.

---

## 🏗️ Arquitectura del Backend

```
com.quipux.playlist/
├── PlaylistApiApplication.java    # Main
├── DataInitializer.java           # Carga datos iniciales
├── controller/
│   ├── ListaController.java       # GET/POST/DELETE /lists
│   └── AuthController.java        # POST /api/auth/login|register
├── service/
│   ├── ListaService.java          # Lógica de negocio
│   └── AuthService.java           # Autenticación
├── model/
│   ├── Lista.java                 # Entidad JPA
│   ├── Cancion.java               # Entidad JPA
│   └── Usuario.java               # Entidad JPA
├── repository/
│   ├── ListaRepository.java       # JPA Repository
│   └── UsuarioRepository.java     # JPA Repository
├── dto/
│   ├── ListaDTO.java
│   ├── CancionDTO.java
│   ├── AuthRequestDTO.java
│   ├── AuthResponseDTO.java
│   └── RegisterRequestDTO.java
├── security/
│   ├── SecurityConfig.java        # Configuración Spring Security
│   ├── JwtTokenProvider.java      # Generación/validación JWT
│   ├── JwtAuthenticationFilter.java
│   ├── JwtAuthenticationEntryPoint.java
│   └── CustomUserDetailsService.java
└── exception/
    ├── GlobalExceptionHandler.java
    ├── ListaNotFoundException.java
    └── ListaAlreadyExistsException.java
```

---

## 📦 Stack Tecnológico

| Capa | Tecnología |
|------|-----------|
| Backend | Spring Boot 3.2, Spring Security, Spring Data JPA |
| Base de datos | H2 (in-memory, runtime) |
| Autenticación | JWT (jjwt 0.12.5) |
| Build tool | Maven 3.9 |
| Java | 17 (LTS) |
| Frontend | Vite 5 + TypeScript |
| Tests | JUnit 5, Mockito, MockMvc |

---

## 🤖 Autoría IA

Este proyecto fue desarrollado con asistencia de herramientas de IA (Antigravity / GitHub Copilot) bajo supervisión, criterio arquitectónico y revisión manual del candidato (**Oscar Alvarez Gómez**):

- **Asistido por IA (~35%):** estructura inicial de entidades/repositorios/DTOs, esqueleto de vistas frontend en Vite+TypeScript y tests unitarios base (`ListaServiceTest`, `ListaControllerTest`).
- **Criterio y corrección manual (~65%):**
  - Endurecimiento de seguridad (`H2ConsoleSecurityConfig` aislado a `@Profile("dev")`, eliminación de secreto JWT por defecto en `application.properties`, CORS con orígenes explícitos, `DataInitializer` restringido a `dev`/`test` sin contraseñas en logs).
  - Control de acceso por rol (`@PreAuthorize("hasRole('ADMIN')")` en `DELETE /lists/{listName}`) y manejo granular de errores HTTP en `GlobalExceptionHandler` (`401`, `403`, `400`, `404`, `405`, `500` sin filtrar stack/mensajes internos).
  - Validación de entrada (`@Valid` en registro), casos borde de tests (`ArgumentCaptor`, `403`, `Location`, `405`) y colección de Postman.

El registro detallado de prompts, decisiones aceptadas/rechazadas y reflexión crítica se encuentra en [`../Prueba con Ai/AI-LOG.md`](../Prueba%20con%20Ai/AI-LOG.md).

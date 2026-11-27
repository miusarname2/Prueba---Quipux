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

# Compilar y ejecutar (perfil dev activa H2 console)
mvn spring-boot:run -Dspring-boot.run.profiles=dev
# o con el wrapper:
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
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
| Método | URI | Código exitoso | Error |
|--------|-----|---------------|-------|
| `POST` | `/lists` | `201 Created` | `400` si nombre inválido |
| `GET` | `/lists` | `200 OK` | — |
| `GET` | `/lists/{listName}` | `200 OK` | `404` si no existe |
| `DELETE` | `/lists/{listName}` | `204 No Content` | `404` si no existe |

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

## 🧪 Pruebas Unitarias

```bash
cd playlist-api
mvn test
```

Cobertura:
- `ListaServiceTest` → 9 tests (lógica de negocio)
- `ListaControllerTest` → 10 tests (endpoints REST con MockMvc)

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

- Autenticación mediante **JWT Bearer Token**
- Todos los endpoints `/lists/**` requieren token válido
- Responde `401 Unauthorized` para peticiones sin autenticación
- Configuración CORS habilitada para desarrollo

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

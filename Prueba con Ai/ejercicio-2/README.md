# Ejercicio 2 — Tests generados por IA + análisis de cobertura

## Ubicación del test real (ejecutable)

```
Prueba Java/
└── playlist-api/
    └── src/test/java/com/quipux/playlist/
        └── ListaServiceEdgeCasesTest.java  ← test compilable y ejecutado con Maven
```

Este directorio contiene una **copia de referencia** del mismo archivo para documentación del módulo IA.

---

## Análisis de cobertura — Escenarios cubiertos por los tests originales (IA)

Los tests generados por IA en `ListaServiceTest.java` y `ListaControllerTest.java` cubren:

| Escenario | Cubierto |
|-----------|----------|
| POST /lists con datos válidos → 201 | ✅ |
| POST /lists con nombre vacío `""` → 400 (validación @NotBlank) | ✅ |
| POST /lists nombre duplicado → excepción | ✅ |
| GET /lists con datos → 200 + lista | ✅ |
| GET /lists vacío → lista vacía | ✅ |
| GET /lists/{name} existe → 200 | ✅ |
| GET /lists/{name} no existe → 404 | ✅ |
| DELETE /lists/{name} existe → 204 | ✅ |
| DELETE /lists/{name} no existe → 404 | ✅ |
| Sin autenticación → 401 | ✅ |

## Escenarios NO cubiertos identificados (análisis propio)

| Escenario faltante | Por qué importa |
|--------------------|----------------|
| **Nombre en blanco `"   "`** (no null) | null y blank son ramas distintas del código; el test de null no garantiza que isBlank() también esté validado |
| **Lista con N canciones (N > 1)** | El mapper puede tener bugs silenciosos con múltiples elementos que el test de 1 canción no detecta |
| Lista con 0 canciones | Verificar que `canciones: []` no rompe el mapper |
| Nombre con caracteres especiales / espacios | URL encoding en el controlador puede fallar |
| Concurrencia: dos POSTs simultáneos con el mismo nombre | Race condition en `existsByNombre → save` |

---

## Los 2 tests implementados manualmente

### Test 1: `crearLista_conNombreBlanco_debeLanzarIllegalArgumentException`
- **Escenario:** nombre = `"   "` (solo espacios)
- **Por qué lo elegí:** es el caso borde más probable de llegar en un formulario web (usuario que solo pulsa espacio) y el más silenciosamente ignorado por la IA
- **Lo que verifica:** que `IllegalArgumentException` se lanza, y que `repository.save()` y `existsByNombre()` nunca se llaman

### Test 2: `crearLista_conMultiplesCanciones_debeMapearYPersistirTodas`
- **Escenario:** lista con 3 canciones distintas
- **Por qué lo elegí:** los mappers de listas son fuente clásica de bugs off-by-one; con 1 elemento no puedes detectar que el loop se corta en el elemento 2
- **Lo que verifica (doble validación):**
  1. **Mapper de entrada (ArgumentCaptor):** usa `@Captor ArgumentCaptor<Lista>` sobre `save()` para capturar la entidad que LLEGA al repositorio y verificar que contiene las 3 canciones correctamente mapeadas desde los DTOs. Sin esto, solo se verificaría el mock pre-armado (mapper de salida), lo cual no detecta bugs en la conversión DTO→Entity.
  2. **Mapper de salida:** verifica que el DTO retornado tiene las 3 canciones con títulos y artistas correctos en orden

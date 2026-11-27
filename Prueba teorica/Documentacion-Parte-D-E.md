# Prueba Teórica Java – Staff III

Oscar Mauricio Álvarez · 27/11/2026

## Parte D – SQL

El modelo es sencillo: una persona pertenece a una ciudad y a un país.

```mermaid
erDiagram
    PAIS ||--o{ PERSONA : tiene
    CIUDAD ||--o{ PERSONA : tiene

    PERSONA {
        int id_persona PK
        string nombre
        string email
        int id_ciudad FK
        int id_pais FK
    }
    CIUDAD {
        int id_ciudad PK
        string nombre_ciudad
    }
    PAIS {
        int id_pais PK
        string nombre_pais
    }
```

### 13. Personas con su ciudad y país

Hay que cruzar `persona` con las otras dos tablas por sus llaves foráneas:

```sql
SELECT p.nombre, p.email, c.nombre_ciudad, pa.nombre_pais
FROM persona p
JOIN ciudad c ON c.id_ciudad = p.id_ciudad
JOIN pais pa ON pa.id_pais = p.id_pais;
```

### 14. Países sin personas

Con un `LEFT JOIN` desde `pais`, los países que no tienen coincidencia quedan con `NULL` en las columnas de `persona`, y esos son los que filtro:

```sql
SELECT pa.id_pais, pa.nombre_pais
FROM pais pa
LEFT JOIN persona p ON p.id_pais = pa.id_pais
WHERE p.id_persona IS NULL;
```

Con `NOT EXISTS` se llega al mismo resultado:

```sql
SELECT pa.id_pais, pa.nombre_pais
FROM pais pa
WHERE NOT EXISTS (
    SELECT 1 FROM persona p WHERE p.id_pais = pa.id_pais
);
```

### 15. Cantidad de personas por país

Uso `LEFT JOIN` para que también aparezcan los países con cero personas, y cuento sobre `p.id_persona` (con `COUNT(*)` esos países saldrían con 1).

```sql
SELECT pa.nombre_pais, COUNT(p.id_persona) AS cantidad_personas
FROM pais pa
LEFT JOIN persona p ON p.id_pais = pa.id_pais
GROUP BY pa.id_pais, pa.nombre_pais
ORDER BY cantidad_personas DESC;
```

## Parte E – Diseño: sistema de biblioteca

### Clases

Planteé tres clases del dominio: `Libro`, `Usuario` y `Biblioteca`, esta última como la que coordina el préstamo y la devolución. Además, una excepción propia para el caso de un libro que ya está prestado.

```mermaid
classDiagram
    class Libro {
        -String isbn
        -String titulo
        -String autor
        -boolean prestado
        +estaDisponible() boolean
        ~marcarPrestado() void
        ~marcarDevuelto() void
    }

    class Usuario {
        -String nombre
        -List~Libro~ librosPrestados
        +getLibrosPrestados() List~Libro~
        ~agregarPrestamo(Libro) void
        ~quitarPrestamo(Libro) void
    }

    class Biblioteca {
        +prestar(Libro, Usuario) void
        +devolver(Libro, Usuario) void
    }

    class LibroNoDisponibleException

    Usuario "1" o-- "0..*" Libro : tiene prestados
    Biblioteca ..> Libro
    Biblioteca ..> Usuario
    Libro ..> LibroNoDisponibleException : lanza
```

### Código

```java
public class Libro {
    private final String isbn;
    private final String titulo;
    private final String autor;
    private boolean prestado;

    public Libro(String isbn, String titulo, String autor) {
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
    }

    public String getIsbn()   { return isbn; }
    public String getTitulo() { return titulo; }
    public String getAutor()  { return autor; }

    public boolean estaDisponible() { return !prestado; }

    void marcarPrestado() {
        if (prestado) {
            throw new LibroNoDisponibleException(isbn);
        }
        prestado = true;
    }

    void marcarDevuelto() {
        prestado = false;
    }
}
```

```java
public class Usuario {
    private final String nombre;
    private final List<Libro> librosPrestados = new ArrayList<>();

    public Usuario(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() { return nombre; }

    public List<Libro> getLibrosPrestados() {
        return Collections.unmodifiableList(librosPrestados);
    }

    void agregarPrestamo(Libro libro) { librosPrestados.add(libro); }
    void quitarPrestamo(Libro libro)  { librosPrestados.remove(libro); }
}
```

```java
public class LibroNoDisponibleException extends RuntimeException {
    public LibroNoDisponibleException(String isbn) {
        super("El libro con ISBN " + isbn + " ya está prestado");
    }
}
```

```java
public class Biblioteca {

    public void prestar(Libro libro, Usuario usuario) {
        libro.marcarPrestado();
        usuario.agregarPrestamo(libro);
    }

    public void devolver(Libro libro, Usuario usuario) {
        if (!usuario.getLibrosPrestados().contains(libro)) {
            throw new IllegalStateException("El usuario no tiene este libro prestado");
        }
        libro.marcarDevuelto();
        usuario.quitarPrestamo(libro);
    }
}
```

### Cómo funciona el préstamo

```mermaid
sequenceDiagram
    participant C as Cliente
    participant B as Biblioteca
    participant L as Libro
    participant U as Usuario

    C->>B: prestar(libro, usuario)
    B->>L: marcarPrestado()
    alt ya estaba prestado
        L-->>B: LibroNoDisponibleException
        B-->>C: error
    else disponible
        L-->>B: ok
        B->>U: agregarPrestamo(libro)
        B-->>C: ok
    end
```

### Dónde va la validación

La regla de "no se puede prestar un libro ya prestado" la puse dentro de `Libro.marcarPrestado()`. El estado `prestado` es del libro, así que es él quien debe decidir si puede cambiar o no. De esa forma la validación queda en un solo sitio y no depende de que quien lo use se acuerde de comprobarla antes. `Biblioteca` solo coordina: le pide al libro que se marque como prestado y, si todo sale bien, lo agrega a la lista del usuario.

Si esto corriera con varios hilos o varias instancias de la aplicación, haría falta además un control de concurrencia, por ejemplo `@Version` en JPA o una restricción en la base de datos, porque dos préstamos simultáneos podrían pasar la validación a la vez.

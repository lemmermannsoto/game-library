# GameLibrary — Gestión y Tasación de Videojuegos (EFT DSY1102)

Evolución del proyecto de consola en Python (`legacy-python/`) hacia una aplicación de escritorio empresarial desarrollada en **Java 21**, **JavaFX 21**, **Maven** y **MySQL 8** bajo arquitectura **MVC + Repository + DAO**.

## Arquitectura del Sistema
* **`model/`**: Clase abstracta `Juego`, subclases `JuegoFisico` y `JuegoDigital`, interfaz `Valorable`, entidad relacionada `Jugador` (1:N) y excepción personalizada `ValidacionNegocioException`.
* **`repository/`**: `JuegoRepository` centraliza las reglas de negocio (`R1`) y expone métodos sobrecargados `buscar(...)` como único punto de acceso para los controladores.
* **`dao/` & `conexion/`**: `ConexionBD` y `JuegoDAOMySQL` implementan `JuegoDAO` con sentencias parametrizadas (`PreparedStatement`) y `try-with-resources`.
* **`controller/` & `view/`**: Vistas declarativas FXML (`main-view.fxml` y `formulario-view.fxml`) con hoja de estilos propia (`estilos.css`).

## Modelo Entidad-Relación Normalizado (3FN)

```mermaid
erDiagram
    JUGADOR ||--o{ JUEGO : posee
    TIPO_JUEGO ||--o{ JUEGO : clasifica

    JUGADOR {
        varchar(12) rut PK
        varchar(50) gamertag
        varchar(9) telefono
    }

    TIPO_JUEGO {
        int id_tipo PK
        varchar(30) descripcion UK
    }

    JUEGO {
        varchar(10) codigo PK
        int id_tipo FK
        varchar(12) rut_jugador FK
        varchar(100) titulo
        int anio_lanzamiento
        varchar(20) estado
        varchar(25) consola
        boolean edicion_coleccionista
        varchar(30) tienda
        int peso_gb
    }
```

## Ejecución
1. Importar `scripts/gamelibrary_mysql.sql` en MySQL 8 (`localhost:3306`, usuario `root`, clave vacía).
2. Ejecutar `cl.duoc.gamelibrary.Launcher` (o `mvn javafx:run`).

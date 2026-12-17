# Modelo Entidad-Relación (MER) — Video Club CineVerde (3FN)

```mermaid
erDiagram
    TIPO_CONTENIDO ||--o{ CONTENIDO : "clasifica (1:N)"
    CONTENIDO ||--o| PELICULA : "es una"
    CONTENIDO ||--o| SERIE : "es una"

    TIPO_CONTENIDO {
        SMALLINT id_tipo PK
        VARCHAR(20) nombre UK
    }

    CONTENIDO {
        INT id PK
        VARCHAR(100) titulo
        SMALLINT copias
        DECIMAL(6_2) duracion
        SMALLINT id_tipo FK
    }

    PELICULA {
        INT id_contenido PK,FK
        VARCHAR(60) genero
        BOOLEAN estreno
        BOOLEAN en_promocion
    }

    SERIE {
        INT id_contenido PK,FK
        BOOLEAN pack_completo
    }
```

## Justificación de Normalización (3FN)
- **1FN:** Todos los atributos son atómicos y no existen grupos repetitivos.
- **2FN:** Todas las tablas poseen clave primaria simple (`id_tipo`, `id`, `id_contenido`), evitando dependencias parciales.
- **3FN:** El tipo de contenido está en la tabla catálogo `tipo_contenido` y los atributos específicos de cada subtipo se encuentran separados en `pelicula` y `serie`.

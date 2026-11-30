# Plano de referencia: gasolineras y surtidores

Este documento recoge el diseño acordado para la primera parte del modelo. Es únicamente una
referencia: **todavía no se han creado archivos `.java` ni `.sql`**.

## Alcance

Se contemplan tres tablas y tres clases de dominio: `gasolinera` / `Gasolinera`,
`surtidor` / `Surtidor` y `configuracion_facturacion` / `ConfiguracionFacturacion`.
`EstadoSurtidor` es un `enum` del modelo Java, no una tabla. No se incluyen tickets, líneas de
ticket, empleados, clientes, depósitos, mangueras ni repostajes.

La identidad técnica de cada fila es un entero autoincremental. Los códigos de gasolinera,
surtidor y configuración son referencias de negocio independientes de esas claves técnicas.

## Esquema SQL propuesto

```sql
CREATE TABLE gasolinera (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre_comercial VARCHAR(100) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    telefono VARCHAR(30),
    fecha_apertura DATE NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_gasolinera_codigo UNIQUE (codigo),
    CONSTRAINT chk_gasolinera_codigo_no_vacio CHECK (CHAR_LENGTH(TRIM(codigo)) > 0),
    CONSTRAINT chk_gasolinera_nombre_no_vacio CHECK (CHAR_LENGTH(TRIM(nombre_comercial)) > 0),
    CONSTRAINT chk_gasolinera_direccion_no_vacia CHECK (CHAR_LENGTH(TRIM(direccion)) > 0)
) ENGINE = InnoDB;

CREATE TABLE configuracion_facturacion (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo_configuracion VARCHAR(30) NOT NULL,
    gasolinera_id BIGINT UNSIGNED NOT NULL,
    serie_ticket VARCHAR(20) NOT NULL,
    siguiente_numero BIGINT UNSIGNED NOT NULL,
    texto_pie VARCHAR(255),
    PRIMARY KEY (id),
    CONSTRAINT uq_configuracion_codigo UNIQUE (codigo_configuracion),
    CONSTRAINT uq_configuracion_gasolinera UNIQUE (gasolinera_id),
    CONSTRAINT fk_configuracion_gasolinera
        FOREIGN KEY (gasolinera_id) REFERENCES gasolinera (id),
    CONSTRAINT chk_configuracion_siguiente_numero CHECK (siguiente_numero > 0),
    CONSTRAINT chk_configuracion_codigo_no_vacio
        CHECK (CHAR_LENGTH(TRIM(codigo_configuracion)) > 0),
    CONSTRAINT chk_configuracion_serie_no_vacia CHECK (CHAR_LENGTH(TRIM(serie_ticket)) > 0)
) ENGINE = InnoDB;

CREATE TABLE surtidor (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo_equipo VARCHAR(30) NOT NULL,
    numero_visible INT NOT NULL,
    tipo_combustible VARCHAR(40) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    gasolinera_id BIGINT UNSIGNED NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_surtidor_codigo_equipo UNIQUE (codigo_equipo),
    CONSTRAINT uq_surtidor_numero_gasolinera
        UNIQUE (gasolinera_id, numero_visible),
    CONSTRAINT fk_surtidor_gasolinera
        FOREIGN KEY (gasolinera_id) REFERENCES gasolinera (id),
    CONSTRAINT chk_surtidor_numero_positivo CHECK (numero_visible > 0),
    CONSTRAINT chk_surtidor_codigo_no_vacio CHECK (CHAR_LENGTH(TRIM(codigo_equipo)) > 0),
    CONSTRAINT chk_surtidor_combustible_no_vacio
        CHECK (CHAR_LENGTH(TRIM(tipo_combustible)) > 0),
    CONSTRAINT chk_surtidor_estado
        CHECK (estado IN ('EN_SERVICIO', 'AVERIADO'))
) ENGINE = InnoDB;
```

`CHECK` se aplica en MySQL 8.0.16 y posteriores. Los campos identificadores y obligatorios no
deben contener cadenas vacías; esa validación de contenido se hará al construir/validar el modelo.

## Diseño de las clases

### `Gasolinera`

Representa una estación y es el agregado que contiene su configuración de facturación y sus
surtidores.

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | Clave técnica generada por la persistencia; puede no estar asignada antes del alta. |
| `codigo` | `String` | Obligatorio, no vacío y único en la empresa. |
| `nombreComercial` | `String` | Obligatorio. |
| `direccion` | `String` | Obligatoria y no vacía. |
| `telefono` | `String` | Opcional. |
| `fechaApertura` | `LocalDate` | Obligatoria. |
| `configuracionFacturacion` | `ConfiguracionFacturacion` | Obligatoria; exactamente una por estación registrada. |
| `surtidores` | `List<Surtidor>` | La estación debe tener al menos uno al completar el alta. |

El alta completa de la estación incluye su configuración y al menos un surtidor. La lista se
mantiene sin exponer una referencia mutable directa; añadir surtidores valida sus datos y no se
permite dejar la estación sin ninguno.

### `Surtidor`

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | Clave técnica generada por la persistencia; puede no estar asignada antes del alta. |
| `codigoEquipo` | `String` | Obligatorio, no vacío y único en toda la empresa. |
| `numeroVisible` | `int` | Positivo y único dentro de la gasolinera, pero repetible en otras estaciones. |
| `tipoCombustible` | `String` | Obligatorio y no vacío. |
| `estado` | `EstadoSurtidor` | Obligatorio; nunca se representa con `null`. |

La pertenencia se expresa mediante la colección de la `Gasolinera`; no se duplica una referencia
de vuelta a la estación en el objeto `Surtidor`. Cambiar el estado a `AVERIADO` conserva el
surtidor en esa colección.

### `ConfiguracionFacturacion`

Es una clase diferenciada de `Gasolinera` y de cualquier información fiscal de la empresa.

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | Clave técnica generada por la persistencia; puede no estar asignada antes del alta. |
| `codigoConfiguracion` | `String` | Obligatorio, no vacío y único. |
| `serieTicket` | `String` | Obligatoria y no vacía. |
| `siguienteNumero` | `long` | Positivo; identifica el siguiente número disponible para emitir. |
| `textoPie` | `String` | Opcional. |

### `EstadoSurtidor`

```java
public enum EstadoSurtidor {
    EN_SERVICIO,
    AVERIADO
}
```

## Relaciones y reglas de integridad

- Cada surtidor pertenece a una única gasolinera. `gasolinera_id` es obligatorio.
- El código de equipo del surtidor es único globalmente. El número visible se restringe con la
  combinación `(gasolinera_id, numero_visible)`.
- Cada configuración pertenece a una única gasolinera. La restricción `UNIQUE (gasolinera_id)`
  impide asignar más de una configuración a la misma estación.
- La tabla de configuración no puede existir sin una gasolinera, pero una clave foránea ordinaria
  no obliga a que toda gasolinera tenga ya una configuración. La aplicación tratará el alta
  gasolinera-configuración como una operación indivisible y no considerará registrada una estación
  hasta que ambas estén guardadas.
- Las restricciones de fila y claves foráneas tampoco garantizan que una estación conserve al
  menos un surtidor. El alta y la retirada del último surtidor requieren validación de la operación;
  una avería solo cambia el estado y no equivale a retirarlo.
- No se definen eliminaciones en cascada: no se deben borrar estaciones, surtidores o configuración
  de forma que se pierdan accidentalmente sus relaciones.

## Representación en JSON y CSV

Los traductores serán componentes separados del modelo; las clases de dominio no leerán archivos ni
contendrán código JDBC.

- En JSON, `Gasolinera` puede contener `configuracionFacturacion` y una lista `surtidores`.
- En CSV, se usarán registros separados para gasolineras, configuraciones y surtidores. Los dos
  últimos identificarán su estación mediante `codigo` de gasolinera. El traductor resolverá esa
  referencia al reconstruir el agregado.
- `id` es opcional al importar datos aún no persistidos; no se inventará ni se usará como código
  de negocio. Las fechas se serializarán como ISO-8601 (`yyyy-MM-dd`) y el estado mediante los
  nombres `EN_SERVICIO` o `AVERIADO`.

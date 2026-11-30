# Plano de referencia: gasolinera y organización del trabajo

Este documento recoge el diseño de referencia del modelo. Es únicamente una propuesta:
**todavía no se han creado archivos `.java` ni `.sql`**.

## Alcance

La primera parte contempla tres tablas y tres clases de dominio: `gasolinera` / `Gasolinera`,
`surtidor` / `Surtidor` y `configuracion_facturacion` / `ConfiguracionFacturacion`.
`EstadoSurtidor` es un `enum` del modelo Java, no una tabla. No se incluyen tickets, líneas de
ticket, clientes, depósitos, mangueras ni repostajes. La sección de ampliación al final incorpora
el modelo propuesto para empleados, funciones, su historial de asignaciones y las condiciones
específicas de cada función.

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

## Ampliación: personal y organización del trabajo

Esta sección cubre únicamente «El personal y la organización del trabajo» del enunciado. Las
tablas descritas son una propuesta de esquema MySQL, no un script ejecutable. Todas las tablas
tienen una clave primaria técnica propia `BIGINT UNSIGNED AUTO_INCREMENT`; las claves de negocio
se mantienen separadas. Las clases Java son clases de dominio sin JDBC ni lógica de persistencia.

### Tablas SQL propuestas

#### `empleado`

Identifica a la persona de forma estable. Un cambio de estación, de supervisor o de funciones no
crea otro empleado.

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK |
| `numero_interno` | `VARCHAR(30)` | No | Único; NIE interno de la empresa; no vacío |
| `documento_identidad` | `VARCHAR(30)` | No | Único; no vacío |
| `nombre` | `VARCHAR(100)` | No | No vacío |
| `telefono` | `VARCHAR(30)` | Sí | — |
| `correo` | `VARCHAR(254)` | Sí | — |
| `fecha_incorporacion` | `DATE` | No | — |
| `gasolinera_id` | `BIGINT UNSIGNED` | No | FK a `gasolinera(id)` |
| `supervisor_id` | `BIGINT UNSIGNED` | Sí | FK a `empleado(id)`; `CHECK (supervisor_id IS NULL OR supervisor_id <> id)` |

`id` es la PK; `numero_interno` y `documento_identidad` tienen restricciones `UNIQUE` independientes.
La referencia `gasolinera_id` expresa la adscripción actual: cada empleado tiene una estación y una
estación puede tener varios empleados. `supervisor_id` permite cero o un supervisor. No se propone
historial de adscripciones ni de supervisión, pues el enunciado solicita conservar solo la
supervisión actual; los cambios de estación actualizan esta FK y no la identidad del empleado.

#### `funcion`

Catálogo extensible de funciones; se evita un `ENUM` o una clase fija por cada combinación de
funciones.

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK |
| `codigo` | `VARCHAR(40)` | No | Único; no vacío |
| `nombre` | `VARCHAR(100)` | No | No vacío |

Los códigos iniciales propuestos son `CAJERO`, `EXPENDEDOR`, `RESPONSABLE_TIENDA` y
`JEFE_ESTACION`. El catálogo puede ampliarse sin alterar el esquema común de asignaciones.

#### `asignacion_funcion`

Cada fila representa un periodo de una función concreta para un empleado, con las condiciones
propias almacenadas en su tabla de detalle correspondiente.

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK |
| `empleado_id` | `BIGINT UNSIGNED` | No | FK a `empleado(id)` |
| `funcion_id` | `BIGINT UNSIGNED` | No | FK a `funcion(id)` |
| `fecha_inicio` | `DATE` | No | — |
| `fecha_fin` | `DATE` | Sí | `NULL` significa que sigue vigente; `CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio)` |

No se añade una restricción `UNIQUE` simple sobre empleado y función: la misma persona puede
recuperar la función en otro periodo. La fecha final debe ser igual o posterior a la inicial.
Un empleado sin función se representa sencillamente sin filas vigentes —o sin filas en absoluto—
en esta tabla; no se crea una función de becario ni una asignación vacía.

#### Tablas de condiciones

Cada tabla de condiciones tiene su **propia PK autoincremental**. `asignacion_id` es además
`NOT NULL`, `UNIQUE` y FK a `asignacion_funcion(id)`, de modo que cada asignación admite como máximo
un detalle de ese tipo y un detalle no puede existir sin asignación.

| Tabla | Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|---|
| `condiciones_cajero` | `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK |
|  | `asignacion_id` | `BIGINT UNSIGNED` | No | Único; FK a `asignacion_funcion(id)` |
|  | `limite_devolucion` | `DECIMAL(12,2)` | No | `CHECK (limite_devolucion >= 0)` |
| `condiciones_expendedor` | `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK |
|  | `asignacion_id` | `BIGINT UNSIGNED` | No | Único; FK a `asignacion_funcion(id)` |
|  | `numero_acreditacion` | `VARCHAR(50)` | No | No vacío |
|  | `fecha_caducidad` | `DATE` | No | — |
| `condiciones_responsable_tienda` | `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK |
|  | `asignacion_id` | `BIGINT UNSIGNED` | No | Único; FK a `asignacion_funcion(id)` |
|  | `presupuesto_autorizado` | `DECIMAL(14,2)` | No | `CHECK (presupuesto_autorizado >= 0)` |
| `condiciones_jefe_estacion` | `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK |
|  | `asignacion_id` | `BIGINT UNSIGNED` | No | Único; FK a `asignacion_funcion(id)` |
|  | `nivel_autorizacion` | `INT UNSIGNED` | No | Rango por definir |

Los importes son decimales para evitar errores de precisión monetaria. La incorporación de una
función futura requerirá su propio tipo de condiciones y una tabla de detalle con esta misma
estructura de PK y FK única; no requiere subclases por cada combinación de roles.

### Clases y estructuras Java propuestas

#### `Empleado`

Clase común para todos los empleados; no se crean subclases `Cajero`, `Expendedor`,
`ResponsableTienda` ni `JefeEstacion`.

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | Clave técnica; puede no estar asignada antes de persistir |
| `numeroInterno` | `String` | Obligatorio y único |
| `documentoIdentidad` | `String` | Obligatorio y único |
| `nombre` | `String` | Obligatorio |
| `telefono` | `String` | Opcional |
| `correo` | `String` | Opcional |
| `fechaIncorporacion` | `LocalDate` | Obligatoria; se conserva aunque cambien estación o funciones |
| `gasolinera` | `Gasolinera` | Estación actual, obligatoria |
| `supervisor` | `Empleado` | Opcional; no puede ser el propio empleado |
| `asignaciones` | `List<AsignacionFuncion>` | Puede estar vacía; representa el historial y lo vigente |

#### `Funcion` y `AsignacionFuncion`

`Funcion` contiene `id: Long`, `codigo: String` y `nombre: String`. `AsignacionFuncion` contiene
`id: Long`, `empleado: Empleado`, `funcion: Funcion`, `fechaInicio: LocalDate`,
`fechaFin: LocalDate` nullable y `condiciones: CondicionesFuncion`. Cada nueva asignación registra
un periodo y sus condiciones; al retirar una función se cierra el periodo, y al recuperarla se crea
una asignación nueva. El historial anterior no se sobrescribe.

#### Condiciones de función

Se propone una interfaz o tipo común `CondicionesFuncion` y clases de valor específicas:

| Clase | Atributos Java |
|---|---|
| `CondicionesCajero` | `limiteDevolucion: BigDecimal` |
| `CondicionesExpendedor` | `numeroAcreditacion: String`, `fechaCaducidad: LocalDate` |
| `CondicionesResponsableTienda` | `presupuestoAutorizado: BigDecimal` |
| `CondicionesJefeEstacion` | `nivelAutorizacion: int` |

El tipo concreto debe corresponder al código de `Funcion` de la asignación. Estas clases contienen
solo datos y validación de dominio; no acceden a la base de datos.

### Integridad y reglas pendientes

Las claves primarias, unicidades y claves foráneas se pueden garantizar directamente en SQL. Las
siguientes reglas requieren validación de dominio y/o una operación transaccional:

- **No solapamiento:** para el mismo empleado y la misma función no puede haber periodos que se
  solapen; sí se permiten funciones distintas simultáneas. Una restricción `UNIQUE` convencional
  no resuelve solapamientos de rangos, por lo que la operación debe comprobar los periodos
  existentes y controlar actualizaciones concurrentes. Si las fechas son inclusivas, dos periodos
  se solapan cuando sus intervalos se intersectan; un fin `NULL` se trata como abierto.
- **Coherencia de condiciones:** cada asignación debe tener exactamente el detalle correspondiente
  a su función y ningún detalle de otra. Las cuatro FK únicas aseguran como máximo una fila de cada
  tabla para una asignación, pero no pueden garantizar por sí solas que exista exactamente la tabla
  correcta. La operación de alta debe guardar asignación y detalle juntos en una transacción; la
  correspondencia entre código y tabla se valida en la aplicación o con mecanismos adicionales de
  base de datos.
- **Historial:** no se deben actualizar las condiciones de una asignación pasada para reflejar una
  nueva etapa. El cambio cierra la fila vigente y crea otra en una misma transacción. La ausencia
  temporal de funciones no necesita fila especial.
- **Supervisión:** una FK y la regla `supervisor_id <> id` evitan referencias inexistentes y
  supervisión directa de sí mismo, pero no ciclos indirectos. Antes de asignar o cambiar supervisor
  se debe recorrer la cadena para asegurar que el empleado no dependa de alguien que está bajo su
  supervisión. Debe protegerse también frente a cambios concurrentes.
- **Datos y rangos:** normalizar identificadores antes de comprobar unicidad; validar cadenas no
  vacías, importes no negativos, fechas de vigencia y el rango permitido de `nivel_autorizacion`.
  El enunciado no concreta formato del documento, rangos, si la caducidad debe seguir vigente al
  asignar la función ni las reglas de límites monetarios; quedan por acordar.
- **Borrado:** no usar eliminaciones en cascada que destruyan el historial de asignaciones o las
  identidades de supervisor/supervisado. Debe definirse una política de baja lógica o de rechazo
  cuando existan referencias.

La estación actual del empleado no debe usarse para reconstruir dónde ocurrió una operación
histórica: las ventas u operaciones deben conservar su propia referencia a estación. El enunciado
no exige historial de cambios de estación ni de supervisores, por lo que no se incluyen tablas
históricas para esas relaciones en esta propuesta.

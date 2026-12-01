# Plano de referencia: gasolinera y organización del trabajo

Este documento recoge el diseño textual de referencia del modelo, sin diagrama entidad-relación.
El modelo Java de dominio está implementado en `Gasolinera 2.0/Gasolinera/src/dominio`; los scripts
ejecutables del esquema, trigger, datos y comprobaciones están en `sql/` y se deben ejecutar en el
orden indicado en sus comentarios.

## Alcance

El núcleo inicial contempla `gasolinera` / `Gasolinera`, `surtidor` / `Surtidor` y
`configuracion_facturacion` / `ConfiguracionFacturacion`. `EstadoSurtidor` es un `enum` del modelo
Java, no una tabla. Las secciones de ampliación desarrollan clientes y tarjetas, productos y
proveedores, campañas e inscripciones, ventas, pagos, devoluciones, empleados, funciones,
incidencias y el historial de precios. Los depósitos, mangueras y repostajes siguen fuera del nuevo
modelo de datos; la información y funcionalidad previa de repostajes se conserva.

La identidad técnica de cada fila es un entero autoincremental. Los códigos de gasolinera,
surtidor y configuración son referencias de negocio independientes de esas claves técnicas.

### Convenciones comunes del esquema

Todas las tablas, incluidas las asociaciones, líneas e historiales, tienen una única clave primaria
entera `BIGINT UNSIGNED AUTO_INCREMENT`; `id` lo genera MySQL y no es una referencia de negocio.
Los códigos, números y referencias comerciales se conservan en columnas independientes y sus
restricciones `UNIQUE` se indican en la tabla correspondiente. Las claves técnicas se consideran
inmutables: no se reutilizan ni se cambian para representar un cambio de negocio.

Salvo `id`, que genera su valor automáticamente, el esquema no define valores predeterminados.
`fecha_hora` del historial de precios la completa el trigger cuando este inserta la fila; una
inserción manual en esa tabla tendría que informar la fecha. Por tanto, las columnas `NOT NULL`
deben recibir un valor en el alta; una columna nullable omitida queda en `NULL`. No se presupone
que MySQL invente estados, fechas, códigos, cantidades ni importes. Cualquier valor inicial que la
aplicación decida usar debe enviarse explícitamente y respetar las restricciones documentadas.

Las claves foráneas usan el comportamiento restrictivo de InnoDB (`RESTRICT`/`NO ACTION`) tanto al
eliminar como al modificar la clave referenciada; no se propone `ON DELETE CASCADE` ni
`ON UPDATE CASCADE`. En consecuencia, una fila padre no se puede borrar ni cambiar de `id` mientras
haya filas que la referencien. Las relaciones se modifican mediante las operaciones de negocio
descritas, sin borrar automáticamente datos históricos o asociados. Estas restricciones no obligan
a que un padre tenga filas hijas: las reglas de mínimo de hijos se deben comprobar como parte de
las transacciones indicadas más adelante. Modificar otros atributos del padre no cambia sus
referencias automáticamente; si el atributo participa en una regla entre filas, la operación debe
volver a validar esa regla. Los `CHECK` citados requieren MySQL 8.0.16 o posterior.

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

#### `incidencia_trabajo`

Cada fila representa una incidencia de trabajo registrada en una estación. La referencia de negocio
es única en toda la empresa e independiente de la PK. La persona responsable actual es opcional: una
incidencia puede estar sin asignar o tener exactamente un empleado responsable; un empleado puede
ser responsable actual de varias incidencias. No se conserva el historial de cambios de responsable
en esta fase.

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK técnica propia |
| `referencia` | `VARCHAR(50)` | No | Única en toda la empresa; no vacía |
| `gasolinera_id` | `BIGINT UNSIGNED` | No | FK a `gasolinera(id)` |
| `descripcion` | `TEXT` | No | No vacía |
| `fecha_hora_apertura` | `DATETIME(6)` | No | Fecha y hora de apertura |
| `estado` | `VARCHAR(20)` | No | `ABIERTA`, `EN_CURSO`, `RESUELTA` o `CERRADA` |
| `empleado_responsable_id` | `BIGINT UNSIGNED` | Sí | FK a `empleado(id)`; responsable actual, si lo hay |

Restricciones SQL propuestas:

```sql
PRIMARY KEY (id),
CONSTRAINT uq_incidencia_trabajo_referencia UNIQUE (referencia),
CONSTRAINT fk_incidencia_trabajo_gasolinera
    FOREIGN KEY (gasolinera_id) REFERENCES gasolinera (id),
CONSTRAINT fk_incidencia_trabajo_responsable
    FOREIGN KEY (empleado_responsable_id) REFERENCES empleado (id),
CONSTRAINT chk_incidencia_trabajo_referencia_no_vacia
    CHECK (CHAR_LENGTH(TRIM(referencia)) > 0),
CONSTRAINT chk_incidencia_trabajo_descripcion_no_vacia
    CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
CONSTRAINT chk_incidencia_trabajo_estado
    CHECK (estado IN ('ABIERTA', 'EN_CURSO', 'RESUELTA', 'CERRADA'))
```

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
| `incidenciasAsignadas` | `List<IncidenciaTrabajo>` | Puede estar vacía; incidencias de las que es responsable actual |

La colección de incidencias del empleado refleja únicamente la asignación vigente; no es una
asignación de función ni una relación de supervisión.

#### `IncidenciaTrabajo` y `EstadoIncidencia`

Clase de dominio Java para una incidencia concreta; no contiene JDBC ni lógica de persistencia.

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | PK técnica autoincremental; puede no estar asignada antes del alta |
| `referencia` | `String` | Obligatoria, no vacía y única en toda la empresa |
| `gasolinera` | `Gasolinera` | Estación en la que se abre la incidencia; obligatoria |
| `descripcion` | `String` | Obligatoria y no vacía |
| `fechaHoraApertura` | `LocalDateTime` | Obligatoria |
| `estado` | `EstadoIncidencia` | Obligatorio; nunca se representa con `null` |
| `empleadoResponsable` | `Empleado` | Opcional; representa solo al responsable actual |

```java
public enum EstadoIncidencia {
    ABIERTA,
    EN_CURSO,
    RESUELTA,
    CERRADA
}
```

La incidencia no almacena al supervisor del empleado ni las funciones que tenga asignadas. Al
cambiar el responsable se sustituye `empleadoResponsable`; no se crea una asignación de función ni
se conserva un historial de responsables.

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
- **Incidencias — garantizado por SQL:** PK autoincremental propia, referencia de incidencia única
  en toda la empresa, existencia de la estación y del empleado cuando se informen, campos requeridos
  y valores permitidos para `estado`. `empleado_responsable_id` nullable permite abrir sin asignar;
  al no ser único, el mismo empleado puede ser responsable actual de varias incidencias. Una fila
  guarda como máximo un responsable actual.
- **Incidencias — validación/transacción posterior:** al abrir, establecer `estado = ABIERTA` y
  validar la referencia y descripción después de normalizar espacios. La restricción `UNIQUE` debe
  gestionar colisiones concurrentes de referencias. Validar que el empleado responsable esté
  actualmente adscrito a la misma estación que la incidencia, incluso al cambiar una adscripción o
  un responsable; una FK simple no comprueba esa relación entre filas. El cambio de responsable
  actualizará la referencia actual de forma atómica, sin historial en esta fase. También quedan para
  la aplicación las transiciones de estado permitidas y la política para cerrar, reasignar o eliminar
  incidencias; la FK impide referencias inexistentes, pero no define esas reglas.
- **Incidencias y personal:** `empleadoResponsable` / `empleado_responsable_id` es independiente de
  `supervisor` / `supervisor_id` y de `asignaciones` / `asignacion_funcion`; ninguna de esas
  relaciones se reutiliza para representar la responsabilidad de una incidencia.

La estación actual del empleado no debe usarse para reconstruir dónde ocurrió una operación
histórica: las ventas u operaciones deben conservar su propia referencia a estación. El enunciado
no exige historial de cambios de estación ni de supervisores, por lo que no se incluyen tablas
históricas para esas relaciones en esta propuesta.

## Ampliación: clientes y tarjetas de fidelización

Esta ampliación propone una tabla para todos los clientes conocidos, estén registrados o no, y
una tabla independiente para las tarjetas. Son definiciones de diseño, no un script ejecutable.
Cada tabla tiene su propia clave primaria técnica autoincremental; los códigos de cliente y los
números de tarjeta son referencias de negocio, no claves primarias. Las clases Java propuestas
son de dominio y no incluyen JDBC ni lógica de persistencia.

### Tablas SQL propuestas

#### `cliente`

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK |
| `codigo_cliente` | `VARCHAR(30)` | Sí | Único; requerido solo para clientes registrados |
| `registrado` | `BOOLEAN` | No | Indica si el cliente está registrado |
| `nombre` | `VARCHAR(100)` | No | No vacío |
| `apellidos` | `VARCHAR(150)` | No | No vacío |
| `telefono` | `VARCHAR(30)` | Sí | Opcional |
| `correo` | `VARCHAR(254)` | Sí | Opcional |
| `lugar_residencia` | `VARCHAR(150)` | Sí | Opcional |

Restricciones propuestas:

```sql
PRIMARY KEY (id),
CONSTRAINT uq_cliente_codigo UNIQUE (codigo_cliente),
CONSTRAINT chk_cliente_registro_codigo CHECK (
    (registrado = TRUE AND codigo_cliente IS NOT NULL
        AND CHAR_LENGTH(TRIM(codigo_cliente)) > 0)
    OR (registrado = FALSE AND codigo_cliente IS NULL)
),
CONSTRAINT chk_cliente_nombre_no_vacio CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
CONSTRAINT chk_cliente_apellidos_no_vacios CHECK (CHAR_LENGTH(TRIM(apellidos)) > 0)
```

`UNIQUE` permite varios valores `NULL`, por lo que los clientes no registrados pueden carecer de
código sin colisionar. El código se asigna al registrar al cliente y es único entre los que sí lo
tienen. `id`, y no `codigo_cliente`, identifica la fila en las relaciones.

#### `tarjeta_fidelizacion`

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK |
| `numero_tarjeta` | `VARCHAR(30)` | No | Único; no vacío; referencia de negocio |
| `fecha_emision` | `DATE` | No | — |
| `cliente_id` | `BIGINT UNSIGNED` | Sí | FK a `cliente(id)`; único cuando no es `NULL` |
| `fecha_asignacion` | `DATE` | Sí | Nula mientras la tarjeta no esté asignada |

Restricciones propuestas:

```sql
PRIMARY KEY (id),
CONSTRAINT uq_tarjeta_numero UNIQUE (numero_tarjeta),
CONSTRAINT uq_tarjeta_cliente UNIQUE (cliente_id),
CONSTRAINT fk_tarjeta_cliente
    FOREIGN KEY (cliente_id) REFERENCES cliente (id),
CONSTRAINT chk_tarjeta_numero_no_vacio
    CHECK (CHAR_LENGTH(TRIM(numero_tarjeta)) > 0),
CONSTRAINT chk_tarjeta_asignacion CHECK (
    (cliente_id IS NULL AND fecha_asignacion IS NULL)
    OR (cliente_id IS NOT NULL AND fecha_asignacion IS NOT NULL)
),
CONSTRAINT chk_tarjeta_fechas CHECK (
    fecha_asignacion IS NULL OR fecha_asignacion >= fecha_emision
)
```

La FK nullable deja registrar tarjetas aún no asignadas. `UNIQUE (cliente_id)` impide asignar más
de una tarjeta al mismo cliente, y cada fila de tarjeta tiene una sola columna `cliente_id`, así
que no puede estar compartida. Los valores `NULL` repetidos permiten varias tarjetas sin asignar.
Un cliente puede no tener ninguna tarjeta. La relación puede asignarse a un cliente registrado o
no registrado.

### Clases de dominio Java propuestas

#### `Cliente`

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | Clave primaria técnica; puede no estar asignada antes de persistir |
| `codigoCliente` | `String` | Obligatorio y único si está registrado; nulo si no lo está |
| `registrado` | `boolean` | Estado de registro |
| `nombre` | `String` | Obligatorio y no vacío |
| `apellidos` | `String` | Obligatorios y no vacíos |
| `telefono` | `String` | Opcional |
| `correo` | `String` | Opcional |
| `lugarResidencia` | `String` | Opcional |
| `tarjetaFidelizacion` | `TarjetaFidelizacion` | Opcional; como máximo una |

#### `TarjetaFidelizacion`

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | Clave primaria técnica; puede no estar asignada antes de persistir |
| `numeroTarjeta` | `String` | Obligatorio, no vacío y único; no es la PK |
| `fechaEmision` | `LocalDate` | Obligatoria |
| `cliente` | `Cliente` | Opcional; si se asigna, el cliente solo puede tener esta tarjeta |
| `fechaAsignacion` | `LocalDate` | Nula si no está asignada; obligatoria si tiene cliente |

Las clases pueden exponer métodos de dominio para registrar un cliente y asignar o retirar una
tarjeta. Esos métodos no realizan persistencia: deben mantener coherentes las referencias de
ambos objetos y validar las reglas locales. No se deben incluir conexiones, consultas ni código
JDBC en estas clases.

### Reglas cubiertas por SQL y reglas de aplicación/transacción

**Cubiertas por las restricciones SQL propuestas:**

- PK autoincremental independiente en ambas tablas.
- Unicidad del código de cliente cuando está informado y del número de tarjeta.
- Coherencia entre `registrado` y `codigo_cliente`, y obligatoriedad de nombre y apellidos no
  vacíos (MySQL 8.0.16 o posterior para que se apliquen las restricciones `CHECK`).
- Existencia del cliente referenciado por una tarjeta asignada, como máximo una tarjeta por
  cliente y posibilidad de dejar varias tarjetas sin asignar.
- Coherencia entre la asignación y su fecha, y que la fecha de asignación no sea anterior a la de
  emisión.

**Pendientes de validación de dominio o de una operación transaccional:**

- Validar que nombres y apellidos tengan contenido tras normalizar espacios, y aplicar formatos,
  límites o normalización acordados a códigos, número de tarjeta, teléfono, correo y residencia.
  Los campos opcionales pueden omitirse; si se informan, su formato puede validarse en la
  aplicación.
- El cambio de estado de registro debe asignar un código único al registrar y retirarlo al dejar
  de estar registrado. SQL protege la unicidad y la coherencia final de cada fila, pero no genera
  el código ni coordina por sí solo el cambio con otras operaciones de negocio.
- Asignar o retirar tarjeta debe actualizar de forma atómica el vínculo y `fecha_asignacion`.
  Ante conflictos concurrentes al asignar la misma tarjeta o una segunda tarjeta al mismo cliente,
  se debe manejar el rechazo de la restricción SQL y comunicar el resultado; la aplicación no
  debe depender únicamente de una comprobación previa.
- El esquema conserva la fecha de la asignación actual, no el historial de asignaciones. Si se
  necesita auditar reasignaciones o conservar fechas pasadas, hará falta una tabla de historial
  separada en una ampliación posterior.
- No se definen eliminaciones en cascada. La política de baja de clientes y tarjetas debe evitar
  perder información o referencias necesarias.

## Ampliación: catálogo de productos de tienda

Se propone una tabla única `producto` para el catálogo de cada gasolinera y un modelo de dominio
polimórfico. El diseño es una propuesta para este documento: no se crean archivos `.java` ni
`.sql`, y las clases no contienen persistencia ni JDBC.

### Tabla SQL propuesta

#### `producto`

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK técnica |
| `gasolinera_id` | `BIGINT UNSIGNED` | No | FK a `gasolinera(id)` |
| `referencia_comercial` | `VARCHAR(50)` | No | Única dentro de la gasolinera; no vacía |
| `descripcion` | `VARCHAR(200)` | No | No vacía |
| `precio_venta` | `DECIMAL(12,2)` | No | Debe ser mayor que cero |
| `estado_comercializacion` | `VARCHAR(15)` | No | `ACTIVO` o `RETIRADO` |
| `modalidad` | `VARCHAR(12)` | No | `ENVASADO` o `A_GRANEL`; no se cambia para reutilizar el producto |
| `formato_envase` | `VARCHAR(60)` | Sí | Obligatorio solo para envasados |
| `precision_pesada` | `TINYINT UNSIGNED` | Sí | Decimales admitidos en kg; obligatorio solo a granel, de 0 a 6 |

Restricciones propuestas:

```sql
PRIMARY KEY (id),
CONSTRAINT uq_producto_gasolinera_referencia
    UNIQUE (gasolinera_id, referencia_comercial),
CONSTRAINT fk_producto_gasolinera
    FOREIGN KEY (gasolinera_id) REFERENCES gasolinera (id),
CONSTRAINT chk_producto_precio_positivo CHECK (precio_venta > 0),
CONSTRAINT chk_producto_estado
    CHECK (estado_comercializacion IN ('ACTIVO', 'RETIRADO')),
CONSTRAINT chk_producto_modalidad CHECK (
    (modalidad = 'ENVASADO'
        AND formato_envase IS NOT NULL
        AND CHAR_LENGTH(TRIM(formato_envase)) > 0
        AND precision_pesada IS NULL)
    OR
    (modalidad = 'A_GRANEL'
        AND formato_envase IS NULL
        AND precision_pesada BETWEEN 0 AND 6)
)
```

Además de sus restricciones de fila, cada producto debe mantener al menos un proveedor mediante
`acuerdo_suministro`; es una regla de existencia entre filas que se comprueba al confirmar la
transacción, no una columna ni un `CHECK` de esta tabla.

`DECIMAL(12,2)` representa el precio sin aproximaciones binarias y limita su escala almacenada a
dos decimales. La aplicación también debe rechazar precios no positivos o con más de dos decimales
significativos, en vez de redondear silenciosamente el precio recibido. El límite de seis decimales
para la pesada corresponde a la escala máxima elegida para las cantidades de este diseño.

La referencia comercial es única por gasolinera, por lo que distintas estaciones pueden tener la
misma referencia. La modalidad es parte de la identidad comercial: una bolsa preparada y la venta
a granel del mismo producto se registran como productos diferentes, con referencias comerciales
distintas. Una vez comercializado un producto, no se cambia su modalidad; si cambia la forma de
venta, se retira el registro anterior y se da de alta otro. Retirar un producto no lo elimina: su
`id` y sus datos siguen identificando las operaciones históricas. Las futuras líneas de ticket
deberán referenciar ese `id` sin borrado en cascada y conservar también el precio aplicado y el
importe de la operación, para que una actualización del precio vigente no altere ventas pasadas.

### Clases de dominio Java propuestas

#### `Producto` y modalidades de venta

`Producto` es la clase base abstracta del catálogo. `ProductoEnvasado` y `ProductoAGranel` son sus
especializaciones de dominio; no requieren tablas adicionales. Cada subtipo implementa el cálculo
de su venta, de modo que un ticket puede recorrer productos de distintas modalidades e invocar la
misma operación polimórfica, sin decidir la modalidad con condicionales repetidos.

| Clase | Atributo | Tipo Java | Regla |
|---|---|---|---|
| `Producto` | `id` | `Long` | Clave técnica; puede no estar asignada antes del alta |
| `Producto` | `gasolinera` | `Gasolinera` | Gasolinera propietaria del producto |
| `Producto` | `referenciaComercial` | `String` | Obligatoria, no vacía y única dentro de la gasolinera |
| `Producto` | `descripcion` | `String` | Obligatoria y no vacía |
| `Producto` | `precioVenta` | `BigDecimal` | Obligatorio, positivo y con máximo dos decimales |
| `Producto` | `estadoComercializacion` | `EstadoComercializacion` | `ACTIVO` o `RETIRADO`; retirarlo no elimina su identidad |
| `Producto` | `acuerdosSuministro` | `List<AcuerdoSuministro>` | Al menos uno al confirmar el alta; cada acuerdo tiene proveedor y condiciones |
| `ProductoEnvasado` | `formatoEnvase` | `String` | Obligatorio; describe el envase |
| `ProductoAGranel` | `precisionPesada` | `int` | Decimales admitidos en kg, de 0 a 6 |

La operación de dominio común recibe la cantidad como `BigDecimal`, valida que sea positiva y
calcula el importe; cada subtipo aplica sus reglas propias. Para `ProductoEnvasado`, la cantidad
debe ser un número entero de unidades. Para `ProductoAGranel`, se expresa en kilogramos y no puede
tener más decimales que la precisión admitida por ese producto. El importe se calcula como
`cantidad × precioVenta` y se redondea a dos decimales con el criterio común `HALF_UP`. Los precios,
las cantidades decimales y los importes usan `BigDecimal`, nunca `double` o `float`.

El importe calculado y el precio aplicado a una venta son valores monetarios `BigDecimal` con dos
decimales; en la base de datos se almacenarían como `DECIMAL(12,2)`. La cantidad de una línea se
almacenaría como `DECIMAL(12,6)` para admitir ambos casos; en Java se conserva como `BigDecimal`
para la operación polimórfica.

**Importante:** una columna SQL `DECIMAL` puede aceptar una cantidad como `1,5` aunque corresponda
a un producto envasado. La base de datos no deduce necesariamente la modalidad del producto al
validar esa cantidad. Java debe comprobar que la cantidad de un envasado sea entera y positiva;
para un producto a granel debe comprobar que sea positiva y respete la precisión de pesada
admitida. La misma validación de dominio se aplica antes de calcular o preparar el ticket.

## Ampliación: proveedores y acuerdos de suministro

El catálogo incluye únicamente proveedores con al menos un acuerdo de suministro. La relación
entre `proveedor` y `producto` es muchos-a-muchos y se representa mediante `acuerdo_suministro`,
que además conserva los datos propios del acuerdo vigente. No se conserva el historial completo de
cambios de condiciones. Cada tabla tiene su propia PK autoincremental; ni el código interno, ni la
identificación fiscal, ni las referencias usadas por un proveedor son claves primarias.

### Tablas SQL propuestas

#### `proveedor`

Identifica a una empresa proveedora con la que ya existe un acuerdo. No se almacenan contactos en
negociación sin suministro vigente.

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK técnica propia |
| `codigo_interno` | `VARCHAR(30)` | No | Único; referencia de negocio; no vacío |
| `identificacion_fiscal` | `VARCHAR(30)` | No | Única; no vacía; conservar como texto |
| `razon_social` | `VARCHAR(150)` | No | Obligatoria y no vacía |
| `telefono` | `VARCHAR(30)` | Sí | Opcional |
| `correo` | `VARCHAR(254)` | Sí | Opcional |
| `direccion` | `VARCHAR(255)` | Sí | Opcional |

Restricciones propuestas:

```sql
PRIMARY KEY (id),
CONSTRAINT uq_proveedor_codigo_interno UNIQUE (codigo_interno),
CONSTRAINT uq_proveedor_identificacion_fiscal UNIQUE (identificacion_fiscal),
CONSTRAINT chk_proveedor_codigo_no_vacio
    CHECK (CHAR_LENGTH(TRIM(codigo_interno)) > 0),
CONSTRAINT chk_proveedor_identificacion_no_vacia
    CHECK (CHAR_LENGTH(TRIM(identificacion_fiscal)) > 0),
CONSTRAINT chk_proveedor_razon_social_no_vacia
    CHECK (CHAR_LENGTH(TRIM(razon_social)) > 0)
```

La identificación fiscal se almacena como texto para conservar prefijos, letras y ceros iniciales.
La unicidad de estos identificadores se evalúa sobre el valor almacenado; la normalización de
espacios, mayúsculas u otros formatos debe hacerse antes del alta y de las comparaciones de negocio.
No se declara ningún dato de contacto obligatorio: la razón social y los identificadores sí lo son.

#### `acuerdo_suministro`

Cada fila asocia exactamente un proveedor y un producto y expresa las condiciones vigentes
conocidas para ese par. La PK de la asociación es propia; `UNIQUE (proveedor_id, producto_id)`
impide duplicar un acuerdo vigente del mismo par. El precio es el precio de compra acordado, no el
precio de venta del catálogo.

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK técnica propia |
| `proveedor_id` | `BIGINT UNSIGNED` | No | FK a `proveedor(id)` |
| `producto_id` | `BIGINT UNSIGNED` | No | FK a `producto(id)` |
| `referencia_proveedor` | `VARCHAR(60)` | No | Referencia que usa este proveedor; no vacía |
| `precio_compra` | `DECIMAL(12,2)` | No | Precio acordado, mayor que cero |
| `plazo_entrega_dias` | `SMALLINT UNSIGNED` | No | Plazo habitual en días; cero permite entrega el mismo día |

Restricciones propuestas:

```sql
PRIMARY KEY (id),
CONSTRAINT uq_acuerdo_suministro_par UNIQUE (proveedor_id, producto_id),
CONSTRAINT uq_acuerdo_suministro_referencia
    UNIQUE (proveedor_id, referencia_proveedor),
CONSTRAINT fk_acuerdo_suministro_proveedor
    FOREIGN KEY (proveedor_id) REFERENCES proveedor (id),
CONSTRAINT fk_acuerdo_suministro_producto
    FOREIGN KEY (producto_id) REFERENCES producto (id),
CONSTRAINT chk_acuerdo_referencia_no_vacia
    CHECK (CHAR_LENGTH(TRIM(referencia_proveedor)) > 0),
CONSTRAINT chk_acuerdo_precio_compra_positivo CHECK (precio_compra > 0),
CONSTRAINT chk_acuerdo_plazo_no_negativo CHECK (plazo_entrega_dias >= 0)
```

La referencia del proveedor es única dentro de ese proveedor, pero distintos proveedores pueden
usar la misma referencia. `precio_compra` no se deriva de `producto.precio_venta`: son importes
distintos y pueden cambiar independientemente. Al no haber historial de acuerdos, actualizar sus
condiciones reemplaza las vigentes; para auditar cambios habrá que añadir historial en otra fase.
No se define valor predeterminado para ninguna columna salvo la generación automática de `id`.

### Clases de dominio Java propuestas

#### `Proveedor`

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | Clave técnica; puede no estar asignada antes de persistir |
| `codigoInterno` | `String` | Obligatorio, no vacío y único |
| `identificacionFiscal` | `String` | Obligatoria, no vacía y única |
| `razonSocial` | `String` | Obligatoria y no vacía |
| `telefono` | `String` | Opcional |
| `correo` | `String` | Opcional |
| `direccion` | `String` | Opcional |
| `acuerdosSuministro` | `List<AcuerdoSuministro>` | Al menos uno al confirmar el alta del proveedor |

#### `AcuerdoSuministro`

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | Clave técnica propia; puede no estar asignada antes de persistir |
| `proveedor` | `Proveedor` | Obligatorio |
| `producto` | `Producto` | Obligatorio |
| `referenciaProveedor` | `String` | Obligatoria; única dentro del proveedor |
| `precioCompra` | `BigDecimal` | Obligatorio, positivo y con máximo dos decimales |
| `plazoEntregaDias` | `int` | Obligatorio; cero o positivo |

`Producto` expone además sus acuerdos de suministro como `List<AcuerdoSuministro>`. La relación se
representa con una única clase de asociación, no con listas de productos y proveedores que dupliquen
los datos y condiciones del mismo acuerdo. Las colecciones y métodos de dominio no contienen JDBC
ni lógica de persistencia.

### Integridad y reglas del acuerdo

**Garantizado por SQL:** la PK autoincremental propia, unicidad de códigos e identificación fiscal,
existencia de las filas referenciadas, no duplicación del par proveedor-producto ni de la referencia
dentro de un proveedor, obligatoriedad de las condiciones y restricciones de precio/plazo.
Las FK restrictivas impiden borrar un proveedor o producto mientras tenga acuerdos asociados.

**Control transaccional posterior:** las FK no garantizan que un proveedor tenga al menos un acuerdo
ni que un producto tenga al menos un proveedor; tampoco una restricción `UNIQUE` ni un `CHECK`
pueden exigir la existencia de filas hijas en la otra tabla. El alta de proveedor debe crear al
menos un acuerdo en la misma transacción; el alta de producto debe crear al menos un acuerdo con un
proveedor existente, también en la transacción que registra el producto. No se confirma ni se deja
visible un alta parcial.

Antes de retirar un acuerdo, una transacción debe comprobar que, al terminar, cada proveedor y
producto que se conserva sigue relacionado con al menos un acuerdo. Si se elimina definitivamente
un proveedor o un producto, la operación debe eliminar su asociación dentro de la misma unidad de
trabajo y verificar que no deja aislado al otro extremo; en el producto se aplica además la política
de conservar productos retirados para trazabilidad, por lo que su borrado no es una operación
ordinaria. Las operaciones que crean, reemplazan o eliminan acuerdos deben bloquear o serializar
las filas relevantes para que dos cambios simultáneos no superen la comprobación dejando un extremo
sin relaciones. Se manejarán asimismo las colisiones de `UNIQUE` concurrentes. No se usa borrado en
cascada y no se mantiene historial de condiciones en esta fase.

### Reglas de aplicación y conservación histórica

- Solo se pueden preparar nuevas ventas de productos `ACTIVO`; un producto `RETIRADO` continúa
  disponible para consultar e identificar operaciones anteriores.
- La modalidad y los datos propios de la modalidad no se convierten sobre un producto existente.
  La restricción condicional de la tabla comprueba que formato y precisión correspondan con la
  modalidad; la inmutabilidad tras iniciar la comercialización debe protegerla la aplicación.
- SQL puede comprobar el precio positivo, el estado, la forma de los campos por modalidad y la
  unicidad de la referencia por estación. La validación de escala del precio y de las cantidades
  debe realizarse también en Java.
- Al cambiar el precio vigente se conserva el nuevo precio en el catálogo, pero no se reescriben
  las ventas anteriores: cada operación debe guardar una copia del precio utilizado y del importe
  calculado. Las FK históricas deben impedir eliminar un producto ya referenciado.
- `CHECK` se aplica en MySQL 8.0.16 y posteriores. La aplicación debe validar igualmente sus reglas
  de dominio y comunicar los errores de cantidad o precio antes de preparar el ticket.

### Historial de cambios del precio de venta

Cada cambio real del precio vigente se registra en una tabla de historial independiente. Este
historial pertenece al catálogo de productos y no se mezcla con historiales de otras entidades.
La escritura la realiza MySQL mediante un trigger, no Java: también se registra si el precio se
cambia directamente desde una herramienta SQL.

#### Tabla SQL propuesta: `historial_precio_producto`

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | Clave primaria |
| `producto_id` | `BIGINT UNSIGNED` | No | FK a `producto(id)` |
| `precio_anterior` | `DECIMAL(12,2)` | No | Precio vigente antes del cambio |
| `precio_nuevo` | `DECIMAL(12,2)` | No | Precio vigente después del cambio |
| `fecha_hora` | `DATETIME(6)` | No | Fecha y hora del cambio, generadas por MySQL |

Definición propuesta:

```sql
CREATE TABLE historial_precio_producto (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    producto_id BIGINT UNSIGNED NOT NULL,
    precio_anterior DECIMAL(12,2) NOT NULL,
    precio_nuevo DECIMAL(12,2) NOT NULL,
    fecha_hora DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_historial_precio_producto
        FOREIGN KEY (producto_id) REFERENCES producto (id)
) ENGINE = InnoDB;
```

No se define borrado en cascada: el producto conserva su identidad mientras existan referencias
históricas. La tabla es exclusiva para cambios del precio de venta del catálogo.

#### Trigger MySQL propuesto

```sql
DELIMITER //

CREATE TRIGGER trg_producto_historial_precio
AFTER UPDATE ON producto
FOR EACH ROW
BEGIN
    IF NOT (OLD.precio_venta <=> NEW.precio_venta) THEN
        INSERT INTO historial_precio_producto (
            producto_id,
            precio_anterior,
            precio_nuevo,
            fecha_hora
        )
        VALUES (
            NEW.id,
            OLD.precio_venta,
            NEW.precio_venta,
            CURRENT_TIMESTAMP(6)
        );
    END IF;
END//

DELIMITER ;
```

El trigger solo se ejecuta al actualizar una fila ya existente y compara el valor anterior con el
nuevo usando comparación null-safe de MySQL; con `precio_venta NOT NULL`, solo inserta cuando el
precio cambia realmente. Guardar el mismo precio o modificar únicamente otro atributo no genera
filas; el alta inicial tampoco genera historial. Como las dos tablas usan InnoDB, la inserción del
historial forma parte de la misma transacción: un `ROLLBACK` deshace tanto la modificación del
producto como su registro histórico.

#### Clase de dominio Java propuesta: `HistorialPrecioProducto`

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | Clave primaria autoincremental; puede no estar asignada antes de persistir |
| `producto` | `Producto` | Producto cuyo precio cambió |
| `precioAnterior` | `BigDecimal` | Precio anterior, con dos decimales |
| `precioNuevo` | `BigDecimal` | Precio nuevo, con dos decimales |
| `fechaHora` | `LocalDateTime` | Instante del cambio registrado por MySQL |

Es una representación de dominio de solo consulta, sin JDBC ni lógica de persistencia. La
aplicación no ofrece operaciones ordinarias para editar o borrar estos registros; la cuenta de
aplicación debe tener solo permiso de lectura sobre la tabla de historial. El trigger, con un
`DEFINER` y permisos de inserción configurados para ello, es quien añade las filas.

#### Responsabilidades SQL y de la aplicación

**Garantizado por SQL:**

- El trigger registra automáticamente producto, precio anterior, precio nuevo y fecha-hora ante
  cualquier actualización real del precio, independientemente de que la actualización venga de
  Java o de una herramienta SQL.
- El trigger no registra altas, actualizaciones de otros campos ni escrituras que mantengan el
  mismo precio. La PK autoincremental identifica cada cambio.
- InnoDB incluye el registro en la transacción que modifica `producto`, de modo que un rollback
  revierte ambos cambios.
- La FK vincula cada apunte con su producto y evita que una eliminación ordinaria del producto
  deje referencias rotas; no se configura `ON DELETE CASCADE`.

**Responsabilidades de aplicación y operación:**

- Java valida el precio nuevo según las reglas del dominio y comunica los errores antes de solicitar
  el cambio. La base de datos mantiene sus restricciones de precio y escala.
- La aplicación presenta el historial como consulta y no expone edición ni borrado ordinarios.
  Los permisos de base de datos deben impedir esas operaciones a la cuenta de aplicación; el
  control de acceso de usuarios con privilegios administrativos es una responsabilidad operativa.
- La clase Java solo representa los datos recuperados; no inserta el historial ni sustituye al
  trigger.

#### Ampliaciones opcionales posteriores

- Un trigger independiente para incrementar existencias cuando se registre una devolución apta
  para reventa. Requerirá definir el modelo de stock y sus reglas; no forma parte de este historial.
- Un mecanismo SQL para bloquear la modificación o el borrado de líneas de ventas cerradas.
  Requerirá precisar qué estados cierran una venta y cómo se realizan correcciones autorizadas.

Estas ampliaciones son independientes y no sustituyen ni modifican el trigger de historial de
precios.

## Ampliación: campañas promocionales e inscripciones

Esta propuesta permite crear campañas sin clientes inscritos y que un cliente no participe en
ninguna campaña. La inscripción es una relación muchos-a-muchos con fecha propia. En esta fase
solo se registra la inscripción: no se calculan descuentos ni se define un motor de promociones.
Se reutiliza `cliente`; solo los clientes registrados pueden inscribirse, tengan o no tarjeta de
fidelización.

### Tablas SQL propuestas

#### `campania_promocional`

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK técnica |
| `codigo` | `VARCHAR(30)` | No | Único y no vacío |
| `nombre` | `VARCHAR(100)` | No | No vacío |
| `descripcion` | `TEXT` | No | No vacía |
| `fecha_inicio` | `DATE` | No | — |
| `fecha_fin` | `DATE` | No | Igual o posterior a `fecha_inicio` |

Restricciones propuestas:

```sql
PRIMARY KEY (id),
CONSTRAINT uq_campania_codigo UNIQUE (codigo),
CONSTRAINT chk_campania_codigo_no_vacio CHECK (CHAR_LENGTH(TRIM(codigo)) > 0),
CONSTRAINT chk_campania_nombre_no_vacio CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
CONSTRAINT chk_campania_descripcion_no_vacia CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
CONSTRAINT chk_campania_fechas CHECK (fecha_fin >= fecha_inicio)
```

#### `inscripcion_campania`

Cada fila registra a un cliente en una campaña y conserva la fecha de inscripción. La clave
primaria es un identificador técnico propio; la restricción `UNIQUE` sobre la pareja impide repetir
la inscripción del mismo cliente en la misma campaña.

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK técnica propia |
| `campania_id` | `BIGINT UNSIGNED` | No | FK a `campania_promocional(id)` |
| `cliente_id` | `BIGINT UNSIGNED` | No | FK a `cliente(id)` |
| `fecha_inscripcion` | `DATE` | No | Fecha en que se apunta |

Restricciones propuestas:

```sql
PRIMARY KEY (id),
CONSTRAINT uq_inscripcion_campania_cliente UNIQUE (campania_id, cliente_id),
CONSTRAINT fk_inscripcion_campania
    FOREIGN KEY (campania_id) REFERENCES campania_promocional (id),
CONSTRAINT fk_inscripcion_cliente
    FOREIGN KEY (cliente_id) REFERENCES cliente (id)
```

No se exige que una campaña tenga inscripciones ni que un cliente esté inscrito. Las FK solo
requieren que la campaña y el cliente existan; la FK a `cliente` por sí sola no distingue clientes
registrados de no registrados.

### Clases de dominio Java propuestas

#### `CampaniaPromocional`

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | Clave primaria técnica; puede no estar asignada antes de persistir |
| `codigo` | `String` | Obligatorio, no vacío y único |
| `nombre` | `String` | Obligatorio y no vacío |
| `descripcion` | `String` | Obligatoria y no vacía |
| `fechaInicio` | `LocalDate` | Obligatoria |
| `fechaFin` | `LocalDate` | Obligatoria; igual o posterior a `fechaInicio` |
| `inscripciones` | `List<InscripcionCampania>` | Puede estar vacía |

#### `InscripcionCampania`

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | Clave primaria técnica; puede no estar asignada antes de persistir |
| `campania` | `CampaniaPromocional` | Obligatoria |
| `cliente` | `Cliente` | Obligatorio y registrado al inscribirse; puede tener tarjeta o no |
| `fechaInscripcion` | `LocalDate` | Obligatoria |

Se añade a `Cliente` el atributo `inscripcionesCampania: List<InscripcionCampania>`, que puede
estar vacío. La clase de asociación representa la fecha propia de cada relación; no se añade una
segunda colección de campañas que duplique esa información. Estas clases son de dominio, sin
consultas, JDBC ni lógica de persistencia.

### Reglas cubiertas por SQL y reglas para validaciones/transacciones posteriores

**Cubiertas por las restricciones SQL propuestas:**

- PK autoincremental de campaña, unicidad del código y obligatoriedad de sus campos.
- Coherencia de fechas de la campaña (`fecha_fin >= fecha_inicio`).
- Existencia de cliente y campaña para cada inscripción mediante FK.
- PK autoincremental propia de cada inscripción y unicidad del par `(campania_id, cliente_id)`,
  por lo que no se puede guardar dos veces la misma inscripción.
- La ausencia de una obligación de filas en `inscripcion_campania` permite campañas sin
  participantes y clientes sin campañas.

Los `CHECK` requieren MySQL 8.0.16 o posterior. Las restricciones garantizan los datos de las filas,
pero no comprueban reglas que dependen del estado de otra tabla.

**Pendientes de validación de dominio o de una operación transaccional:**

- Antes de inscribir, comprobar que el cliente existe y tiene `registrado = TRUE`. Esa condición
  no se puede imponer con la FK ordinaria propuesta; no basta con que el cliente tenga una tarjeta,
  por lo que la tarjeta no interviene en la elegibilidad. La operación debe validar el estado de
  registro dentro de la transacción y gestionar también el rechazo por clave duplicada ante
  inscripciones concurrentes.
- Validar cadenas tras normalizar espacios y aplicar los límites/formato acordados. Los `CHECK`
  de no vacío sirven como protección adicional, no sustituyen la validación de dominio.
- Si se permite dar de baja a un cliente ya inscrito, definir si sus inscripciones se conservan o
  se retiran. La política no está especificada aquí; los cambios relacionados deben tratarse de
  manera coherente y transaccional.
- No se definen eliminaciones en cascada. La política de borrado de campañas y clientes debe
  evitar eliminar accidentalmente las inscripciones.

La inscripción no evalúa si la campaña está vigente, no aplica beneficios y no reserva ni calcula
descuentos; esas reglas quedan fuera del alcance de esta ampliación.

## Ampliación: ventas de tienda, líneas y cobros

Esta propuesta añade las ventas de tienda a la estación, los empleados, los clientes y el catálogo
ya definidos. Las tablas descritas son una propuesta de esquema, no un script ejecutable; las
clases son de dominio, sin JDBC ni persistencia. Cada tabla nueva tiene su propia PK
`BIGINT UNSIGNED AUTO_INCREMENT`. Se añade también el registro independiente de devoluciones:
cada fila corresponde a una línea concreta de una venta ya pagada; no existe un documento
agrupador para varias líneas devueltas.

### Tablas SQL propuestas

#### `venta_tienda`

Una fila representa un ticket registrado, no un carrito en construcción. La referencia de ticket
es única en toda la empresa, sin depender de la estación.

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK técnica |
| `referencia_ticket` | `VARCHAR(50)` | No | Única en toda la empresa; no vacía |
| `gasolinera_id` | `BIGINT UNSIGNED` | No | FK a `gasolinera(id)` |
| `empleado_id` | `BIGINT UNSIGNED` | No | FK a `empleado(id)` |
| `cliente_id` | `BIGINT UNSIGNED` | Sí | FK a `cliente(id)`; `NULL` significa compra anónima |
| `fecha_hora` | `DATETIME(6)` | No | Instante de registro del ticket |

Restricciones propuestas:

```sql
PRIMARY KEY (id),
CONSTRAINT uq_venta_tienda_ticket UNIQUE (referencia_ticket),
CONSTRAINT fk_venta_tienda_gasolinera
    FOREIGN KEY (gasolinera_id) REFERENCES gasolinera (id),
CONSTRAINT fk_venta_tienda_empleado
    FOREIGN KEY (empleado_id) REFERENCES empleado (id),
CONSTRAINT fk_venta_tienda_cliente
    FOREIGN KEY (cliente_id) REFERENCES cliente (id),
CONSTRAINT chk_venta_tienda_ticket_no_vacio
    CHECK (CHAR_LENGTH(TRIM(referencia_ticket)) > 0)
```

#### `linea_venta_tienda`

Cada fila pertenece a exactamente un ticket y referencia exactamente un producto. El precio y
el importe son una instantánea de la operación: no se obtienen del precio vigente del catálogo al
consultar el ticket.

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK técnica |
| `venta_id` | `BIGINT UNSIGNED` | No | FK a `venta_tienda(id)` |
| `producto_id` | `BIGINT UNSIGNED` | No | FK a `producto(id)` |
| `numero_orden` | `INT UNSIGNED` | No | Positivo; único dentro de la venta |
| `cantidad` | `DECIMAL(12,6)` | No | Mayor que cero |
| `precio_unitario` | `DECIMAL(12,2)` | No | Precio cobrado; mayor que cero |
| `importe` | `DECIMAL(12,2)` | No | Importe de esta línea, redondeado a dos decimales |

Restricciones propuestas:

```sql
PRIMARY KEY (id),
CONSTRAINT uq_linea_venta_orden UNIQUE (venta_id, numero_orden),
CONSTRAINT fk_linea_venta
    FOREIGN KEY (venta_id) REFERENCES venta_tienda (id),
CONSTRAINT fk_linea_producto
    FOREIGN KEY (producto_id) REFERENCES producto (id),
CONSTRAINT chk_linea_orden_positiva CHECK (numero_orden > 0),
CONSTRAINT chk_linea_cantidad_positiva CHECK (cantidad > 0),
CONSTRAINT chk_linea_precio_positivo CHECK (precio_unitario > 0),
CONSTRAINT chk_linea_importe_no_negativo CHECK (importe >= 0)
```

La aplicación calcula `importe = cantidad × precio_unitario`, redondeado a dos decimales con
`HALF_UP`, y guarda tanto el precio aplicado como el importe resultante. La restricción de fila
comprueba rangos, pero no puede asegurar por sí sola que `importe` sea el resultado de esa
multiplicación; se valida al construir la línea. `numero_orden` se numera dentro del ticket y se
mantiene estable una vez registrado.

#### `pago_tienda` e integración con `Pagos`

Se añade `pago_tienda` como detalle de cobro de las ventas, sin reutilizar ni transformar las
operaciones de repostaje anteriores. Cada cobro tiene una sola venta; una venta puede todavía no
tener pagos durante el cobro, y puede recibir varios pagos parciales.

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK técnica |
| `venta_id` | `BIGINT UNSIGNED` | No | FK a `venta_tienda(id)` |
| `importe` | `DECIMAL(12,2)` | No | Mayor que cero |
| `fecha_hora` | `DATETIME(6)` | No | Instante en que se registra el pago |
| `medio_pago` | `VARCHAR(20)` | No | Medio usado; valor del catálogo `MedioPago` |

Restricciones propuestas:

```sql
PRIMARY KEY (id),
CONSTRAINT fk_pago_tienda_venta
    FOREIGN KEY (venta_id) REFERENCES venta_tienda (id),
CONSTRAINT chk_pago_tienda_importe_positivo CHECK (importe > 0),
CONSTRAINT chk_pago_tienda_medio CHECK (
    medio_pago IN ('EFECTIVO', 'TARJETA', 'TRANSFERENCIA', 'OTRO')
)
```

El detalle se integra en el modelo `Pagos` como una nueva colección de cobros de tienda, sin
eliminar ni cambiar sus atributos, operaciones o formatos anteriores. En el proyecto actual, los
datos operativos anteriores están representados por `Repostaje` (con `id`, `idCliente`, `fecha`,
`importe`, `litros` y `combustible`) y se serializan en CSV/JSON. No se convierten en pagos de
tienda ni se les inventan ventas, líneas, medios de pago o fechas-hora; sus registros y
comportamientos previos permanecen intactos. `pago_tienda` es aditiva y solo contiene cobros de
ventas nuevas.

#### Devoluciones: `devolucion_tienda`

Cada fila representa una devolución de una única línea de venta. Una devolución de varias líneas
se registra como varias filas independientes, sin cabecera ni documento común.

| Columna | Tipo SQL | Nulo | Clave/restricción |
|---|---|---|---|
| `id` | `BIGINT UNSIGNED AUTO_INCREMENT` | No | PK técnica propia de la devolución |
| `linea_venta_id` | `BIGINT UNSIGNED` | No | FK a `linea_venta_tienda(id)` |
| `cantidad` | `DECIMAL(12,6)` | No | Mayor que cero; respeta la modalidad y precisión de la línea/producto |
| `motivo` | `VARCHAR(255)` | No | Motivo no vacío |
| `fecha_hora` | `DATETIME(6)` | No | Instante de aceptación de la devolución |
| `empleado_id` | `BIGINT UNSIGNED` | No | FK a `empleado(id)`; empleado que la acepta |
| `importe_reintegrado` | `DECIMAL(12,2)` | No | Reintegro calculado al precio original de la línea |
| `apta_para_volver_a_vender` | `BOOLEAN` | No | Indica si el artículo devuelto se considera vendible; no gestiona existencias |

Restricciones SQL propuestas:

```sql
PRIMARY KEY (id),
CONSTRAINT fk_devolucion_linea
    FOREIGN KEY (linea_venta_id) REFERENCES linea_venta_tienda (id),
CONSTRAINT fk_devolucion_empleado
    FOREIGN KEY (empleado_id) REFERENCES empleado (id),
CONSTRAINT chk_devolucion_cantidad_positiva CHECK (cantidad > 0),
CONSTRAINT chk_devolucion_importe_no_negativo CHECK (importe_reintegrado >= 0),
CONSTRAINT chk_devolucion_motivo_no_vacio
    CHECK (CHAR_LENGTH(TRIM(motivo)) > 0),
CONSTRAINT chk_devolucion_apta_reventa CHECK (apta_para_volver_a_vender IN (0, 1))
```

La tabla no referencia `pago_tienda`: el reintegro es una operación distinta de los cobros de la
venta. Tampoco modifica ni elimina la línea original.

### Clases de dominio Java propuestas

#### `VentaTienda`

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | PK técnica; puede no estar asignada antes del registro |
| `referenciaTicket` | `String` | Obligatoria, no vacía y única en toda la empresa |
| `gasolinera` | `Gasolinera` | Estación donde se realiza la venta |
| `empleado` | `Empleado` | Empleado que registra el ticket |
| `cliente` | `Cliente` | Opcional; `null` representa una compra anónima |
| `fechaHora` | `LocalDateTime` | Instante de registro |
| `lineas` | `List<LineaVentaTienda>` | No vacía al registrar; cada orden aparece una sola vez |
| `pagos` | `List<PagoTienda>` | Puede estar vacía mientras el cobro esté pendiente |

La venta controla sus líneas y cobros, y ofrece el total como suma de los importes de sus líneas.
No se toma el precio del catálogo para volver a calcular tickets ya registrados.

#### `LineaVentaTienda`

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | PK técnica; puede no estar asignada antes del registro |
| `venta` | `VentaTienda` | Una única venta propietaria |
| `producto` | `Producto` | Producto del catálogo |
| `numeroOrden` | `int` | Positivo y único dentro del ticket |
| `cantidad` | `BigDecimal` | Positiva; respeta la modalidad y precisión del producto |
| `precioUnitario` | `BigDecimal` | Copia inmutable del precio cobrado, con dos decimales |
| `importe` | `BigDecimal` | `cantidad × precioUnitario`, redondeado a dos decimales con `HALF_UP` |

Al añadir una línea se captura el precio vigente del producto y se conserva como `precioUnitario`.
Las actualizaciones posteriores del catálogo no modifican ni el precio ni el importe de la línea.
La cantidad aplica las reglas de `ProductoEnvasado` o `ProductoAGranel` ya definidas.

`precio_unitario` es una duplicación intencionada del precio de catálogo al momento de la venta:
es una instantánea histórica necesaria para explicar cuánto se cobró y calcular devoluciones
futuras. Consultar el precio vigente o reconstruirlo a partir del historial no representaría
necesariamente el precio aplicado a esa línea.

#### `PagoTienda`, `MedioPago` y `EstadoCobro`

`PagoTienda` contiene `id: Long`, `venta: VentaTienda`, `importe: BigDecimal`,
`fechaHora: LocalDateTime` y `medioPago: MedioPago`. El importe debe ser positivo y tener como
máximo dos decimales.

```java
public enum MedioPago {
    EFECTIVO,
    TARJETA,
    TRANSFERENCIA,
    OTRO
}

public enum EstadoCobro {
    PENDIENTE,
    PAGADA
}
```

`Pagos` conserva sus campos y comportamientos existentes y expone además los `PagoTienda`; no se
reemplazan ni se renombran los datos del modelo anterior. Los cobros nuevos se relacionan con
`VentaTienda` y no se mezclan con repostajes históricos.

#### Devoluciones: `DevolucionTienda`

| Atributo | Tipo Java | Regla |
|---|---|---|
| `id` | `Long` | PK técnica autoincremental; puede no estar asignada antes del alta |
| `lineaVenta` | `LineaVentaTienda` | Línea concreta de una venta ya pagada; no se altera al devolver |
| `cantidad` | `BigDecimal` | Positiva; unidad entera para envasados y precisión de pesada para granel |
| `motivo` | `String` | Obligatorio y no vacío |
| `fechaHora` | `LocalDateTime` | Fecha y hora en que se acepta la devolución |
| `empleadoAcepta` | `Empleado` | Empleado que acepta esta devolución |
| `importeReintegrado` | `BigDecimal` | Importe fijado con el precio cobrado en la línea original, a dos decimales |
| `aptaParaVolverAVender` | `boolean` | Indicador informativo; no realiza movimientos ni controles de existencias |

Es una clase de dominio Java, sin JDBC ni lógica de persistencia. Cada instancia representa una
devolución individual; varias líneas devueltas generan varias instancias y filas, sin una clase o
documento que las agrupe. `importe_reintegrado` también se conserva como instantánea del importe
efectivamente aceptado: se calcula con el precio histórico de la línea, el redondeo acordado y el
saldo reintegrable que quedaba, no con el precio vigente del producto. Así se puede auditar el
reintegro registrado y limitar su acumulado aunque cambien posteriormente los datos del catálogo.

### Integridad SQL y reglas para validaciones/transacciones posteriores

**Garantizado directamente por las restricciones SQL propuestas:**

- PK autoincremental independiente para venta, línea, pago y devolución.
- Referencia de ticket única en toda la empresa.
- Existencia de estación, empleado, cliente opcional y producto referenciados.
- Una única venta y un único producto por línea; un único ticket por pago.
- Orden de línea no repetido dentro de la venta y valores positivos en cantidad, precio e importe.
- FK y restricciones locales de cantidad, importe, motivo y aptitud de reventa de cada devolución.
- `NULL` de `cliente_id` permite ventas anónimas. Las FK no obligan a que exista ningún cliente.

**Validación de dominio y operación transaccional necesaria:**

- El carrito mientras se prepara vive en memoria como borrador, no como `venta_tienda`. Al
  registrarlo, exigir al menos una línea y guardar venta y líneas en una misma transacción; si no
  hay líneas o falla una inserción, no queda un ticket registrado vacío o incompleto. Una FK o un
  `CHECK` de fila no pueden exigir que exista una fila hija en otra tabla.
- Generar la referencia de ticket y manejar colisiones mediante la restricción `UNIQUE`; no
  depender solo de una consulta previa. La unicidad es global, incluso entre estaciones.
- Comprobar que el empleado y los productos pertenecen a la estación de la venta, si se adopta esa
  regla operativa, y que los productos estén `ACTIVO` al añadirlos. Las FK ordinarias no expresan
  esas condiciones entre filas.
- Congelar las líneas una vez registrado el ticket. Para corregir una operación, definir un
  proceso explícito que no reescriba silenciosamente el historial ni consulte precios vigentes.
- Aceptar devoluciones únicamente de líneas cuya venta esté pagada. La devolución conserva como
  referencia la línea original y su precio cobrado; no consulta el precio actual, no modifica la
  línea y no se registra como un pago recibido.
- Permitir varias devoluciones parciales de la misma línea solo mientras la suma de cantidades
  devueltas no supere la cantidad comprada. Cada cantidad devuelta debe cumplir las reglas de
  unidad entera de los productos envasados o la precisión de pesada de los productos a granel.
- Calcular cada reintegro con `cantidad devuelta × precio_unitario` de la línea original y redondeo
  a dos decimales (`HALF_UP`), limitándolo al importe todavía reintegrable de esa línea para que la
  suma de reintegros nunca exceda `linea.importe`. Conservar el importe calculado en cada
  devolución; el redondeo acumulado y el saldo restante se validan en el dominio/operación.
- La FK, los `CHECK` y la PK de `devolucion_tienda` garantizan la existencia de la línea y del
  empleado, los valores locales y la identidad propia. SQL ordinario no garantiza que la venta
  esté pagada ni que la suma de cantidades e importes de varias devoluciones respete los límites de
  una línea. Esas comprobaciones, incluida la coherencia de precisión según el producto, quedan
  para validaciones y transacciones posteriores. Por ahora no se implementa control completo de
  concurrencia entre devoluciones simultáneas.
- `apta_para_volver_a_vender` solo registra la decisión sobre el artículo devuelto; no implica
  gestión de existencias ni actualiza el stock.
- El total de venta es la suma de los importes ya guardados en sus líneas. El estado no requiere
  columna duplicada: es `PENDIENTE` si la suma de pagos es inferior al total y `PAGADA` solo si
  ambas sumas coinciden. Al añadir un pago se valida transaccionalmente que la suma no supere el
  total; un sobrepago no es un estado válido. Si el primer cobro o un cobro parcial aún no completa
  el total, la venta sigue pendiente.
- Registrar cada pago con su importe, fecha-hora y medio, sin reemplazar los pagos parciales
  anteriores. Proteger la suma también frente a cobros concurrentes, leyendo/actualizando la venta
  dentro de una transacción. Los reintegros por devoluciones son operaciones separadas y no se
  modelan como pagos recibidos.
- Mantener `pago_tienda` aditiva: no migrar ni actualizar filas, campos, archivos o serializaciones
  de operaciones anteriores para hacerlas encajar en el nuevo modelo. No se definen eliminaciones
  en cascada que borren tickets, líneas o cobros históricos.

Los `CHECK` requieren MySQL 8.0.16 o posterior. Se deben validar también en el dominio las
restricciones que dependan de varias filas, especialmente el mínimo de una línea al registrar y
la igualdad del total para considerar pagada la venta.

## Matriz final de garantías y controles pendientes

Esta relación resume dónde se aplica cada regla del caso. «SQL» significa PK, `UNIQUE`, `NOT NULL`,
`CHECK` y FK ordinarias; ninguna FK ordinaria impone la existencia de filas hijas. El único trigger
implementado es el historial automático de cambios de precio. La última columna identifica reglas
que requieren dominio y/o transacciones; no implica que todas estén pendientes en Java.

| Regla del caso | Garantizado por SQL | Trigger | Control de dominio/transacción posterior |
|---|---|---|---|
| Identidad técnica frente a códigos y referencias de negocio | PK propia autoincremental por tabla; `UNIQUE` sobre los códigos/referencias especificados | No aplica | No usar nunca una referencia de negocio como FK o sustituir con ella el `id` |
| Una configuración por gasolinera | FK y `UNIQUE (gasolinera_id)` impiden configuración huérfana o duplicada para una estación | No aplica | Alta conjunta gasolinera-configuración: el esquema no puede exigir que toda gasolinera tenga una configuración al confirmar |
| Al menos un surtidor por gasolinera | FK y unicidad de número visible por estación; no exige hijos | No aplica | Alta con surtidor inicial y rechazo de baja del último surtidor, en una transacción protegida ante concurrencia |
| Adscripción del empleado y responsable de incidencia existente | FK a estación/empleado; nulabilidad permite supervisor o responsable opcional | No aplica | Evitar ciclos de supervisión; comprobar que responsable e incidencia pertenecen a la misma estación; proteger los cambios concurrentes |
| Funciones, condiciones e historial | PK, FK, fechas válidas y como máximo un detalle de cada tabla por asignación mediante `UNIQUE` | No aplica | Cerrar y crear periodos sin solapamientos; garantizar que exista exactamente el detalle correcto; efectuar alta/cambio en una transacción y conservar periodos pasados |
| Cliente registrado y tarjeta | Unicidad de código/número, coherencia de cliente registrado y código, máximo una tarjeta por cliente, referencias y fechas de asignación válidas | No aplica | Asignación y liberación atómicas; generar código al registrar; conservar o retirar relaciones según política de baja |
| Producto y modalidad | FK a gasolinera, referencia única por estación, precio positivo, estado y combinación modalidad/formato/precisión válida | No aplica | Validar escala y cantidad; mantener modalidad inmutable una vez comercializado y exigir proveedor durante toda la vida del producto |
| Proveedores y acuerdos muchos-a-muchos | PK de asociación, `UNIQUE` por pareja y referencia de proveedor, FK a ambos extremos y restricciones locales | No aplica | Alta de proveedor/producto con acuerdo(s) en una transacción; no retirar el último acuerdo de ningún extremo que se conserve; serializar cambios concurrentes |
| Campañas e inscripciones | PK propia de inscripción, `UNIQUE (campania_id, cliente_id)`, FKs y rango de fechas de campaña | No aplica | Comprobar `cliente.registrado = TRUE`; gestionar duplicados concurrentes y bajas según política; campañas y clientes pueden no tener inscripciones |
| Precio histórico de catálogo | PK, FK y restricciones de producto | Sí: registra cambios reales, no altas ni cambios de otros campos; participa en la transacción InnoDB y se revierte con `ROLLBACK` | Java no inserta ni edita el historial; gestionar permisos de lectura para la cuenta ordinaria |
| Ventas, líneas y precios cobrados | PK independientes, ticket único, FKs, orden única por ticket y restricciones locales | No aplica | Guardar venta y al menos una línea atómicamente; congelar líneas; conservar precio unitario e importe aplicados para que cambios de catálogo no alteren ventas previas |
| Pagos y estado pagada/pendiente | FKs, medio permitido e importe positivo; no existe estado duplicado persistido | No aplica | Acumular pagos sin superar el total y confirmar «pagada» solo con igualdad exacta, protegiendo cobros concurrentes |
| Devoluciones | PK, FKs, datos locales válidos y cantidad/importe positivos o no negativos según corresponda | No aplica | Exigir venta pagada; validar modalidad, suma acumulada de cantidades y límite de reintegro; usar el precio original y serializar devoluciones concurrentes |
| Borrados y cambios de claves relacionados | FKs restrictivas impiden dejar referencias rotas; ninguna cascada borra historia | No aplica | No cambiar IDs; usar bajas/correcciones explícitas y operaciones atómicas para preservar historia, mínimos de relación e integridad entre filas |

Las clases Java representan estos conceptos con constructores, métodos y validación de dominio, sin
conexiones, SQL ni JDBC. Los scripts de `sql/` implementan las restricciones y el trigger descritos.
La cobertura efectiva por capa se distingue a continuación.

### Estado efectivo de las reglas

**Implementado y comprobable en el dominio Java:** gasolinera con configuración y al menos un surtidor;
números visibles de surtidor no repetidos y protección frente a retirar el último; rechazo de ciclos
de supervisión y de periodos solapados de una misma función; condiciones asociadas al tipo de función;
cantidades enteras para producto envasado y precisión definida para granel; cálculo con `BigDecimal`
y `HALF_UP`; estación, estado activo y acuerdo de suministro al crear una línea; registro de venta
solo con líneas y congelación de sus líneas; cobros positivos sin sobrepasar el total; devoluciones
solo de ventas pagadas y límites acumulados en la instancia de línea.

Estas reglas Java protegen la construcción/operación de los objetos en memoria; por sí solas no
protegen inserciones SQL directas, varios procesos JDBC ni carreras entre transacciones. Siguen
pendientes de integrar y garantizar en la persistencia: atomicidad del alta de estación/configuración
y surtidor inicial; mínimos de hijos y acuerdos al guardar/eliminar; coherencia de estación entre
filas; restricciones de ciclos y periodos ante concurrencia; pertenencia del cliente a campañas;
venta con líneas como una sola operación; acumulación concurrente de pagos y devoluciones; y
restricciones de inmutabilidad/historial que deban aplicarse también a futuras operaciones Java.
Los controles que ya tienen `CHECK`, FK, `UNIQUE` o trigger siguen protegidos por MySQL incluso si
se accede desde otro cliente.

## Correspondencia implementada entre Java y MySQL

El esquema ejecutable tiene 23 tablas; la aplicación de dominio no es un ORM y aún no escribe ni
lee esas tablas. Los paquetes `dominio`, `aplicacion`, `persistencia` y `consola` separan el núcleo
de la ampliación de la aplicación anterior. `Main` continúa utilizando las interfaces de persistencia
de ficheros para la funcionalidad heredada; no existe un `Connection`, DAO o repositorio JDBC para
las entidades de tienda.

| Decisión Java | Correspondencia MySQL |
|---|---|
| `EntidadDominio` y `Long id` nullable antes del alta | `id BIGINT UNSIGNED AUTO_INCREMENT`; el valor lo generará la futura capa JDBC. |
| `Gasolinera` como objeto agregado con configuración y colección de surtidores | `gasolinera` como padre; `configuracion_facturacion.gasolinera_id` es FK y UQ; `surtidor.gasolinera_id` es FK. La base no puede exigir el mínimo de hijos. |
| `Empleado` común, `Funcion` de catálogo y periodos `AsignacionFuncion` | `empleado`, `funcion`, `asignacion_funcion` y sus tablas de condiciones; cada asignación guarda sus fechas e historial sin crear subclases por cargo. |
| Subclases `ProductoEnvasado` y `ProductoAGranel` con método polimórfico | Una fila `producto` guarda modalidad y los atributos aplicables (`formato_envase` o `precision_pesada`). `CHECK` valida la forma; Java valida la unidad/cantidad concreta y el cálculo. |
| `BigDecimal`, escala monetaria 2 y `HALF_UP` | Columnas `DECIMAL(12,2)` para importes/precios y `DECIMAL(12,6)` para cantidad; no se usa `double` en el nuevo dominio. |
| `VentaTienda` agrega líneas y pagos; estado calculado, no duplicado | `venta_tienda`, `linea_venta_tienda` y `pago_tienda`; las líneas conservan el precio e importe aplicado. El estado se deriva de sumas. |
| `Cliente` representa registrado/no registrado con código opcional coherente | `cliente.registrado` y `codigo_cliente` sujetos a un `CHECK`; el cliente opcional de venta usa FK nullable. |
| Asociaciones explícitas para acuerdos e inscripciones | `acuerdo_suministro` e `inscripcion_campania` tienen PK propia, dos FK y `UNIQUE` por pareja. |
| Enums de estado y medio | Valores persistidos en `VARCHAR` con `CHECK` de conjunto permitido. |
| Dominio sin persistencia | Las FK, `UNIQUE`, `CHECK`, InnoDB y el trigger trasladan reglas estructurales al servidor; reglas de varias filas se reservan a servicios/transacciones JDBC. |

Separar el dominio de JDBC permite probar reglas sin servidor y mantener intacta la serialización CSV/JSON existente. Mantener `id` independiente de referencias comerciales preserva la identidad aunque cambie una referencia visible. El historial de precio lo registra MySQL para cubrir cambios de cualquier cliente SQL y para que la entrada de historial participe en el mismo `ROLLBACK` que el cambio.

## Reglas garantizadas, pendientes y evidencia

La [matriz final anterior](#matriz-final-de-garantías-y-controles-pendientes) identifica la cobertura regla por regla. En resumen, las restricciones SQL garantizan integridad referencial, claves únicas, rangos y valores locales; el trigger añade historial de cambios reales de precio. Java comprueba cantidades por modalidad, consistencia de relaciones del dominio, períodos de funciones y reglas de ventas/devoluciones en memoria. Los controles que cruzan varias filas no se consideran garantizados por una FK o un `CHECK`.

| Evidencia | Resultado observado / alcance |
|---|---|
| `javac -encoding UTF-8 -d <temp> <todas las fuentes de src>` con JDK 21 | Compilaron las 46 fuentes del proyecto de Gasolinera. |
| `java -cp <temp> dominio.DemostracionDominio` | Demostró ambas modalidades, `HALF_UP`, importe y estado `PAGADA`; rechazó unidades fraccionarias y precisión de pesada excesiva. |
| `datosCsv/clientes.csv`, `datosCsv/repostajes.csv`, `datosJson/clientes.json` y `datosJson/repostajes.json` | Los cuatro ficheros están presentes. La compilación/demostración de dominio no los modifica. |
| `Main` ejecutado con entradas `2`, `5` y `0` desde una copia temporal de `datosCsv/` y `datosJson/` | La consola listó clientes y repostajes cargados; guardó al salir en la copia y los cuatro ficheros originales conservaron su SHA-256. |
| `sql/04_comprobaciones.sql` | Define consultas de recuentos, huérfanos, pagos, devoluciones, trigger y rollback; son pruebas disponibles, no evidencia de ejecución en servidor. |

No se pudo ejecutar MySQL en esta revisión: el cliente `mysql` no está instalado o no está en `PATH`, y no se confirmó un servidor accesible. Por tanto, las pruebas SQL se consideran pendientes de ejecución real. Al disponer de MySQL, se deben ejecutar en una base aislada siguiendo el [README de SQL](sql/README.md), observar las salidas esperadas y conservar el resultado de la sesión como evidencia.

## Operaciones futuras mediante JDBC

Estas operaciones son especificaciones para una fase posterior, no métodos JDBC existentes. Todas deben usar `PreparedStatement`, `try-with-resources` y transacciones explícitas; ante error se revierte la operación completa.

| Operación | Datos de entrada | Reglas que debe respetar |
|---|---|---|
| Registrar venta de tienda con líneas | `gasolineraId`, `empleadoId`, `clienteId` opcional, instante y colección ordenada de `{productoId, cantidad}`. Referencia de ticket asignada por el servicio/configuración. | Exigir al menos una línea; verificar empleado y cada producto en la estación correcta y producto activo/con acuerdo; comprobar unidad entera o precisión de pesada; tomar precio vigente una vez y persistir precio/importe como instantánea; respetar referencia de ticket única. Insertar venta y líneas en una transacción; bloquear/coordinar la numeración para evitar carreras. |
| Registrar cobro de una venta | `ventaId`, importe, fecha-hora y `medioPago`. | Venta registrada; importe positivo; medio dentro del enum; no exceder total menos pagos previos. Leer/serializar el acumulado bajo transacción para evitar sobrepago concurrente. El estado pagado se obtiene solo cuando el total pagado coincide exactamente con el total de líneas. |
| Registrar devolución parcial | `lineaVentaId`, cantidad, motivo, fecha-hora, `empleadoId` y `aptaParaVolverAVender`. | La venta debe estar pagada y empleado/línea deben pertenecer a la estación; cantidad positiva y válida para la modalidad; acumulado devuelto no supera cantidad comprada; reintegro calculado con el precio de la línea original y redondeo acordado, sin exceder el saldo reintegrable. Bloquear la línea o usar estrategia equivalente para serializar devoluciones concurrentes; conservar línea y pagos históricos. |

## Alcance del modelo relacional

El esquema y este diccionario describen tablas, claves y relaciones en texto; no se entrega diagrama entidad-relación. El diccionario completo está en [`DICCIONARIO_DATOS.md`](DICCIONARIO_DATOS.md).

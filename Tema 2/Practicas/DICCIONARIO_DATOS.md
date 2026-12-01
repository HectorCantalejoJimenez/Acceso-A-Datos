# Diccionario de datos — Gasolinera 2.0

Describe el esquema ejecutable de [`sql/01_esquema.sql`](sql/01_esquema.sql), no
un esquema hipotético. Todas las tablas usan InnoDB y tienen `id BIGINT UNSIGNED
AUTO_INCREMENT` como PK, salvo que se indique lo contrario. Las FK son restrictivas
(`ON DELETE/UPDATE RESTRICT`); no hay borrado en cascada. `NULL` significa que la
asociación o dato es opcional. Los `CHECK` requieren MySQL 8.0.16 o posterior.

Abreviaturas: **PK** clave primaria; **FK** clave foránea; **UQ** unicidad;
**NN** obligatorio. Para cada tabla se indican también las relaciones y restricciones
locales que no son evidentes solo por el tipo.

## Estación y organización

### `gasolinera`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `codigo` | `VARCHAR(30)` | No | Código de negocio único; no vacío. |
| `nombre_comercial` | `VARCHAR(100)` | No | Nombre; no vacío. |
| `direccion` | `VARCHAR(255)` | No | Dirección; no vacía. |
| `telefono` | `VARCHAR(30)` | Sí | Teléfono de contacto. |
| `fecha_apertura` | `DATE` | No | Fecha de apertura. |

### `configuracion_facturacion`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `codigo_configuracion` | `VARCHAR(30)` | No | Código único y no vacío. |
| `gasolinera_id` | `BIGINT UNSIGNED` | No | FK a `gasolinera`; UQ, como máximo una configuración por estación. |
| `serie_ticket` | `VARCHAR(20)` | No | Serie no vacía. |
| `siguiente_numero` | `BIGINT UNSIGNED` | No | Próximo número; `CHECK > 0`. |
| `texto_pie` | `VARCHAR(255)` | Sí | Texto opcional del justificante. |

### `surtidor`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `codigo_equipo` | `VARCHAR(30)` | No | Código único global y no vacío. |
| `numero_visible` | `INT` | No | Número positivo; único por `gasolinera_id`. |
| `tipo_combustible` | `VARCHAR(40)` | No | Tipo de combustible; no vacío. |
| `estado` | `VARCHAR(20)` | No | `EN_SERVICIO` o `AVERIADO`. |
| `gasolinera_id` | `BIGINT UNSIGNED` | No | FK a `gasolinera`. |

### `empleado`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `numero_interno` | `VARCHAR(30)` | No | Número único global y no vacío. |
| `documento_identidad` | `VARCHAR(30)` | No | Documento único y no vacío. |
| `nombre` | `VARCHAR(100)` | No | Nombre no vacío. |
| `telefono` | `VARCHAR(30)` | Sí | Teléfono opcional. |
| `correo` | `VARCHAR(254)` | Sí | Correo opcional. |
| `fecha_incorporacion` | `DATE` | No | Fecha de incorporación. |
| `gasolinera_id` | `BIGINT UNSIGNED` | No | FK a estación de adscripción actual. |
| `supervisor_id` | `BIGINT UNSIGNED` | Sí | FK autorreferente; `CHECK` prohíbe supervisarse a sí mismo. |

### `incidencia_trabajo`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `referencia` | `VARCHAR(50)` | No | Referencia única global y no vacía. |
| `gasolinera_id` | `BIGINT UNSIGNED` | No | FK a estación. |
| `descripcion` | `TEXT` | No | Descripción no vacía. |
| `fecha_hora_apertura` | `DATETIME(6)` | No | Fecha y hora de apertura. |
| `estado` | `VARCHAR(20)` | No | `ABIERTA`, `EN_CURSO`, `RESUELTA` o `CERRADA`. |
| `empleado_responsable_id` | `BIGINT UNSIGNED` | Sí | FK a `empleado`; responsable vigente opcional. |

### `funcion`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `codigo` | `VARCHAR(40)` | No | Código único y no vacío. |
| `nombre` | `VARCHAR(100)` | No | Nombre no vacío. |

### `asignacion_funcion`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `empleado_id` | `BIGINT UNSIGNED` | No | FK a `empleado`. |
| `funcion_id` | `BIGINT UNSIGNED` | No | FK a `funcion`. |
| `fecha_inicio` | `DATE` | No | Inicio del periodo. |
| `fecha_fin` | `DATE` | Sí | Fin opcional; si existe, no anterior al inicio. |

### Tablas de condiciones de función

Cada `id BIGINT UNSIGNED AUTO_INCREMENT` es PK. `asignacion_id BIGINT UNSIGNED`
es NN, FK a `asignacion_funcion` y UQ (máximo un detalle de ese tipo por asignación).

| Tabla | Columna adicional | Tipo | Nulo | Significado y restricciones |
|---|---|---|---:|---|
| `condiciones_cajero` | `limite_devolucion` | `DECIMAL(12,2)` | No | Límite autorizado; `CHECK >= 0`. |
| `condiciones_expendedor` | `numero_acreditacion` | `VARCHAR(50)` | No | Acreditación no vacía. |
|  | `fecha_caducidad` | `DATE` | No | Caducidad de la acreditación. |
| `condiciones_responsable_tienda` | `presupuesto_autorizado` | `DECIMAL(14,2)` | No | Presupuesto; `CHECK >= 0`. |
| `condiciones_jefe_estacion` | `nivel_autorizacion` | `INT UNSIGNED` | No | Nivel; `CHECK > 0`. |

## Clientes, catálogo y suministro

### `cliente`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `codigo_cliente` | `VARCHAR(30)` | Sí | UQ; obligatorio y no vacío si `registrado=TRUE`, nulo si no registrado. |
| `registrado` | `BOOLEAN` | No | Distingue clientes registrados de compradores anónimos. |
| `nombre` | `VARCHAR(100)` | No | Nombre no vacío. |
| `apellidos` | `VARCHAR(150)` | No | Apellidos no vacíos. |
| `telefono` | `VARCHAR(30)` | Sí | Teléfono opcional. |
| `correo` | `VARCHAR(254)` | Sí | Correo opcional. |
| `lugar_residencia` | `VARCHAR(150)` | Sí | Residencia opcional. |

### `tarjeta_fidelizacion`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `numero_tarjeta` | `VARCHAR(30)` | No | Número único y no vacío. |
| `fecha_emision` | `DATE` | No | Fecha de emisión. |
| `cliente_id` | `BIGINT UNSIGNED` | Sí | FK y UQ; una tarjeta por cliente; `NULL` indica tarjeta libre. |
| `fecha_asignacion` | `DATE` | Sí | Nula si la tarjeta está libre; obligatoria si tiene cliente y no anterior a emisión. |

### `producto`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `gasolinera_id` | `BIGINT UNSIGNED` | No | FK a estación. |
| `referencia_comercial` | `VARCHAR(50)` | No | No vacía; UQ por estación. |
| `descripcion` | `VARCHAR(200)` | No | Descripción no vacía. |
| `precio_venta` | `DECIMAL(12,2)` | No | Precio vigente positivo. |
| `estado_comercializacion` | `VARCHAR(15)` | No | `ACTIVO` o `RETIRADO`. |
| `modalidad` | `VARCHAR(12)` | No | `ENVASADO` o `A_GRANEL`. |
| `formato_envase` | `VARCHAR(60)` | Sí | Debe corresponder a modalidad envasada. |
| `precision_pesada` | `TINYINT UNSIGNED` | Sí | Precisión 0–6 para granel; combinación validada por `CHECK`. |

### `proveedor`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `codigo_interno` | `VARCHAR(30)` | No | Código único y no vacío. |
| `identificacion_fiscal` | `VARCHAR(30)` | No | Identificación fiscal única y no vacía. |
| `razon_social` | `VARCHAR(150)` | No | Razón social no vacía. |
| `telefono` | `VARCHAR(30)` | Sí | Teléfono opcional. |
| `correo` | `VARCHAR(254)` | Sí | Correo opcional. |
| `direccion` | `VARCHAR(255)` | Sí | Dirección opcional. |

### `acuerdo_suministro`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `proveedor_id` | `BIGINT UNSIGNED` | No | FK a `proveedor`. |
| `producto_id` | `BIGINT UNSIGNED` | No | FK a `producto`. |
| `referencia_proveedor` | `VARCHAR(60)` | No | No vacía; UQ dentro del proveedor. |
| `precio_compra` | `DECIMAL(12,2)` | No | Precio positivo. |
| `plazo_entrega_dias` | `SMALLINT UNSIGNED` | No | Plazo expresado en días. |
| — | — | — | UQ compuesta `(proveedor_id, producto_id)`. |

### `historial_precio_producto`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `producto_id` | `BIGINT UNSIGNED` | No | FK a producto. |
| `precio_anterior` | `DECIMAL(12,2)` | No | Precio antes del cambio. |
| `precio_nuevo` | `DECIMAL(12,2)` | No | Precio después del cambio. |
| `fecha_hora` | `DATETIME(6)` | No | Fecha del cambio; la proporciona el trigger. |

## Campañas y ventas de tienda

### `campania_promocional`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `codigo` | `VARCHAR(30)` | No | Código único y no vacío. |
| `nombre` | `VARCHAR(100)` | No | Nombre no vacío. |
| `descripcion` | `TEXT` | No | Descripción no vacía. |
| `fecha_inicio` | `DATE` | No | Inicio de campaña. |
| `fecha_fin` | `DATE` | No | Fin igual o posterior al inicio. |

### `inscripcion_campania`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `campania_id` | `BIGINT UNSIGNED` | No | FK a campaña. |
| `cliente_id` | `BIGINT UNSIGNED` | No | FK a cliente. |
| `fecha_inscripcion` | `DATE` | No | Fecha de inscripción. |
| — | — | — | UQ compuesta `(campania_id, cliente_id)`. |

### `venta_tienda`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `referencia_ticket` | `VARCHAR(50)` | No | Ticket único global y no vacío. |
| `gasolinera_id` | `BIGINT UNSIGNED` | No | FK a estación. |
| `empleado_id` | `BIGINT UNSIGNED` | No | FK a empleado. |
| `cliente_id` | `BIGINT UNSIGNED` | Sí | FK a cliente; `NULL` permite venta anónima. |
| `fecha_hora` | `DATETIME(6)` | No | Momento de venta. |

### `linea_venta_tienda`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `venta_id` | `BIGINT UNSIGNED` | No | FK a venta. |
| `producto_id` | `BIGINT UNSIGNED` | No | FK a producto. |
| `numero_orden` | `INT UNSIGNED` | No | Positivo; UQ dentro de la venta. |
| `cantidad` | `DECIMAL(12,6)` | No | Cantidad positiva; modalidad se valida en Java. |
| `precio_unitario` | `DECIMAL(12,2)` | No | Instantánea del precio cobrado; positivo. |
| `importe` | `DECIMAL(12,2)` | No | Importe de línea; `CHECK >= 0`. |

### `pago_tienda`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `venta_id` | `BIGINT UNSIGNED` | No | FK a venta. |
| `importe` | `DECIMAL(12,2)` | No | Importe positivo. |
| `fecha_hora` | `DATETIME(6)` | No | Momento del cobro. |
| `medio_pago` | `VARCHAR(20)` | No | `EFECTIVO`, `TARJETA`, `TRANSFERENCIA` u `OTRO`. |

### `devolucion_tienda`

| Columna | Tipo SQL | Nulo | Significado y restricciones |
|---|---|---:|---|
| `id` | `BIGINT UNSIGNED` | No | PK autoincremental. |
| `linea_venta_id` | `BIGINT UNSIGNED` | No | FK a la línea devuelta. |
| `cantidad` | `DECIMAL(12,6)` | No | Cantidad positiva. |
| `motivo` | `VARCHAR(255)` | No | Motivo no vacío. |
| `fecha_hora` | `DATETIME(6)` | No | Momento de devolución. |
| `empleado_id` | `BIGINT UNSIGNED` | No | FK a empleado que acepta. |
| `importe_reintegrado` | `DECIMAL(12,2)` | No | Reintegro positivo. |
| `apta_para_volver_a_vender` | `BOOLEAN` | No | Indicador; no actualiza existencias. |

## Tipos y límites compartidos

- `DECIMAL` se corresponde con `BigDecimal` en Java; importes de venta se redondean
  a dos decimales con `HALF_UP`.
- `DATE` corresponde a `LocalDate`; `DATETIME(6)` a `LocalDateTime`.
- Los estados SQL (`VARCHAR` con `CHECK`) se representan mediante enums Java cuando
  existe uno. MySQL conserva como cadenas los códigos del enum.
- Los IDs son `Long` en dominio y los genera MySQL al persistir. Las clases admiten
  `null` antes del alta; todavía no hay mapeador JDBC que asigne el ID generado.
- Las claves técnicas no sustituyen códigos, referencias o números de negocio.
  Los campos y restricciones completos son la autoridad en `01_esquema.sql`.

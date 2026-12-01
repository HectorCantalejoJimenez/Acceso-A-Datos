-- Gasolinera 2.0 - esquema inicial
-- Requiere MySQL 8.0.16 o posterior (CHECK aplicados) y permisos CREATE DATABASE.
-- Ejecucion desde un entorno vacio:
--   1) Ejecutar este archivo completo.
--   2) Ejecutar 02_triggers.sql.
--   3) Ejecutar 03_datos.sql.
--   4) Ejecutar 04_comprobaciones.sql.
-- No ejecutar sobre una base de datos con datos que se quieran conservar.
-- No se eliminan objetos ni se desactivan las claves foraneas. Todas las tablas usan InnoDB.

CREATE DATABASE IF NOT EXISTS gasolinera
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE gasolinera;

CREATE TABLE gasolinera (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre_comercial VARCHAR(100) NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    telefono VARCHAR(30) NULL,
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
    texto_pie VARCHAR(255) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_configuracion_codigo UNIQUE (codigo_configuracion),
    CONSTRAINT uq_configuracion_gasolinera UNIQUE (gasolinera_id),
    CONSTRAINT fk_configuracion_gasolinera FOREIGN KEY (gasolinera_id)
        REFERENCES gasolinera (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_configuracion_siguiente_numero CHECK (siguiente_numero > 0),
    CONSTRAINT chk_configuracion_codigo_no_vacio CHECK (CHAR_LENGTH(TRIM(codigo_configuracion)) > 0),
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
    CONSTRAINT uq_surtidor_numero_gasolinera UNIQUE (gasolinera_id, numero_visible),
    CONSTRAINT fk_surtidor_gasolinera FOREIGN KEY (gasolinera_id)
        REFERENCES gasolinera (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_surtidor_numero_positivo CHECK (numero_visible > 0),
    CONSTRAINT chk_surtidor_codigo_no_vacio CHECK (CHAR_LENGTH(TRIM(codigo_equipo)) > 0),
    CONSTRAINT chk_surtidor_combustible_no_vacio CHECK (CHAR_LENGTH(TRIM(tipo_combustible)) > 0),
    CONSTRAINT chk_surtidor_estado CHECK (estado IN ('EN_SERVICIO', 'AVERIADO'))
) ENGINE = InnoDB;

CREATE TABLE empleado (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    numero_interno VARCHAR(30) NOT NULL,
    documento_identidad VARCHAR(30) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    telefono VARCHAR(30) NULL,
    correo VARCHAR(254) NULL,
    fecha_incorporacion DATE NOT NULL,
    gasolinera_id BIGINT UNSIGNED NOT NULL,
    supervisor_id BIGINT UNSIGNED NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_empleado_numero_interno UNIQUE (numero_interno),
    CONSTRAINT uq_empleado_documento_identidad UNIQUE (documento_identidad),
    CONSTRAINT fk_empleado_gasolinera FOREIGN KEY (gasolinera_id)
        REFERENCES gasolinera (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_empleado_supervisor FOREIGN KEY (supervisor_id)
        REFERENCES empleado (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_empleado_numero_no_vacio CHECK (CHAR_LENGTH(TRIM(numero_interno)) > 0),
    CONSTRAINT chk_empleado_documento_no_vacio CHECK (CHAR_LENGTH(TRIM(documento_identidad)) > 0),
    CONSTRAINT chk_empleado_nombre_no_vacio CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT chk_empleado_no_se_supervisa CHECK (supervisor_id IS NULL OR supervisor_id <> id)
) ENGINE = InnoDB;

CREATE TABLE incidencia_trabajo (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    referencia VARCHAR(50) NOT NULL,
    gasolinera_id BIGINT UNSIGNED NOT NULL,
    descripcion TEXT NOT NULL,
    fecha_hora_apertura DATETIME(6) NOT NULL,
    estado VARCHAR(20) NOT NULL,
    empleado_responsable_id BIGINT UNSIGNED NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_incidencia_referencia UNIQUE (referencia),
    CONSTRAINT fk_incidencia_gasolinera FOREIGN KEY (gasolinera_id)
        REFERENCES gasolinera (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_incidencia_responsable FOREIGN KEY (empleado_responsable_id)
        REFERENCES empleado (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_incidencia_referencia_no_vacia CHECK (CHAR_LENGTH(TRIM(referencia)) > 0),
    CONSTRAINT chk_incidencia_descripcion_no_vacia CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
    CONSTRAINT chk_incidencia_estado CHECK (estado IN ('ABIERTA', 'EN_CURSO', 'RESUELTA', 'CERRADA'))
) ENGINE = InnoDB;

CREATE TABLE funcion (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(40) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_funcion_codigo UNIQUE (codigo),
    CONSTRAINT chk_funcion_codigo_no_vacio CHECK (CHAR_LENGTH(TRIM(codigo)) > 0),
    CONSTRAINT chk_funcion_nombre_no_vacio CHECK (CHAR_LENGTH(TRIM(nombre)) > 0)
) ENGINE = InnoDB;

CREATE TABLE asignacion_funcion (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    empleado_id BIGINT UNSIGNED NOT NULL,
    funcion_id BIGINT UNSIGNED NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_asignacion_empleado FOREIGN KEY (empleado_id)
        REFERENCES empleado (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_asignacion_funcion FOREIGN KEY (funcion_id)
        REFERENCES funcion (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_asignacion_fechas CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio)
) ENGINE = InnoDB;

CREATE TABLE condiciones_cajero (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    asignacion_id BIGINT UNSIGNED NOT NULL,
    limite_devolucion DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_condiciones_cajero_asignacion UNIQUE (asignacion_id),
    CONSTRAINT fk_condiciones_cajero_asignacion FOREIGN KEY (asignacion_id)
        REFERENCES asignacion_funcion (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_condiciones_cajero_limite CHECK (limite_devolucion >= 0)
) ENGINE = InnoDB;

CREATE TABLE condiciones_expendedor (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    asignacion_id BIGINT UNSIGNED NOT NULL,
    numero_acreditacion VARCHAR(50) NOT NULL,
    fecha_caducidad DATE NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_condiciones_expendedor_asignacion UNIQUE (asignacion_id),
    CONSTRAINT fk_condiciones_expendedor_asignacion FOREIGN KEY (asignacion_id)
        REFERENCES asignacion_funcion (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_condiciones_expendedor_acreditacion
        CHECK (CHAR_LENGTH(TRIM(numero_acreditacion)) > 0)
) ENGINE = InnoDB;

CREATE TABLE condiciones_responsable_tienda (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    asignacion_id BIGINT UNSIGNED NOT NULL,
    presupuesto_autorizado DECIMAL(14,2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_condiciones_responsable_asignacion UNIQUE (asignacion_id),
    CONSTRAINT fk_condiciones_responsable_asignacion FOREIGN KEY (asignacion_id)
        REFERENCES asignacion_funcion (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_condiciones_responsable_presupuesto CHECK (presupuesto_autorizado >= 0)
) ENGINE = InnoDB;

CREATE TABLE condiciones_jefe_estacion (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    asignacion_id BIGINT UNSIGNED NOT NULL,
    nivel_autorizacion INT UNSIGNED NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_condiciones_jefe_asignacion UNIQUE (asignacion_id),
    CONSTRAINT fk_condiciones_jefe_asignacion FOREIGN KEY (asignacion_id)
        REFERENCES asignacion_funcion (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_condiciones_jefe_nivel CHECK (nivel_autorizacion > 0)
) ENGINE = InnoDB;

CREATE TABLE cliente (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo_cliente VARCHAR(30) NULL,
    registrado BOOLEAN NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    apellidos VARCHAR(150) NOT NULL,
    telefono VARCHAR(30) NULL,
    correo VARCHAR(254) NULL,
    lugar_residencia VARCHAR(150) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_cliente_codigo UNIQUE (codigo_cliente),
    CONSTRAINT chk_cliente_registro_codigo CHECK (
        (registrado = TRUE AND codigo_cliente IS NOT NULL AND CHAR_LENGTH(TRIM(codigo_cliente)) > 0)
        OR (registrado = FALSE AND codigo_cliente IS NULL)
    ),
    CONSTRAINT chk_cliente_nombre_no_vacio CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT chk_cliente_apellidos_no_vacios CHECK (CHAR_LENGTH(TRIM(apellidos)) > 0)
) ENGINE = InnoDB;

CREATE TABLE tarjeta_fidelizacion (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    numero_tarjeta VARCHAR(30) NOT NULL,
    fecha_emision DATE NOT NULL,
    cliente_id BIGINT UNSIGNED NULL,
    fecha_asignacion DATE NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_tarjeta_numero UNIQUE (numero_tarjeta),
    CONSTRAINT uq_tarjeta_cliente UNIQUE (cliente_id),
    CONSTRAINT fk_tarjeta_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_tarjeta_numero_no_vacio CHECK (CHAR_LENGTH(TRIM(numero_tarjeta)) > 0),
    CONSTRAINT chk_tarjeta_asignacion CHECK (
        (cliente_id IS NULL AND fecha_asignacion IS NULL)
        OR (cliente_id IS NOT NULL AND fecha_asignacion IS NOT NULL)
    ),
    CONSTRAINT chk_tarjeta_fechas CHECK (fecha_asignacion IS NULL OR fecha_asignacion >= fecha_emision)
) ENGINE = InnoDB;

CREATE TABLE producto (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    gasolinera_id BIGINT UNSIGNED NOT NULL,
    referencia_comercial VARCHAR(50) NOT NULL,
    descripcion VARCHAR(200) NOT NULL,
    precio_venta DECIMAL(12,2) NOT NULL,
    estado_comercializacion VARCHAR(15) NOT NULL,
    modalidad VARCHAR(12) NOT NULL,
    formato_envase VARCHAR(60) NULL,
    precision_pesada TINYINT UNSIGNED NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_producto_gasolinera_referencia UNIQUE (gasolinera_id, referencia_comercial),
    CONSTRAINT fk_producto_gasolinera FOREIGN KEY (gasolinera_id)
        REFERENCES gasolinera (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_producto_referencia_no_vacia CHECK (CHAR_LENGTH(TRIM(referencia_comercial)) > 0),
    CONSTRAINT chk_producto_descripcion_no_vacia CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
    CONSTRAINT chk_producto_precio_positivo CHECK (precio_venta > 0),
    CONSTRAINT chk_producto_estado CHECK (estado_comercializacion IN ('ACTIVO', 'RETIRADO')),
    CONSTRAINT chk_producto_modalidad CHECK (
        (modalidad = 'ENVASADO'
            AND formato_envase IS NOT NULL
            AND CHAR_LENGTH(TRIM(formato_envase)) > 0
            AND precision_pesada IS NULL)
        OR
        (modalidad = 'A_GRANEL'
            AND formato_envase IS NULL
            AND precision_pesada IS NOT NULL
            AND precision_pesada BETWEEN 0 AND 6)
    )
) ENGINE = InnoDB;

CREATE TABLE proveedor (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo_interno VARCHAR(30) NOT NULL,
    identificacion_fiscal VARCHAR(30) NOT NULL,
    razon_social VARCHAR(150) NOT NULL,
    telefono VARCHAR(30) NULL,
    correo VARCHAR(254) NULL,
    direccion VARCHAR(255) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_proveedor_codigo_interno UNIQUE (codigo_interno),
    CONSTRAINT uq_proveedor_identificacion_fiscal UNIQUE (identificacion_fiscal),
    CONSTRAINT chk_proveedor_codigo_no_vacio CHECK (CHAR_LENGTH(TRIM(codigo_interno)) > 0),
    CONSTRAINT chk_proveedor_identificacion_no_vacia CHECK (CHAR_LENGTH(TRIM(identificacion_fiscal)) > 0),
    CONSTRAINT chk_proveedor_razon_social_no_vacia CHECK (CHAR_LENGTH(TRIM(razon_social)) > 0)
) ENGINE = InnoDB;

CREATE TABLE acuerdo_suministro (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    proveedor_id BIGINT UNSIGNED NOT NULL,
    producto_id BIGINT UNSIGNED NOT NULL,
    referencia_proveedor VARCHAR(60) NOT NULL,
    precio_compra DECIMAL(12,2) NOT NULL,
    plazo_entrega_dias SMALLINT UNSIGNED NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_acuerdo_proveedor_producto UNIQUE (proveedor_id, producto_id),
    CONSTRAINT uq_acuerdo_proveedor_referencia UNIQUE (proveedor_id, referencia_proveedor),
    CONSTRAINT fk_acuerdo_proveedor FOREIGN KEY (proveedor_id)
        REFERENCES proveedor (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_acuerdo_producto FOREIGN KEY (producto_id)
        REFERENCES producto (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_acuerdo_referencia_no_vacia CHECK (CHAR_LENGTH(TRIM(referencia_proveedor)) > 0),
    CONSTRAINT chk_acuerdo_precio_compra_positivo CHECK (precio_compra > 0)
) ENGINE = InnoDB;

CREATE TABLE historial_precio_producto (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    producto_id BIGINT UNSIGNED NOT NULL,
    precio_anterior DECIMAL(12,2) NOT NULL,
    precio_nuevo DECIMAL(12,2) NOT NULL,
    fecha_hora DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_historial_precio_producto FOREIGN KEY (producto_id)
        REFERENCES producto (id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE campania_promocional (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    descripcion TEXT NOT NULL,
    fecha_inicio DATE NOT NULL,
    fecha_fin DATE NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_campania_codigo UNIQUE (codigo),
    CONSTRAINT chk_campania_codigo_no_vacio CHECK (CHAR_LENGTH(TRIM(codigo)) > 0),
    CONSTRAINT chk_campania_nombre_no_vacio CHECK (CHAR_LENGTH(TRIM(nombre)) > 0),
    CONSTRAINT chk_campania_descripcion_no_vacia CHECK (CHAR_LENGTH(TRIM(descripcion)) > 0),
    CONSTRAINT chk_campania_fechas CHECK (fecha_fin >= fecha_inicio)
) ENGINE = InnoDB;

CREATE TABLE inscripcion_campania (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    campania_id BIGINT UNSIGNED NOT NULL,
    cliente_id BIGINT UNSIGNED NOT NULL,
    fecha_inscripcion DATE NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_inscripcion_campania_cliente UNIQUE (campania_id, cliente_id),
    CONSTRAINT fk_inscripcion_campania FOREIGN KEY (campania_id)
        REFERENCES campania_promocional (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_inscripcion_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente (id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB;

CREATE TABLE venta_tienda (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    referencia_ticket VARCHAR(50) NOT NULL,
    gasolinera_id BIGINT UNSIGNED NOT NULL,
    empleado_id BIGINT UNSIGNED NOT NULL,
    cliente_id BIGINT UNSIGNED NULL,
    fecha_hora DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_venta_ticket UNIQUE (referencia_ticket),
    CONSTRAINT fk_venta_gasolinera FOREIGN KEY (gasolinera_id)
        REFERENCES gasolinera (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_venta_empleado FOREIGN KEY (empleado_id)
        REFERENCES empleado (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_venta_cliente FOREIGN KEY (cliente_id)
        REFERENCES cliente (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_venta_ticket_no_vacio CHECK (CHAR_LENGTH(TRIM(referencia_ticket)) > 0)
) ENGINE = InnoDB;

CREATE TABLE linea_venta_tienda (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    venta_id BIGINT UNSIGNED NOT NULL,
    producto_id BIGINT UNSIGNED NOT NULL,
    numero_orden INT UNSIGNED NOT NULL,
    cantidad DECIMAL(12,6) NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    importe DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_linea_venta_orden UNIQUE (venta_id, numero_orden),
    CONSTRAINT fk_linea_venta FOREIGN KEY (venta_id)
        REFERENCES venta_tienda (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_linea_producto FOREIGN KEY (producto_id)
        REFERENCES producto (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_linea_orden_positiva CHECK (numero_orden > 0),
    CONSTRAINT chk_linea_cantidad_positiva CHECK (cantidad > 0),
    CONSTRAINT chk_linea_precio_positivo CHECK (precio_unitario > 0),
    CONSTRAINT chk_linea_importe_no_negativo CHECK (importe >= 0)
) ENGINE = InnoDB;

CREATE TABLE pago_tienda (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    venta_id BIGINT UNSIGNED NOT NULL,
    importe DECIMAL(12,2) NOT NULL,
    fecha_hora DATETIME(6) NOT NULL,
    medio_pago VARCHAR(20) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_pago_venta FOREIGN KEY (venta_id)
        REFERENCES venta_tienda (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_pago_importe_positivo CHECK (importe > 0),
    CONSTRAINT chk_pago_medio CHECK (medio_pago IN ('EFECTIVO', 'TARJETA', 'TRANSFERENCIA', 'OTRO'))
) ENGINE = InnoDB;

CREATE TABLE devolucion_tienda (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    linea_venta_id BIGINT UNSIGNED NOT NULL,
    cantidad DECIMAL(12,6) NOT NULL,
    motivo VARCHAR(255) NOT NULL,
    fecha_hora DATETIME(6) NOT NULL,
    empleado_id BIGINT UNSIGNED NOT NULL,
    importe_reintegrado DECIMAL(12,2) NOT NULL,
    apta_para_volver_a_vender BOOLEAN NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_devolucion_linea FOREIGN KEY (linea_venta_id)
        REFERENCES linea_venta_tienda (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_devolucion_empleado FOREIGN KEY (empleado_id)
        REFERENCES empleado (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT chk_devolucion_cantidad_positiva CHECK (cantidad > 0),
    CONSTRAINT chk_devolucion_importe_positivo CHECK (importe_reintegrado > 0),
    CONSTRAINT chk_devolucion_motivo_no_vacio CHECK (CHAR_LENGTH(TRIM(motivo)) > 0),
    CONSTRAINT chk_devolucion_apta_reventa CHECK (apta_para_volver_a_vender IN (0, 1))
) ENGINE = InnoDB;

-- Las relaciones son restrictivas; no se usan cascadas ni SET FOREIGN_KEY_CHECKS.

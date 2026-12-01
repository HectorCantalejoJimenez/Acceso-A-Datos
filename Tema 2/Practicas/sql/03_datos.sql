-- Gasolinera 2.0 - datos de demostracion coherentes.
-- Ejecutar solo despues de 01_esquema.sql y 02_triggers.sql, sobre la base vacia creada por 01.
-- Se asignan IDs explicitos para que 04_comprobaciones.sql sea reproducible; las columnas siguen
-- siendo AUTO_INCREMENT y las siguientes altas generaran IDs posteriores.
-- Todas las claves foraneas permanecen activas. No volver a ejecutar sin vaciar la base de forma
-- controlada (las restricciones UNIQUE rechazaran duplicados).

USE gasolinera;
START TRANSACTION;

INSERT INTO gasolinera
    (id, codigo, nombre_comercial, direccion, telefono, fecha_apertura)
VALUES
    (1, 'EST-001', 'Estacion Centro', 'Av. del Centro 10, Madrid', '910000001', '2018-03-01'),
    (2, 'EST-002', 'Estacion Norte', 'Calle Norte 25, Madrid', '910000002', '2019-06-15'),
    (3, 'EST-003', 'Estacion Sur', 'Av. Andalucia 80, Sevilla', '950000003', '2020-02-20'),
    (4, 'EST-004', 'Estacion Este', 'Calle del Rio 14, Valencia', '960000004', '2021-09-10'),
    (5, 'EST-005', 'Estacion Oeste', 'Carretera Oeste km 4, Toledo', '925000005', '2022-04-05');

INSERT INTO configuracion_facturacion
    (id, codigo_configuracion, gasolinera_id, serie_ticket, siguiente_numero, texto_pie)
VALUES
    (1, 'CFG-001', 1, 'CEN', 101, 'Gracias por su visita'),
    (2, 'CFG-002', 2, 'NOR', 201, 'Conserve su ticket'),
    (3, 'CFG-003', 3, 'SUR', 301, 'Atencion todos los dias'),
    (4, 'CFG-004', 4, 'EST', 401, 'Gracias por repostar'),
    (5, 'CFG-005', 5, 'OES', 501, 'Vuelva pronto');

INSERT INTO surtidor
    (id, codigo_equipo, numero_visible, tipo_combustible, estado, gasolinera_id)
VALUES
    (1, 'EQ-CEN-01', 1, 'GASOLINA_95', 'EN_SERVICIO', 1),
    (2, 'EQ-CEN-02', 2, 'DIESEL', 'EN_SERVICIO', 1),
    (3, 'EQ-NOR-01', 1, 'GASOLINA_95', 'EN_SERVICIO', 2),
    (4, 'EQ-SUR-01', 1, 'DIESEL', 'AVERIADO', 3),
    (5, 'EQ-EST-01', 1, 'GASOLINA_98', 'EN_SERVICIO', 4),
    (6, 'EQ-OES-01', 1, 'DIESEL', 'EN_SERVICIO', 5);

-- Primero se insertan supervisores; despues, sus dependientes.
INSERT INTO empleado
    (id, numero_interno, documento_identidad, nombre, telefono, correo, fecha_incorporacion, gasolinera_id, supervisor_id)
VALUES
    (1, 'EMP-001', '11111111A', 'Ana Martin', '600100001', 'ana@example.test', '2018-03-05', 1, NULL),
    (4, 'EMP-004', '44444444D', 'Diego Ruiz', '600100004', 'diego@example.test', '2019-06-20', 2, NULL),
    (6, 'EMP-006', '66666666F', 'Fatima Leon', '600100006', 'fatima@example.test', '2020-03-01', 3, NULL),
    (8, 'EMP-008', '88888888H', 'Hugo Vega', '600100008', 'hugo@example.test', '2021-09-15', 4, NULL),
    (9, 'EMP-009', '99999999J', 'Irene Gil', '600100009', 'irene@example.test', '2022-04-10', 5, NULL);

INSERT INTO empleado
    (id, numero_interno, documento_identidad, nombre, telefono, correo, fecha_incorporacion, gasolinera_id, supervisor_id)
VALUES
    (2, 'EMP-002', '22222222B', 'Bruno Perez', '600100002', 'bruno@example.test', '2019-01-10', 1, 1),
    (3, 'EMP-003', '33333333C', 'Carla Soto', '600100003', 'carla@example.test', '2021-05-12', 1, 1),
    (5, 'EMP-005', '55555555E', 'Elena Mora', '600100005', 'elena@example.test', '2020-01-08', 2, 4),
    (7, 'EMP-007', '77777777G', 'Gonzalo Rey', '600100007', 'gonzalo@example.test', '2022-02-02', 3, 6),
    (10, 'EMP-010', '10101010K', 'Javier Sol', '600100010', 'javier@example.test', '2023-01-09', 5, 9);

INSERT INTO incidencia_trabajo
    (id, referencia, gasolinera_id, descripcion, fecha_hora_apertura, estado, empleado_responsable_id)
VALUES
    (1, 'INC-001', 1, 'Revision preventiva del cuadro electrico', '2025-01-12 08:30:00', 'EN_CURSO', 1),
    (2, 'INC-002', 1, 'Limpieza de derrame en zona de surtidores', '2025-02-02 11:15:00', 'ABIERTA', NULL),
    (3, 'INC-003', 2, 'Ajuste de caja registradora', '2025-03-18 17:05:00', 'RESUELTA', 5),
    (4, 'INC-004', 3, 'Sustitucion de manguera danada', '2025-04-07 09:00:00', 'ABIERTA', NULL),
    (5, 'INC-005', 4, 'Revision de camara frigorifica', '2025-05-21 13:20:00', 'EN_CURSO', 8);

INSERT INTO funcion (id, codigo, nombre)
VALUES
    (1, 'CAJERO', 'Cajero'),
    (2, 'EXPENDEDOR', 'Expendedor'),
    (3, 'RESPONSABLE_TIENDA', 'Responsable de tienda'),
    (4, 'JEFE_ESTACION', 'Jefe de estacion');

-- Bruno acumula dos funciones vigentes; Carla y Fatima no tienen ninguna.
-- Gonzalo cerro una asignacion y recupero despues esa misma funcion, sin solapamiento.
INSERT INTO asignacion_funcion (id, empleado_id, funcion_id, fecha_inicio, fecha_fin)
VALUES
    (1, 2, 1, '2024-01-01', NULL),
    (2, 2, 2, '2024-06-01', NULL),
    (3, 5, 1, '2023-03-01', NULL),
    (4, 5, 2, '2024-02-01', NULL),
    (5, 7, 2, '2023-01-01', '2024-12-31'),
    (6, 7, 2, '2025-03-01', NULL),
    (7, 8, 4, '2022-01-01', NULL),
    (8, 9, 1, '2022-05-01', NULL),
    (9, 10, 1, '2023-02-01', NULL),
    (10, 4, 3, '2020-01-01', NULL);

INSERT INTO condiciones_cajero (id, asignacion_id, limite_devolucion)
VALUES
    (1, 1, 150.00),
    (2, 3, 100.00),
    (3, 8, 80.00),
    (4, 9, 80.00);

INSERT INTO condiciones_expendedor (id, asignacion_id, numero_acreditacion, fecha_caducidad)
VALUES
    (1, 2, 'ACR-BRU-2024', '2027-12-31'),
    (2, 4, 'ACR-ELN-2023', '2027-06-30'),
    (3, 5, 'ACR-GON-2023', '2026-12-31'),
    (4, 6, 'ACR-GON-2025', '2028-03-01');

INSERT INTO condiciones_responsable_tienda (id, asignacion_id, presupuesto_autorizado)
VALUES (1, 10, 2500.00);

INSERT INTO condiciones_jefe_estacion (id, asignacion_id, nivel_autorizacion)
VALUES (1, 7, 3);

INSERT INTO cliente
    (id, codigo_cliente, registrado, nombre, apellidos, telefono, correo, lugar_residencia)
VALUES
    (1, 'CLI-001', TRUE, 'Lucia', 'Garcia Lopez', '611000001', 'lucia@example.test', 'Madrid'),
    (2, 'CLI-002', TRUE, 'Mateo', 'Sanchez Ruiz', '611000002', 'mateo@example.test', 'Madrid'),
    (3, NULL, FALSE, 'Nora', 'Diaz Alba', NULL, NULL, 'Madrid'),
    (4, 'CLI-004', TRUE, 'Pablo', 'Martin Gil', '611000004', 'pablo@example.test', 'Sevilla'),
    (5, 'CLI-005', TRUE, 'Sara', 'Lopez Vega', '611000005', 'sara@example.test', 'Valencia'),
    (6, NULL, FALSE, 'Teo', 'Mora Leon', NULL, NULL, NULL),
    (7, 'CLI-007', TRUE, 'Vera', 'Rey Soto', '611000007', 'vera@example.test', 'Toledo');

-- Hay tarjetas asignadas a clientes con/sin tarjeta y varias tarjetas libres.
INSERT INTO tarjeta_fidelizacion
    (id, numero_tarjeta, fecha_emision, cliente_id, fecha_asignacion)
VALUES
    (1, 'FID-0001', '2024-01-10', 1, '2024-01-12'),
    (2, 'FID-0002', '2024-02-10', 4, '2024-02-11'),
    (3, 'FID-0003', '2024-03-10', 5, '2024-03-12'),
    (4, 'FID-0004', '2024-04-10', NULL, NULL),
    (5, 'FID-0005', '2024-05-10', NULL, NULL),
    (6, 'FID-0006', '2024-06-10', NULL, NULL);

-- Dos productos por estacion; se incluyen modalidades envasada y a granel en todas.
INSERT INTO producto
    (id, gasolinera_id, referencia_comercial, descripcion, precio_venta,
     estado_comercializacion, modalidad, formato_envase, precision_pesada)
VALUES
    (1, 1, 'ACE-1L', 'Aceite de motor 1 litro', 12.50, 'ACTIVO', 'ENVASADO', 'Botella 1 L', NULL),
    (2, 1, 'LIM-KG', 'Limpiaparabrisas a granel', 6.20, 'ACTIVO', 'A_GRANEL', NULL, 3),
    (3, 2, 'SNK-01', 'Barrita energetica', 3.40, 'ACTIVO', 'ENVASADO', 'Unidad', NULL),
    (4, 2, 'FRU-KG', 'Frutos secos a granel', 14.00, 'ACTIVO', 'A_GRANEL', NULL, 3),
    (5, 3, 'AGU-05', 'Agua mineral 500 ml', 2.50, 'ACTIVO', 'ENVASADO', 'Botella 500 ml', NULL),
    (6, 3, 'CAF-KG', 'Cafe en grano a granel', 4.25, 'ACTIVO', 'A_GRANEL', NULL, 3),
    (7, 4, 'BEB-01', 'Bebida isotónica', 5.50, 'ACTIVO', 'ENVASADO', 'Botella 750 ml', NULL),
    (8, 4, 'LEG-KG', 'Legumbres a granel', 8.00, 'ACTIVO', 'A_GRANEL', NULL, 3),
    (9, 5, 'KIT-01', 'Kit de emergencia vial', 9.90, 'ACTIVO', 'ENVASADO', 'Paquete', NULL),
    (10, 5, 'CAR-KG', 'Caramelos a granel', 3.80, 'ACTIVO', 'A_GRANEL', NULL, 3);

INSERT INTO proveedor
    (id, codigo_interno, identificacion_fiscal, razon_social, telefono, correo, direccion)
VALUES
    (1, 'PROV-001', 'B10000001', 'Suministros Centro SL', '910200001', 'ventas1@example.test', 'Madrid'),
    (2, 'PROV-002', 'B10000002', 'Distribuciones Norte SL', '910200002', 'ventas2@example.test', 'Madrid'),
    (3, 'PROV-003', 'B10000003', 'Alimentacion Sur SL', '950200003', 'ventas3@example.test', 'Sevilla'),
    (4, 'PROV-004', 'B10000004', 'Logistica Este SL', '960200004', 'ventas4@example.test', 'Valencia'),
    (5, 'PROV-005', 'B10000005', 'Comercial Oeste SL', '925200005', 'ventas5@example.test', 'Toledo');

-- Relacion muchos-a-muchos: ningun proveedor ni producto queda aislado.
INSERT INTO acuerdo_suministro
    (id, proveedor_id, producto_id, referencia_proveedor, precio_compra, plazo_entrega_dias)
VALUES
    (1, 1, 1, 'SC-ACE-1L', 8.20, 2),
    (2, 1, 2, 'SC-LIM-KG', 3.10, 2),
    (3, 1, 10, 'SC-CAR-KG', 1.80, 3),
    (4, 2, 2, 'DN-LIM-02', 3.00, 1),
    (5, 2, 3, 'DN-SNK-01', 1.75, 1),
    (6, 2, 4, 'DN-FRU-KG', 8.50, 2),
    (7, 3, 4, 'AS-FRU-04', 8.20, 2),
    (8, 3, 5, 'AS-AGU-05', 1.10, 1),
    (9, 3, 6, 'AS-CAF-KG', 2.70, 2),
    (10, 4, 6, 'LE-CAF-06', 2.65, 1),
    (11, 4, 7, 'LE-BEB-01', 3.20, 2),
    (12, 4, 8, 'LE-LEG-KG', 4.60, 2),
    (13, 5, 8, 'CO-LEG-08', 4.40, 3),
    (14, 5, 9, 'CO-KIT-01', 6.00, 4),
    (15, 5, 10, 'CO-CAR-10', 1.75, 3);

INSERT INTO campania_promocional
    (id, codigo, nombre, descripcion, fecha_inicio, fecha_fin)
VALUES
    (1, 'CAM-001', 'Bienvenida', 'Promocion para nuevos clientes registrados.', '2025-01-01', '2026-12-31'),
    (2, 'CAM-002', 'Ruta segura', 'Articulos seleccionados para viajar con seguridad.', '2025-03-01', '2026-09-30'),
    (3, 'CAM-003', 'Compra local', 'Campania de comercios y productos locales.', '2025-04-01', '2026-10-31'),
    (4, 'CAM-004', 'Verano', 'Promocion estacional de verano.', '2025-06-01', '2026-08-31'),
    (5, 'CAM-005', 'Sin participantes', 'Campania de ejemplo sin clientes inscritos.', '2025-07-01', '2026-07-31');

INSERT INTO inscripcion_campania (id, campania_id, cliente_id, fecha_inscripcion)
VALUES
    (1, 1, 1, '2025-01-12'),
    (2, 1, 2, '2025-02-04'),
    (3, 2, 4, '2025-03-10'),
    (4, 3, 5, '2025-04-15');

INSERT INTO venta_tienda
    (id, referencia_ticket, gasolinera_id, empleado_id, cliente_id, fecha_hora)
VALUES
    (1, 'CEN-2025-001', 1, 2, 1, '2025-05-10 10:15:00'),
    (2, 'NOR-2025-001', 2, 5, 2, '2025-05-11 12:25:00'),
    (3, 'SUR-2025-001', 3, 7, 3, '2025-05-12 15:40:00'),
    (4, 'EST-2025-001', 4, 8, NULL, '2025-05-13 09:05:00'),
    (5, 'OES-2025-001', 5, 10, 7, '2025-05-14 18:20:00');

-- Diez lineas en cinco tickets y cinco estaciones. Precio/importe son instantaneas del momento.
INSERT INTO linea_venta_tienda
    (id, venta_id, producto_id, numero_orden, cantidad, precio_unitario, importe)
VALUES
    (1, 1, 1, 1, 4.000000, 12.50, 50.00),
    (2, 1, 2, 2, 1.500000, 6.20, 9.30),
    (3, 2, 3, 1, 2.000000, 3.40, 6.80),
    (4, 2, 4, 2, 0.500000, 14.00, 7.00),
    (5, 3, 5, 1, 3.000000, 2.50, 7.50),
    (6, 3, 6, 2, 2.200000, 4.25, 9.35),
    (7, 4, 7, 1, 1.000000, 5.50, 5.50),
    (8, 4, 8, 2, 1.250000, 8.00, 10.00),
    (9, 5, 9, 1, 2.000000, 9.90, 19.80),
    (10, 5, 10, 2, 2.250000, 3.80, 8.55);

-- Cobros exactos de los cinco tickets; varios se liquidan con mas de un medio/pago.
INSERT INTO pago_tienda (id, venta_id, importe, fecha_hora, medio_pago)
VALUES
    (1, 1, 25.00, '2025-05-10 10:16:00', 'EFECTIVO'),
    (2, 1, 34.30, '2025-05-10 10:17:00', 'TARJETA'),
    (3, 2, 5.00, '2025-05-11 12:26:00', 'EFECTIVO'),
    (4, 2, 8.80, '2025-05-11 12:27:00', 'TARJETA'),
    (5, 3, 16.85, '2025-05-12 15:42:00', 'TARJETA'),
    (6, 4, 10.00, '2025-05-13 09:06:00', 'EFECTIVO'),
    (7, 4, 5.50, '2025-05-13 09:07:00', 'OTRO'),
    (8, 5, 28.35, '2025-05-14 18:22:00', 'TRANSFERENCIA');

-- Dos devoluciones parciales sucesivas sobre la misma linea (4 unidades compradas).
-- Cantidad acumulada devuelta=3 y reintegro acumulado=37.50 de 50.00.
INSERT INTO devolucion_tienda
    (id, linea_venta_id, cantidad, motivo, fecha_hora, empleado_id, importe_reintegrado, apta_para_volver_a_vender)
VALUES
    (1, 1, 1.000000, 'Envase danado - primera devolucion parcial', '2025-05-12 11:00:00', 2, 12.50, FALSE),
    (2, 1, 2.000000, 'Devolucion parcial posterior', '2025-05-13 11:30:00', 2, 25.00, TRUE);

COMMIT;

-- Comprobacion visual resumida: debe haber 5 estaciones, 10 empleados, 7 clientes,
-- 10 productos, 5 proveedores, 5 campanias, 5 ventas y 10 lineas.
SELECT
    (SELECT COUNT(*) FROM gasolinera) AS estaciones,
    (SELECT COUNT(*) FROM empleado) AS empleados,
    (SELECT COUNT(*) FROM cliente) AS clientes,
    (SELECT COUNT(*) FROM producto) AS productos,
    (SELECT COUNT(*) FROM proveedor) AS proveedores,
    (SELECT COUNT(*) FROM campania_promocional) AS campanias,
    (SELECT COUNT(*) FROM venta_tienda) AS ventas,
    (SELECT COUNT(*) FROM linea_venta_tienda) AS lineas;

-- Gasolinera 2.0 - consultas de comprobacion y pruebas del trigger.
-- Ejecutar despues de 01_esquema.sql, 02_triggers.sql y 03_datos.sql.
-- Las pruebas transaccionales terminan con ROLLBACK: dejan intactos el catalogo y su historial.
-- Nunca se desactivan las claves foraneas.

USE gasolinera;

-- 1) Recuento de datos de ejemplo. Esperado: 5 estaciones, 10 empleados, 7 clientes,
-- 6 tarjetas, 10 productos, 5 proveedores, 15 acuerdos, 5 campanias, 5 ventas y 10 lineas.
SELECT
    (SELECT COUNT(*) FROM gasolinera) AS estaciones,
    (SELECT COUNT(*) FROM empleado) AS empleados,
    (SELECT COUNT(*) FROM cliente) AS clientes,
    (SELECT COUNT(*) FROM tarjeta_fidelizacion) AS tarjetas,
    (SELECT COUNT(*) FROM producto) AS productos,
    (SELECT COUNT(*) FROM proveedor) AS proveedores,
    (SELECT COUNT(*) FROM acuerdo_suministro) AS acuerdos,
    (SELECT COUNT(*) FROM campania_promocional) AS campanias,
    (SELECT COUNT(*) FROM venta_tienda) AS ventas,
    (SELECT COUNT(*) FROM linea_venta_tienda) AS lineas;

-- 2) Distribucion: sin supervisor, multiasignaciones, empleados sin funcion y recuperacion de rol.
-- Esperado: EMP-001 supervisa a 2; EMP-002 tiene 2 funciones simultaneas;
-- EMP-003 no tiene asignaciones; EMP-007 tiene una funcion historica cerrada y otra vigente.
SELECT supervisor.numero_interno AS supervisor, COUNT(*) AS subordinados
FROM empleado AS dependiente
JOIN empleado AS supervisor ON supervisor.id = dependiente.supervisor_id
GROUP BY supervisor.id, supervisor.numero_interno
ORDER BY supervisor.id;

SELECT e.numero_interno, COUNT(af.id) AS funciones_vigentes
FROM empleado AS e
LEFT JOIN asignacion_funcion AS af
    ON af.empleado_id = e.id
   AND (af.fecha_fin IS NULL OR af.fecha_fin >= CURRENT_DATE)
GROUP BY e.id, e.numero_interno
ORDER BY e.id;

-- 3) Ningun proveedor ni producto debe quedar sin acuerdo.
-- Esperado: ambas consultas devuelven cero filas.
SELECT p.id, p.codigo_interno
FROM proveedor AS p
LEFT JOIN acuerdo_suministro AS a ON a.proveedor_id = p.id
WHERE a.id IS NULL;

SELECT pr.id, pr.referencia_comercial
FROM producto AS pr
LEFT JOIN acuerdo_suministro AS a ON a.producto_id = pr.id
WHERE a.id IS NULL;

-- 4) Inscripciones, incidencias y ventas.
-- Esperado: CAM-005 tiene cero inscritos; existe al menos un cliente sin tarjeta/campania;
-- INC-002 e INC-004 no tienen responsable; CEN-2025-001 es venta identificada y EST-2025-001 anonima.
SELECT c.codigo, COUNT(i.id) AS inscritos
FROM campania_promocional AS c
LEFT JOIN inscripcion_campania AS i ON i.campania_id = c.id
GROUP BY c.id, c.codigo
ORDER BY c.id;

SELECT c.id, c.codigo_cliente, c.registrado
FROM cliente AS c
LEFT JOIN tarjeta_fidelizacion AS t ON t.cliente_id = c.id
LEFT JOIN inscripcion_campania AS i ON i.cliente_id = c.id
WHERE t.id IS NULL AND i.id IS NULL
ORDER BY c.id;

SELECT referencia, empleado_responsable_id
FROM incidencia_trabajo
ORDER BY id;

SELECT referencia_ticket, gasolinera_id, cliente_id
FROM venta_tienda
ORDER BY id;

-- 5) Totales y pagos. Esperado: pagos = total en los cinco tickets, todos PAGADA.
SELECT
    v.referencia_ticket,
    COALESCE(l.total_venta, 0.00) AS total_venta,
    COALESCE(p.total_pagado, 0.00) AS total_pagado,
    CASE
        WHEN COALESCE(l.total_venta, 0.00) = COALESCE(p.total_pagado, 0.00)
            THEN 'PAGADA'
        ELSE 'PENDIENTE'
    END AS estado_calculado
FROM venta_tienda AS v
LEFT JOIN (
    SELECT venta_id, SUM(importe) AS total_venta
    FROM linea_venta_tienda
    GROUP BY venta_id
) AS l ON l.venta_id = v.id
LEFT JOIN (
    SELECT venta_id, SUM(importe) AS total_pagado
    FROM pago_tienda
    GROUP BY venta_id
) AS p ON p.venta_id = v.id
ORDER BY v.id;

-- 6) Devoluciones sucesivas de la primera linea.
-- Esperado: compradas=4, devueltas=3, reintegrado=37.50; ninguno supera el original.
SELECT
    lv.id AS linea_id,
    lv.cantidad AS cantidad_comprada,
    COALESCE(SUM(d.cantidad), 0) AS cantidad_devuelta,
    lv.importe AS importe_original,
    COALESCE(SUM(d.importe_reintegrado), 0.00) AS importe_reintegrado
FROM linea_venta_tienda AS lv
LEFT JOIN devolucion_tienda AS d ON d.linea_venta_id = lv.id
WHERE lv.id = 1
GROUP BY lv.id, lv.cantidad, lv.importe;

-- 7) Prueba del historial: cambio real = 1 fila; mismo precio/descripcion = 0 filas nuevas.
-- La venta anterior queda intacta: la linea 1 conserva precio_unitario=12.50 e importe=50.00
-- aun durante el cambio de precio vigente del catalogo.
SET @precio_inicial := (SELECT precio_venta FROM producto WHERE id = 1);
SET @historial_inicial := (
    SELECT COUNT(*) FROM historial_precio_producto WHERE producto_id = 1
);

START TRANSACTION;
UPDATE producto
SET precio_venta = precio_venta + 0.25
WHERE id = 1;

SELECT
    (SELECT COUNT(*) FROM historial_precio_producto WHERE producto_id = 1)
        - @historial_inicial AS filas_por_cambio_real;
-- Esperado: 1.

UPDATE producto
SET precio_venta = precio_venta
WHERE id = 1;
SELECT
    (SELECT COUNT(*) FROM historial_precio_producto WHERE producto_id = 1)
        - @historial_inicial AS filas_por_mismo_precio;
-- Esperado: sigue siendo 1.

UPDATE producto
SET descripcion = CONCAT(descripcion, ' - prueba temporal')
WHERE id = 1;
SELECT
    (SELECT COUNT(*) FROM historial_precio_producto WHERE producto_id = 1)
        - @historial_inicial AS filas_por_cambio_descripcion;
-- Esperado: sigue siendo 1.

SELECT precio_unitario, importe
FROM linea_venta_tienda
WHERE id = 1;
-- Esperado: 12.50 y 50.00; la venta historica no cambia con el catalogo.
ROLLBACK;

SELECT
    (SELECT precio_venta FROM producto WHERE id = 1) AS precio_restaurado,
    @precio_inicial AS precio_inicial,
    (SELECT COUNT(*) FROM historial_precio_producto WHERE producto_id = 1)
        - @historial_inicial AS filas_persistidas;
-- Esperado: precio_restaurado=precio_inicial y filas_persistidas=0.

-- 8) Prueba explicita de atomicidad: el ROLLBACK revierte tanto el nuevo precio como su historial.
SET @precio_antes_rollback := (SELECT precio_venta FROM producto WHERE id = 1);
SET @historial_antes_rollback := (
    SELECT COUNT(*) FROM historial_precio_producto WHERE producto_id = 1
);
START TRANSACTION;
UPDATE producto
SET precio_venta = precio_venta + 1.00
WHERE id = 1;
SELECT
    (SELECT precio_venta FROM producto WHERE id = 1) AS precio_dentro_transaccion,
    (SELECT COUNT(*) FROM historial_precio_producto WHERE producto_id = 1)
        - @historial_antes_rollback AS historial_dentro_transaccion;
-- Esperado dentro de la transaccion: precio +1.00 e historial_dentro_transaccion=1.
ROLLBACK;
SELECT
    (SELECT precio_venta FROM producto WHERE id = 1) AS precio_despues_rollback,
    @precio_antes_rollback AS precio_original,
    (SELECT COUNT(*) FROM historial_precio_producto WHERE producto_id = 1)
        - @historial_antes_rollback AS historial_despues_rollback;
-- Esperado: precio_despues_rollback=precio_original e historial_despues_rollback=0.

-- 9) Errores provocados deliberadamente: NO ejecutar en la corrida normal.
-- Ejecutar cada sentencia por separado en una sesion de pruebas, confirmar el error y no continuar
-- con otras instrucciones de esa misma prueba hasta que el cliente SQL haya mostrado el resultado.
--
-- Duplicado de codigo de cliente: se espera ERROR 1062 (uq_cliente_codigo).
-- INSERT INTO cliente (codigo_cliente, registrado, nombre, apellidos)
-- VALUES ('CLI-001', TRUE, 'Duplicado', 'De prueba');
--
-- Referencia inexistente: se espera ERROR 1452 (FK de producto hacia gasolinera).
-- INSERT INTO producto
--     (gasolinera_id, referencia_comercial, descripcion, precio_venta,
--      estado_comercializacion, modalidad, formato_envase, precision_pesada)
-- VALUES
--     (999999, 'PRUEBA-FK', 'Producto con estacion inexistente', 1.00,
--      'ACTIVO', 'ENVASADO', 'Unidad', NULL);
--
-- Una tarjeta con cliente_id inexistente tambien debe ser rechazada por su FK.
-- No se debe poner FOREIGN_KEY_CHECKS a 0 ni borrar/recrear claves para ejecutar estas pruebas.

-- 10) Limites conocidos: quedan para la fase de validacion de dominio/transacciones.
-- SQL (PK/UNIQUE/FK/CHECK) no exige al menos un surtidor por estacion ni una linea por venta;
-- tampoco garantiza que un proveedor/producto conserve algun acuerdo, que el inscrito sea registrado,
-- que empleado/incidencia/producto/venta pertenezcan a la misma estacion, ni que una jerarquia no
-- tenga ciclos indirectos. Tampoco impide solapamientos de funciones ni verifica que cada asignacion
-- tenga exactamente el detalle de condiciones correspondiente.
-- El cobro no se valida contra el total de la venta; las devoluciones no se limitan aqui por el total
-- acumulado de cantidad/importe, el estado pagado de la venta o la modalidad/precision del producto.
-- Congelar lineas de ventas, la elegibilidad de campania y control de concurrencia tambien quedan
-- para esa fase. Los CHECK locales definidos en el esquema requieren MySQL 8.0.16 o posterior.

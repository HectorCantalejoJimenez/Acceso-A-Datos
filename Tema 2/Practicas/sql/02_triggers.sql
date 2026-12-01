-- Gasolinera 2.0 - historial obligatorio de cambios reales del precio del catalogo.
-- Ejecutar despues de 01_esquema.sql y antes de 03_datos.sql.
-- MySQL ejecuta este trigger dentro de la misma transaccion InnoDB que el UPDATE:
-- un ROLLBACK revierte tanto el precio como la fila de historial.
-- No desactiva claves foraneas. No registra altas, cambios de descripcion ni el mismo precio.

USE gasolinera;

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

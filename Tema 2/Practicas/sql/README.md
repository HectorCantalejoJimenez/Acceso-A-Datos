# Scripts MySQL de Gasolinera 2.0

## Requisitos y entorno

- MySQL 8.0.16 o posterior, para que se apliquen las restricciones `CHECK`.
- Una base de pruebas vacía y permisos para `CREATE DATABASE` y crear tablas,
  restricciones y triggers. `01_esquema.sql` crea/selecciona `gasolinera`.
- Ejecuta desde un cliente que admita `DELIMITER` en el script del trigger
  (por ejemplo, MySQL Workbench o el cliente `mysql`).
- No se configuran credenciales en los scripts. Las credenciales pertenecen a la
  configuración local del cliente y no deben guardarse en el repositorio.

## Orden

1. **`01_esquema.sql`** — crea `gasolinera`, las 23 tablas y sus claves y restricciones.
2. **`02_triggers.sql`** — crea `trg_producto_historial_precio`. Registra solo cambios
   reales de `precio_venta`; comparte la transacción InnoDB del `UPDATE`.
3. **`03_datos.sql`** — inserta datos de ejemplo dentro de una transacción y muestra
   recuentos resumidos.
4. **`04_comprobaciones.sql`** — consulta los ejemplos, prueba el historial y los
   `ROLLBACK`. Las sentencias que se espera que fallen están comentadas; no forman
   parte de una ejecución normal.

Ejecuta cada archivo completo y comprueba que el cliente no informe errores antes
de pasar al siguiente. Los scripts 01–03 se ejecutan una sola vez en una base vacía:
los `UNIQUE` rechazarán una segunda carga de los mismos datos. No desactives las
claves foráneas ni elimines objetos para forzar una carga.

## Evidencias y límites

`04_comprobaciones.sql` contiene resultados esperados en comentarios, recuentos,
consultas para identificar asociaciones huérfanas y pruebas temporales del trigger:
cambio de precio, mismo precio, cambio de descripción y reversión del precio e
historial con `ROLLBACK`. Las pruebas destructivas por duplicidad o FK inválida se
mantienen comentadas para ejecutarse individualmente en una base de pruebas.

La presencia de consultas de comprobación no significa que se hayan ejecutado en
un servidor. Si no se dispone de MySQL, documenta las pruebas como pendientes y no
atribuyas resultados reales a la base de datos.

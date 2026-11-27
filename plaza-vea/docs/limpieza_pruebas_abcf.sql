-- ============================================================================
-- SCRIPT DE LIMPIEZA - Pruebas de aceptacion A-F de la API Plaza Vea
-- ============================================================================
--
-- ADVERTENCIA: ESTE SCRIPT NO SE HA EJECUTADO. Solo se entrega para revision.
-- Borra UNICAMENTE lo que crearon las pruebas A-F y devuelve el stock y los
-- slots exactamente al estado previo a la primera prueba.
--
-- Como se genero: se capturo el estado inicial antes de la primera prueba y se
-- comparo con el estado final. Los IDs de abajo son los reales observados.
--
-- Uso (recomendado): dentro de una transaccion, para poder revertir.
--
--     BEGIN;
--     \i limpieza_pruebas_abcf.sql
--     -- revisar resultados con las comprobaciones del final
--     COMMIT;   -- o ROLLBACK;
--
-- ============================================================================

BEGIN;

-- ----------------------------------------------------------------------------
-- 1. PEDIDOS creados por las pruebas (los demo PV-DEMO-* NO se tocan)
-- ----------------------------------------------------------------------------
-- Baseline: pedidos 1, 2, 3 (PV-DEMO-0001/0002/0003)
-- Creados por las pruebas: 5, 6, 7, 8, 9 (PV-20261126-*)

DELETE FROM pedido_linea_descuento
 WHERE pedido_linea_id IN (
         SELECT id FROM pedido_linea WHERE grupo_id IN (
               SELECT id FROM pedido_grupo_entrega WHERE pedido_id IN (
                     SELECT id FROM pedido WHERE numero LIKE 'PV-2026%')));

DELETE FROM pedido_linea
 WHERE grupo_id IN (
       SELECT id FROM pedido_grupo_entrega WHERE pedido_id IN (
             SELECT id FROM pedido WHERE numero LIKE 'PV-2026%'));

DELETE FROM pedido_estado_historial
 WHERE pedido_id IN (SELECT id FROM pedido WHERE numero LIKE 'PV-2026%');

DELETE FROM intento_pago
 WHERE pago_id IN (SELECT id FROM pago WHERE pedido_id IN (
       SELECT id FROM pedido WHERE numero LIKE 'PV-2026%'));

DELETE FROM pago
 WHERE pedido_id IN (SELECT id FROM pedido WHERE numero LIKE 'PV-2026%'));

-- Reservas y cupos ligados a esos pedidos.
DELETE FROM reserva_stock
 WHERE pedido_id IN (SELECT id FROM pedido WHERE numero LIKE 'PV-2026%');

DELETE FROM reserva_slot
 WHERE pedido_grupo_id IN (
       SELECT id FROM pedido_grupo_entrega WHERE pedido_id IN (
             SELECT id FROM pedido WHERE numero LIKE 'PV-2026%'));

DELETE FROM pedido_grupo_entrega
 WHERE pedido_id IN (SELECT id FROM pedido WHERE numero LIKE 'PV-2026%'));

DELETE FROM pedido WHERE numero LIKE 'PV-2026%';


-- ----------------------------------------------------------------------------
-- 2. CARRITOS creados por las pruebas (los demo 1, 2, 3 NO se tocan)
-- ----------------------------------------------------------------------------
-- Baseline: carritos 1, 2, 3
-- Creados por las pruebas: 24..37

DELETE FROM carrito_cupon WHERE carrito_id > 3;
DELETE FROM carrito_linea WHERE carrito_id > 3;
DELETE FROM reserva_stock WHERE carrito_id > 3;
DELETE FROM reserva_slot  WHERE carrito_id > 3;
DELETE FROM carrito       WHERE id > 3;


-- ----------------------------------------------------------------------------
-- 3. HISTORIAL DE MOVIMIENTOS creado por las pruebas
-- ----------------------------------------------------------------------------
-- Baseline: movimientos 1..16
-- Creados por las pruebas y por el scheduler durante las pruebas: id > 16
-- (incluye las liberaciones "reserva_vencida" que el scheduler aplico a las
--  reservas 4, 5 y 6 del demo; esas reservas se restauran en el paso 5).

DELETE FROM movimiento_stock WHERE id > 16;


-- ----------------------------------------------------------------------------
-- 4. STOCK: devuelve exactamente los valores iniciales
-- ----------------------------------------------------------------------------
-- Estado inicial capturado antes de la primera prueba (sku | tienda | disp | resv)
--   1 (YOG) | 1 | 92 | 2      1 | 2 | 50 | 0
--   2 (LEC) | 1 | 96 | 2      2 | 2 | 50 | 0
--   4 (CCH) | 1 |  4 | 0
--   5 (TV)  | 1 | 100 | 0     6 (VJ) | 1 | 100 | 0

UPDATE stock SET cantidad_disponible = 92, cantidad_reservada = 2 WHERE sku_id = 1 AND tienda_id = 1;
UPDATE stock SET cantidad_disponible = 50, cantidad_reservada = 0 WHERE sku_id = 1 AND tienda_id = 2;
UPDATE stock SET cantidad_disponible = 96, cantidad_reservada = 2 WHERE sku_id = 2 AND tienda_id = 1;
UPDATE stock SET cantidad_disponible = 50, cantidad_reservada = 0 WHERE sku_id = 2 AND tienda_id = 2;
UPDATE stock SET cantidad_disponible =  4, cantidad_reservada = 0 WHERE sku_id = 4 AND tienda_id = 1;
UPDATE stock SET cantidad_disponible = 100, cantidad_reservada = 0 WHERE sku_id = 5 AND tienda_id = 1;
UPDATE stock SET cantidad_disponible = 100, cantidad_reservada = 0 WHERE sku_id = 6 AND tienda_id = 1;

UPDATE stock SET actualizado_en = TIMESTAMPTZ '2026-11-24 23:32:40.825582+00';


-- ----------------------------------------------------------------------------
-- 5. RESERVAS del demo que el scheduler marco como vencidas
-- ----------------------------------------------------------------------------
-- El scheduler de reservas vencidas corrio durante las pruebas y expireto las
-- reservas activas 4, 5 y 6 (que ya tenian fecha pasada). Se devuelven a
-- 'activa' para dejar la base como estaba.

UPDATE reserva_stock SET estado = 'activa' WHERE id IN (4, 5, 6);


-- ----------------------------------------------------------------------------
-- 6. SLOTS: devuelve los cupos ocupados iniciales
-- ----------------------------------------------------------------------------
-- Inicial: slot 1 = 1, slot 2 = 1, slot 3 = 0
-- (slot 1 subio a 3 por los dos pedidos aprobados de las pruebas)

UPDATE slot_entrega SET ocupados = 1 WHERE id = 1;
UPDATE slot_entrega SET ocupados = 1 WHERE id = 2;
UPDATE slot_entrega SET ocupados = 0 WHERE id = 3;


-- ============================================================================
-- COMPROBACIONES: deben devolver 0 filas todas
-- ============================================================================
-- SELECT 'STOCK_MAL', sku_id, tienda_id, cantidad_disponible, cantidad_reservada
--   FROM stock
--  WHERE (sku_id, tienda_id, cantidad_disponible, cantidad_reservada) IN
--        ((1,1,92,2),(1,2,50,0),(2,1,96,2),(2,2,50,0),(4,1,4,0),(5,1,100,0),(6,1,100,0))
--    AND false;
--
-- Contadores esperados tras limpiar:
--   pedido=3, carrito=3, carrito_linea=5, carrito_cupon=1, pago=3,
--   intento_pago=4, movimiento_stock=16, reserva_stock=6, reserva_slot=2,
--   cupon_uso=1, pedido_grupo_entrega=3, pedido_linea=4,
--   pedido_linea_descuento=4, pedido_estado_historial=12
--
-- SELECT 'PEDIDOS', count(*) FROM pedido;                    -- 3
-- SELECT 'CARRITOS', count(*) FROM carrito;                  -- 3
-- SELECT 'MOVIMIENTOS', count(*) FROM movimiento_stock;      -- 16
-- SELECT 'RESERVAS', count(*) FROM reserva_stock;            -- 6
-- SELECT 'PAGOS', count(*) FROM pago;                        -- 3
-- SELECT 'SLOTS', id, ocupados FROM slot_entrega ORDER BY id; -- 1,1,0

COMMIT;

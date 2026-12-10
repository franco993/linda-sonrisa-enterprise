DELIMITER //
CREATE TRIGGER trg_descontar_stock_y_alertar
AFTER INSERT ON atencion_insumos
FOR EACH ROW
BEGIN
    DECLARE v_stock_actual INT;
    DECLARE v_stock_critico INT;
    DECLARE v_proveedor_id INT;
    DECLARE v_orden_abierta INT;

    -- 1. Descontar stock
    UPDATE insumos_bodega
    SET stock_actual = GREATEST(0, stock_actual - NEW.cantidad_usada)
    WHERE id = NEW.insumo_id;

    -- 2. Verificar umbral crítico
    SELECT stock_actual, stock_critico, proveedor_preferido_id
    INTO v_stock_actual, v_stock_critico, v_proveedor_id
    FROM insumos_bodega
    WHERE id = NEW.insumo_id;

    IF v_stock_actual <= v_stock_critico THEN
        SELECT COUNT(*) INTO v_orden_abierta
        FROM ordenes_pedido
        WHERE insumo_id = NEW.insumo_id
          AND estado IN ('BORRADOR_ALERTA', 'ENVIADA');

        IF v_orden_abierta = 0 THEN
            INSERT INTO ordenes_pedido (proveedor_id, insumo_id, cantidad_solicitada, estado)
            VALUES (v_proveedor_id, NEW.insumo_id, v_stock_critico * 3, 'BORRADOR_ALERTA');
        END IF;
    END IF;
END //
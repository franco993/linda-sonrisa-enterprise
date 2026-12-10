CREATE PROCEDURE sp_evaluar_beneficio_paciente(
    IN p_paciente_id BIGINT,
    IN p_ingreso_per_capita DECIMAL(10,2)
)
BEGIN
    DECLARE v_descuento INT DEFAULT 0;
    DECLARE v_estado VARCHAR(25) DEFAULT 'NO_APLICA';

    IF p_ingreso_per_capita <= 180000 THEN
        SET v_descuento = 100;
        SET v_estado = 'BENEFICIARIO_ACTIVO';
    ELSEIF p_ingreso_per_capita <= 320000 THEN
        SET v_descuento = 50;
        SET v_estado = 'BENEFICIARIO_ACTIVO';
    END IF;

    UPDATE pacientes
    SET ingreso_per_capita = p_ingreso_per_capita,
        porcentaje_descuento = v_descuento,
        estado_beneficio = v_estado
    WHERE id = p_paciente_id;
END //

DELIMITER ;
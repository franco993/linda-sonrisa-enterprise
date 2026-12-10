package cl.lindasonrisa.core.infrastructure.web.dto;

import cl.lindasonrisa.core.domain.model.MetodoPago;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record BoletaResponse(
        Long id,
        String numeroBoleta,
        Long atencionId,
        BigDecimal montoBruto,
        BigDecimal descuentoAplicado,
        BigDecimal montoTotal,
        MetodoPago metodoPago,
        LocalDateTime emitidaEn
) {}

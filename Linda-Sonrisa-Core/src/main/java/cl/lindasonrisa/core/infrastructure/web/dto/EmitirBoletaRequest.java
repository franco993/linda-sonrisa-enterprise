package cl.lindasonrisa.core.infrastructure.web.dto;

import cl.lindasonrisa.core.domain.model.MetodoPago;
import jakarta.validation.constraints.NotNull;

public record EmitirBoletaRequest(
        @NotNull Long citaId,
        @NotNull Long atencionId,
        @NotNull MetodoPago metodoPago
        ) {
}

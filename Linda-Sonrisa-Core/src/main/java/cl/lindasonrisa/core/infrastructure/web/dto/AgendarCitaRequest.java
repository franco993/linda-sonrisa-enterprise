package cl.lindasonrisa.core.infrastructure.web.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record AgendarCitaRequest (
        @NotNull Long pacienteId,
        @NotNull Long odontologoId,
        @NotNull Integer boxId,
        @NotNull Integer servicioId,
        @NotNull LocalDateTime fechaHoraInicio,
        String observaciones
){}

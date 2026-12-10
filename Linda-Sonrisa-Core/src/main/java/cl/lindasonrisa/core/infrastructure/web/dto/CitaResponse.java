package cl.lindasonrisa.core.infrastructure.web.dto;

import cl.lindasonrisa.core.domain.model.EstadoCita;

import java.time.LocalDateTime;

public record CitaResponse (
        Long id,
        Long pacienteId,
        Long odontologoId,
        Integer boxId,
        Integer servicioId,
        LocalDateTime fechaHoraInicio,
        LocalDateTime fechaHoraFin,
        EstadoCita estado,
        String observaciones
){ }

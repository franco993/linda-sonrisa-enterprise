package cl.lindasonrisa.core.domain.port.in;

import cl.lindasonrisa.core.domain.model.CitaMedica;

import java.time.LocalDateTime;

public interface AgendarCitaUseCase {
    CitaMedica agendar(Long pacienteId, Long odontologoId, Integer boxId, Integer servicioId, LocalDateTime fechaHoraInicio, String observaciones);
}

package cl.lindasonrisa.core.domain.port.out;

import cl.lindasonrisa.core.domain.model.CitaMedica;

import java.time.LocalDateTime;
import java.util.Optional;

public interface CitaRepositoryPort {

    CitaMedica guardar(CitaMedica cita);
    Optional<CitaMedica> buscarPorId(Long id);
    boolean existeChoqueOdontologoOBox(Long odontologoId, Integer boxId, LocalDateTime fechaHoraInicio);

}

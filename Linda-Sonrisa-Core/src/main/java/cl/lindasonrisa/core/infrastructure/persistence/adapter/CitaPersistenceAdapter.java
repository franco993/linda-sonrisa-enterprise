package cl.lindasonrisa.core.infrastructure.persistence.adapter;

import cl.lindasonrisa.core.domain.model.CitaMedica;
import cl.lindasonrisa.core.domain.model.EstadoCita;
import cl.lindasonrisa.core.domain.port.out.CitaRepositoryPort;
import cl.lindasonrisa.core.infrastructure.persistence.entity.CitaJpaEntity;
import cl.lindasonrisa.core.infrastructure.persistence.repository.JpaCitaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Component
public class CitaPersistenceAdapter implements CitaRepositoryPort {

    private final JpaCitaRepository jpaCitaRepository;

    public CitaPersistenceAdapter(JpaCitaRepository jpaCitaRepository){
        this.jpaCitaRepository = jpaCitaRepository;
    }


    @Override
    public CitaMedica guardar(CitaMedica cita) {
        CitaJpaEntity entity = toEntity(cita);
        return toDomain(jpaCitaRepository.save(entity));
    }

    @Override
    public Optional<CitaMedica> buscarPorId(Long id) {
        return jpaCitaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public boolean existeChoqueOdontologoOBox(Long odontologoId, Integer boxId, LocalDateTime fechaHoraInicio) {
        return jpaCitaRepository.existsConflict(
                odontologoId,
                boxId,
                fechaHoraInicio,
                List.of(EstadoCita.CANCELADA)
        );
    }

    private CitaJpaEntity toEntity(CitaMedica domain) {
        CitaJpaEntity entity = new CitaJpaEntity();
        entity.setId(domain.getId());
        entity.setPacienteId(domain.getPacienteId());
        entity.setOdontologoId(domain.getOdontologoId());
        entity.setBoxId(domain.getBoxId());
        entity.setServicioId(domain.getServicioId());
        entity.setFechaHoraInicio(domain.getFechaHoraInicio());
        entity.setFechaHoraFin(domain.getFechaHoraFin());
        entity.setEstado(domain.getEstado());
        entity.setObservaciones(domain.getObservaciones());
        return entity;
    }

    private CitaMedica toDomain(CitaJpaEntity entity) {
        CitaMedica domain = new CitaMedica();
        domain.setId(entity.getId());
        domain.setPacienteId(entity.getPacienteId());
        domain.setOdontologoId(entity.getOdontologoId());
        domain.setBoxId(entity.getBoxId());
        domain.setServicioId(entity.getServicioId());
        domain.setFechaHoraInicio(entity.getFechaHoraInicio());
        domain.setFechaHoraFin(entity.getFechaHoraFin());
        domain.setEstado(entity.getEstado());
        domain.setObservaciones(entity.getObservaciones());
        return domain;
    }
}

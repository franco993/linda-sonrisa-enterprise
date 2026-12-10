package cl.lindasonrisa.core.infrastructure.persistence.adapter;

import cl.lindasonrisa.core.domain.port.out.PacienteRepositoryPort;
import cl.lindasonrisa.core.infrastructure.persistence.repository.JpaPacienteRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class PacientePersistenceAdapter implements PacienteRepositoryPort {

    private final JpaPacienteRepository jpaPacienteRepository;

    public PacientePersistenceAdapter(JpaPacienteRepository jpaPacienteRepository) {
        this.jpaPacienteRepository = jpaPacienteRepository;
    }

    @Override
    public Optional<Integer> obtenerPorcentajeDescuentoPaciente(Long pacienteId) {
        return jpaPacienteRepository.findById(pacienteId)
                .map(p -> p.getPorcentajeDescuento() != null ? p.getPorcentajeDescuento() : 0);
    }
}

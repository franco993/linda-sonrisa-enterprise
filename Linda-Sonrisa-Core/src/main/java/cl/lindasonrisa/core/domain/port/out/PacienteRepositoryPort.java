package cl.lindasonrisa.core.domain.port.out;

import java.util.Optional;

public interface PacienteRepositoryPort {

    Optional<Integer> obtenerPorcentajeDescuentoPaciente(Long pacienteId);
}

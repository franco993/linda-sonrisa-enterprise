package cl.lindasonrisa.core.domain.port.out;

import cl.lindasonrisa.core.domain.model.Boleta;

import java.util.Optional;

public interface BoletaRepositoryPort {

    Boleta guardar(Boleta boleta);
    Optional<Boleta> buscarPorAtencionId(Long atencionId);
}

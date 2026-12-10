package cl.lindasonrisa.core.domain.port.in;

import cl.lindasonrisa.core.domain.model.Boleta;
import cl.lindasonrisa.core.domain.model.MetodoPago;

public interface EmitirBoletaUseCase {

    Boleta emitirBoleta(Long citaId, Long atencionId, MetodoPago metodoPago );
}

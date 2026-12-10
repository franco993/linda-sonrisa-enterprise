package cl.lindasonrisa.core.domain.port.in;

import cl.lindasonrisa.core.domain.model.CitaMedica;

public interface AnularCitaUseCase {

    CitaMedica anular(Long citaId, boolean solicitadaPorRecepcion);
}

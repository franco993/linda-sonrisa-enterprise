package cl.lindasonrisa.core.domain.port.out;

import java.math.BigDecimal;
import java.util.Optional;

public interface ServicioDentalPort {
    Optional<Integer> obtenerDuracionMinutos(Integer servicioId);
    Optional<BigDecimal> obtenerArancelBase(Integer servicioId);
}

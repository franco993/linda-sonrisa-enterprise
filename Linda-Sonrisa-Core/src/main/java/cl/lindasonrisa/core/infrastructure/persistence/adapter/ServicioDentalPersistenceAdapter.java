package cl.lindasonrisa.core.infrastructure.persistence.adapter;


import cl.lindasonrisa.core.domain.port.out.ServicioDentalPort;
import cl.lindasonrisa.core.infrastructure.persistence.entity.ServicioDentalJpaEntity;
import cl.lindasonrisa.core.infrastructure.persistence.repository.JpaServicioDentalRepository;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
public class ServicioDentalPersistenceAdapter implements ServicioDentalPort {

    private final JpaServicioDentalRepository jpaServicioDentalRepository;

    public ServicioDentalPersistenceAdapter(JpaServicioDentalRepository jpaServicioDentalRepository) {
        this.jpaServicioDentalRepository = jpaServicioDentalRepository;
    }

    @Override
    public Optional<Integer> obtenerDuracionMinutos(Integer servicioId) {
        return jpaServicioDentalRepository.findById(servicioId)
                .map(ServicioDentalJpaEntity::getDuracionMinutos);
    }

    @Override
    public Optional<BigDecimal> obtenerArancelBase(Integer servicioId) {
        return jpaServicioDentalRepository.findById(servicioId)
                .map(ServicioDentalJpaEntity::getArancelBase);
    }
}

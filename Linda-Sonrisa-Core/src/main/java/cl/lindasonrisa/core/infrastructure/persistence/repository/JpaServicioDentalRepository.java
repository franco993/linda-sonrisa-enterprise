package cl.lindasonrisa.core.infrastructure.persistence.repository;

import cl.lindasonrisa.core.infrastructure.persistence.entity.ServicioDentalJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaServicioDentalRepository extends JpaRepository<ServicioDentalJpaEntity, Integer> { }

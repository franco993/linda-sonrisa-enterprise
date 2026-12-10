package cl.lindasonrisa.core.infrastructure.persistence.repository;

import cl.lindasonrisa.core.infrastructure.persistence.entity.BoletaJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.Optional;

public interface JpaBoletaRepository extends JpaRepository<BoletaJpaEntity, Long> {
    Optional<BoletaJpaEntity> findByAtencionId(Long atencionId);
}


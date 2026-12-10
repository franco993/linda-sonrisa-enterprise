package cl.lindasonrisa.core.infrastructure.persistence.repository;

import cl.lindasonrisa.core.infrastructure.persistence.entity.PacienteJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;


public interface JpaPacienteRepository extends JpaRepository<PacienteJpaEntity, Long> { }

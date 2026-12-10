package cl.lindasonrisa.core.infrastructure.persistence.repository;

import cl.lindasonrisa.core.domain.model.EstadoCita;
import cl.lindasonrisa.core.infrastructure.persistence.entity.CitaJpaEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface JpaCitaRepository extends JpaRepository<CitaJpaEntity, Long>{

    @Query("""
            SELECT COUNT(c) > 0 FROM CitaJpaEntity c
            WHERE c.fechaHoraInicio = :inicio
              AND c.estado NOT IN :estadosIgnorados
              AND (c.odontologoId = :odontologoId OR c.boxId = :boxId)
            """)
    boolean existsConflict(
            @Param("odontologoId") Long odontologoId,
            @Param("boxId") Integer boxId,
            @Param("inicio") LocalDateTime inicio,
            @Param("estadosIgnorados") List<EstadoCita> estadosIgnorados
    );
}

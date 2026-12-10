package cl.lindasonrisa.core.infrastructure.persistence.adapter;

import cl.lindasonrisa.core.domain.model.Boleta;
import cl.lindasonrisa.core.domain.port.out.BoletaRepositoryPort;
import cl.lindasonrisa.core.infrastructure.persistence.entity.BoletaJpaEntity;
import cl.lindasonrisa.core.infrastructure.persistence.repository.JpaBoletaRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class BoletaPersistenceAdapter implements BoletaRepositoryPort {

    private final JpaBoletaRepository jpaBoletaRepository;

    public BoletaPersistenceAdapter(JpaBoletaRepository jpaBoletaRepository) {
        this.jpaBoletaRepository = jpaBoletaRepository;
    }


    @Override
    public Boleta guardar(Boleta boleta) {
        BoletaJpaEntity entity = new BoletaJpaEntity();
        entity.setId(boleta.getId());
        entity.setNumeroBoleta(boleta.getNumeroBoleta());
        entity.setAtencionId(boleta.getAtencionId());
        entity.setMontoBruto(boleta.getMontoBruto());
        entity.setDescuentoAplicado(boleta.getDescuentoAplicado());
        entity.setMontoTotal(boleta.getMontoTotal());
        entity.setMetodoPago(boleta.getMetodoPago());
        entity.setEmitidaEn(boleta.getEmitidaEn());

        BoletaJpaEntity saved = jpaBoletaRepository.save(entity);
        boleta.setId(saved.getId());
        return boleta;
    }

    @Override
    public Optional<Boleta> buscarPorAtencionId(Long atencionId) {
        return jpaBoletaRepository.findByAtencionId(atencionId).map(saved -> {
            Boleta b = new Boleta();
            b.setId(saved.getId());
            b.setNumeroBoleta(saved.getNumeroBoleta());
            b.setAtencionId(saved.getAtencionId());
            b.setMontoBruto(saved.getMontoBruto());
            b.setDescuentoAplicado(saved.getDescuentoAplicado());
            b.setMontoTotal(saved.getMontoTotal());
            b.setMetodoPago(saved.getMetodoPago());
            b.setEmitidaEn(saved.getEmitidaEn());
            return b;
        });
    }
}

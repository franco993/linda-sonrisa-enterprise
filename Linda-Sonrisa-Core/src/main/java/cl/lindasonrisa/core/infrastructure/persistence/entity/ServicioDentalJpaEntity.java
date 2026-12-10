package cl.lindasonrisa.core.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "servicios_dentales")
public class ServicioDentalJpaEntity {

    @Id
    private Integer id;

    @Column(name = "duracion_minutos", nullable = false)
    private Integer duracionMinutos;

    @Column(name = "arancel_base", nullable = false)
    private BigDecimal arancelBase;

    public Integer getId() { return id; }
    public Integer getDuracionMinutos() { return duracionMinutos; }
    public BigDecimal getArancelBase() { return arancelBase; }
}

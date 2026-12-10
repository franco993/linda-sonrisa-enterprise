package cl.lindasonrisa.core.infrastructure.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pacientes")
public class PacienteJpaEntity {

    @Id
    private Long id;

    @Column(name = "porcentaje_descuento", nullable = false)
    private Integer porcentajeDescuento;

    public Long getId() {
        return id;
    }

    public Integer getPorcentajeDescuento() {
        return porcentajeDescuento;
    }
}

package cl.lindasonrisa.core.infrastructure.persistence.entity;

import cl.lindasonrisa.core.domain.model.MetodoPago;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "boletas")
public class BoletaJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_boleta", nullable = false, unique = true)
    private String numeroBoleta;

    @Column(name = "atencion_id", nullable = false, unique = true)
    private Long atencionId;

    @Column(name = "monto_bruto", nullable = false)
    private BigDecimal montoBruto;

    @Column(name = "descuento_aplicado", nullable = false)
    private BigDecimal descuentoAplicado;

    @Column(name = "monto_total", nullable = false)
    private BigDecimal montoTotal;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago", nullable = false)
    private MetodoPago metodoPago;

    @Column(name = "emitida_en", nullable = false)
    private LocalDateTime emitidaEn;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumeroBoleta() { return numeroBoleta; }
    public void setNumeroBoleta(String numeroBoleta) { this.numeroBoleta = numeroBoleta; }
    public Long getAtencionId() { return atencionId; }
    public void setAtencionId(Long atencionId) { this.atencionId = atencionId; }
    public BigDecimal getMontoBruto() { return montoBruto; }
    public void setMontoBruto(BigDecimal montoBruto) { this.montoBruto = montoBruto; }
    public BigDecimal getDescuentoAplicado() { return descuentoAplicado; }
    public void setDescuentoAplicado(BigDecimal descuentoAplicado) { this.descuentoAplicado = descuentoAplicado; }
    public BigDecimal getMontoTotal() { return montoTotal; }
    public void setMontoTotal(BigDecimal montoTotal) { this.montoTotal = montoTotal; }
    public MetodoPago getMetodoPago() { return metodoPago; }
    public void setMetodoPago(MetodoPago metodoPago) { this.metodoPago = metodoPago; }
    public LocalDateTime getEmitidaEn() { return emitidaEn; }
    public void setEmitidaEn(LocalDateTime emitidaEn) { this.emitidaEn = emitidaEn; }
}

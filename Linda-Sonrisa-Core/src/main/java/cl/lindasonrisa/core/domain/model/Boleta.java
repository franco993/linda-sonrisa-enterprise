package cl.lindasonrisa.core.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.UUID;

public class Boleta {

    private Long id;
    private String numeroBoleta;
    private Long atencionId;
    private BigDecimal montoBruto;
    private BigDecimal descuentoAplicado;
    private BigDecimal montoTotal;
    private MetodoPago metodoPago;
    private LocalDateTime emitidaEn;

    public static Boleta emitir(
            Long atencionId,
            BigDecimal arancelBase,
            int porcentajeDescuento,
            MetodoPago metodoPagoSolicitado,
            LocalDateTime ahora
    ) {
        int descuentoValido = Math.max(0, Math.min(100, porcentajeDescuento));
        BigDecimal bruto = arancelBase.setScale(2, RoundingMode.HALF_UP);
        BigDecimal descuento = bruto
                .multiply(BigDecimal.valueOf(descuentoValido))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal total = bruto.subtract(descuento).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        Boleta boleta = new Boleta();
        boleta.numeroBoleta = "BOL-" + ahora.getYear() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        boleta.atencionId = atencionId;
        boleta.montoBruto = bruto;
        boleta.descuentoAplicado = descuento;
        boleta.montoTotal = total;
        boleta.metodoPago = total.compareTo(BigDecimal.ZERO) == 0 ? MetodoPago.CONVENIO_GRATUITO : metodoPagoSolicitado;
        boleta.emitidaEn = ahora;
        return boleta;
    }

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

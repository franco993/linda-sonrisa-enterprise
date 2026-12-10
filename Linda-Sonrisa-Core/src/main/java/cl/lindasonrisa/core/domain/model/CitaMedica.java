package cl.lindasonrisa.core.domain.model;

import cl.lindasonrisa.core.domain.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;

public class CitaMedica {

    private Long id;
    private Long pacienteId;
    private Long odontologoId;
    private Integer boxId;
    private Integer servicioId;
    private LocalDateTime fechaHoraInicio;
    private LocalDateTime fechaHoraFin;
    private EstadoCita estado;
    private String observaciones;

    public CitaMedica(){}

    public static CitaMedica crearNueva(
            Long pacienteId,
            Long odontologoId,
            Integer boxId,
            Integer servicioId,
            LocalDateTime fechaHoraInicio,
            int duracionMinutos,
            String observaciones,
            LocalDateTime ahora
    ) {
        if (fechaHoraInicio == null){
            throw new BusinessRuleException("la fecha y Hora de Inicio de la cita Obligatoria.");
        }
        long horasAnticipacion = Duration.between(ahora, fechaHoraInicio).toHours();
        if (horasAnticipacion < 24){
            throw new BusinessRuleException(
                    "RN-02: Toda Reserva Debe Realizarse con al Menos 24 horas de anticipación."
            );
        }

        CitaMedica cita = new CitaMedica();
        cita.pacienteId = pacienteId;
        cita.odontologoId = odontologoId;
        cita.boxId = boxId;
        cita.servicioId = servicioId;
        cita.fechaHoraInicio = fechaHoraInicio;
        cita.fechaHoraFin = fechaHoraInicio.plusMinutes(duracionMinutos);
        cita.estado = EstadoCita.RESERVADA;
        cita.observaciones = observaciones;
        return cita;
    }

    public void anular(boolean solicitadaPorRecepcion, LocalDateTime ahora) {
        if (this.estado == EstadoCita.CANCELADA || this.estado == EstadoCita.FINALIZADA){
            throw new BusinessRuleException("No es posible anular una cita en estado " + this.estado);
        }
        long horasRestantes = Duration.between(ahora, this.fechaHoraInicio).toHours();
        if (!solicitadaPorRecepcion && horasRestantes < 12){
            throw new BusinessRuleException(
                    "RN-02: Las anulaciones en línea solo se permiten hasta 12 horas antes de la cita. Contacte a recepción."
            );
        }
        this.estado = EstadoCita.CANCELADA;
    }

    public void marcarFinalizada() {
        if (this.estado == EstadoCita.CANCELADA) {
            throw new BusinessRuleException("No se puede finalizar una cita cancelada.");
        }
        this.estado = EstadoCita.FINALIZADA;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getPacienteId() { return pacienteId; }
    public void setPacienteId(Long pacienteId) { this.pacienteId = pacienteId; }
    public Long getOdontologoId() { return odontologoId; }
    public void setOdontologoId(Long odontologoId) { this.odontologoId = odontologoId; }
    public Integer getBoxId() { return boxId; }
    public void setBoxId(Integer boxId) { this.boxId = boxId; }
    public Integer getServicioId() { return servicioId; }
    public void setServicioId(Integer servicioId) { this.servicioId = servicioId; }
    public LocalDateTime getFechaHoraInicio() { return fechaHoraInicio; }
    public void setFechaHoraInicio(LocalDateTime fechaHoraInicio) { this.fechaHoraInicio = fechaHoraInicio; }
    public LocalDateTime getFechaHoraFin() { return fechaHoraFin; }
    public void setFechaHoraFin(LocalDateTime fechaHoraFin) { this.fechaHoraFin = fechaHoraFin; }
    public EstadoCita getEstado() { return estado; }
    public void setEstado(EstadoCita estado) { this.estado = estado; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
}

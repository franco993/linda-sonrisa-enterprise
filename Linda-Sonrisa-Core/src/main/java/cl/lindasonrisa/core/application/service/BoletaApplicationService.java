package cl.lindasonrisa.core.application.service;

import cl.lindasonrisa.core.domain.exception.BusinessRuleException;
import cl.lindasonrisa.core.domain.exception.ResourceNotFoundException;
import cl.lindasonrisa.core.domain.model.Boleta;
import cl.lindasonrisa.core.domain.model.CitaMedica;
import cl.lindasonrisa.core.domain.model.MetodoPago;
import cl.lindasonrisa.core.domain.port.in.EmitirBoletaUseCase;
import cl.lindasonrisa.core.domain.port.out.BoletaRepositoryPort;
import cl.lindasonrisa.core.domain.port.out.CitaRepositoryPort;
import cl.lindasonrisa.core.domain.port.out.PacienteRepositoryPort;
import cl.lindasonrisa.core.domain.port.out.ServicioDentalPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;

@Service
@Transactional
public class BoletaApplicationService implements EmitirBoletaUseCase {

    private final CitaRepositoryPort citaRepositoryPort;
    private final PacienteRepositoryPort pacienteRepositoryPort;
    private final ServicioDentalPort servicioDentalPort;
    private final BoletaRepositoryPort boletaRepositoryPort;
    private final Clock clock;

    public BoletaApplicationService(
            CitaRepositoryPort citaRepositoryPort,
            PacienteRepositoryPort pacienteRepositoryPort,
            ServicioDentalPort servicioDentalPort,
            BoletaRepositoryPort boletaRepositoryPort,
            Clock clock
    ) {
        this.citaRepositoryPort = citaRepositoryPort;
        this.pacienteRepositoryPort = pacienteRepositoryPort;
        this.servicioDentalPort = servicioDentalPort;
        this.boletaRepositoryPort = boletaRepositoryPort;
        this.clock = clock;
    }


    @Override
    public Boleta emitirBoleta(Long citaId, Long atencionId, MetodoPago metodoPago) {
        if (boletaRepositoryPort.buscarPorAtencionId(atencionId).isPresent()){
            throw new BusinessRuleException("Ya Existe una Boleta Emitida Para la Atención ID: " + atencionId);
        }

        CitaMedica cita = citaRepositoryPort.buscarPorId(citaId)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no Encontrada con ID: " + citaId));

        BigDecimal arancelBase = servicioDentalPort.obtenerArancelBase(cita.getServicioId())
                .orElseThrow(() -> new ResourceNotFoundException("Servicio Dental no Encontrado"));

        int porcentajeDescuento = pacienteRepositoryPort.obtenerPorcentajeDescuentoPaciente(cita.getPacienteId())
                .orElse(0);

        cita.marcarFinalizada();
        citaRepositoryPort.guardar(cita);

        Boleta boleta = Boleta.emitir(atencionId, arancelBase, porcentajeDescuento, metodoPago, LocalDateTime.now(clock));
        return boletaRepositoryPort.guardar(boleta);
    }
}

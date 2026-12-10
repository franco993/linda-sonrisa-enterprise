package cl.lindasonrisa.core.application.service;

import cl.lindasonrisa.core.domain.exception.*;
import cl.lindasonrisa.core.domain.model.CitaMedica;

import cl.lindasonrisa.core.domain.port.in.*;
import cl.lindasonrisa.core.domain.port.out.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@Transactional
public class CitaApplicationService implements AgendarCitaUseCase, AnularCitaUseCase {

    private final CitaRepositoryPort citaRepositoryPort;
    private final PacienteRepositoryPort pacienteRepositoryPort;
    private final ServicioDentalPort servicioDentalPort;
    private final Clock clock;

    public CitaApplicationService(
            CitaRepositoryPort citaRepositoryPort,
            PacienteRepositoryPort pacienteRepositoryPort,
            ServicioDentalPort servicioDentalPort,
            Clock clock
    ) {
        this.citaRepositoryPort = citaRepositoryPort;
        this.pacienteRepositoryPort = pacienteRepositoryPort;
        this.servicioDentalPort = servicioDentalPort;
        this.clock = clock;
    }


    @Override
    public CitaMedica agendar(Long pacienteId, Long odontologoId, Integer boxId, Integer servicioId, LocalDateTime fechaHoraInicio, String observaciones) {
        pacienteRepositoryPort.obtenerPorcentajeDescuentoPaciente(pacienteId)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente No Encontradocon ID: " + pacienteId));

        int duracionMinutos = servicioDentalPort.obtenerDuracionMinutos(servicioId)
                .orElseThrow(() -> new ResourceNotFoundException("Servicio Dental no Encontrado Con ID: " + servicioId));

        LocalDateTime ahora = LocalDateTime.now(clock);
        CitaMedica nuevaCita = CitaMedica.crearNueva(
                pacienteId, odontologoId, boxId, servicioId, fechaHoraInicio, duracionMinutos, observaciones, ahora
        );

        if (citaRepositoryPort.existeChoqueOdontologoOBox(odontologoId, servicioId, fechaHoraInicio)) {
            throw new BusinessRuleException("El Odontólogo o el Box ya Tienen una Cita Reservada en el Horario Solicitado");
        }

        return citaRepositoryPort.guardar(nuevaCita);
    }


    @Override
    public CitaMedica anular(Long citaId, boolean solicitadaPorRecepcion) {
        CitaMedica cita = citaRepositoryPort.buscarPorId(citaId)
                .orElseThrow(() -> new ResourceNotFoundException("Cita No Encontrada con ID: " + citaId));

        cita.anular(solicitadaPorRecepcion, LocalDateTime.now(clock));
        return citaRepositoryPort.guardar(cita);
    }
}

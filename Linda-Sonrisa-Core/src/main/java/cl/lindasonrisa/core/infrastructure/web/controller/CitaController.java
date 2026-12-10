package cl.lindasonrisa.core.infrastructure.web.controller;

import cl.lindasonrisa.core.domain.model.CitaMedica;
import cl.lindasonrisa.core.domain.port.in.AgendarCitaUseCase;
import cl.lindasonrisa.core.domain.port.in.AnularCitaUseCase;
import cl.lindasonrisa.core.infrastructure.web.dto.AgendarCitaRequest;
import cl.lindasonrisa.core.infrastructure.web.dto.CitaResponse;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/citas")
public class CitaController {

    private final AgendarCitaUseCase agendarCitaUseCase;
    private final AnularCitaUseCase anularCitaUseCase;

    public CitaController(AgendarCitaUseCase agendarCitaUseCase, AnularCitaUseCase anularCitaUseCase){
        this.agendarCitaUseCase = agendarCitaUseCase;
        this.anularCitaUseCase = anularCitaUseCase;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCION', 'PACIENTE')")
    public ResponseEntity<CitaResponse> agendar(@Valid @RequestBody AgendarCitaRequest request) {
        CitaMedica cita = agendarCitaUseCase.agendar(
                request.pacienteId(),
                request.odontologoId(),
                request.boxId(),
                request.servicioId(),
                request.fechaHoraInicio(),
                request.observaciones()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(cita));
    }

    @PatchMapping("/{citaId}/anular")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCION', 'PACIENTE')")
    public ResponseEntity<CitaResponse> anular(
            @PathVariable Long citaId,
            Authentication authentication
    ) {
        boolean solicitadaPorRecepcion = authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        "ROLE_RECEPCION".equals(authority.getAuthority()) ||
                                "ROLE_ADMIN".equals(authority.getAuthority()));

        CitaMedica citaAnulada = anularCitaUseCase.anular(citaId, solicitadaPorRecepcion);
        return ResponseEntity.ok(toResponse(citaAnulada));
    }

    private CitaResponse toResponse(CitaMedica cita) {
        return new CitaResponse(
                cita.getId(),
                cita.getPacienteId(),
                cita.getOdontologoId(),
                cita.getBoxId(),
                cita.getServicioId(),
                cita.getFechaHoraInicio(),
                cita.getFechaHoraFin(),
                cita.getEstado(),
                cita.getObservaciones()
        );
    }
}

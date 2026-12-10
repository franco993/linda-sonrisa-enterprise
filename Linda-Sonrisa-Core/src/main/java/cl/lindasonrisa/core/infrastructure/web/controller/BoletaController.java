package cl.lindasonrisa.core.infrastructure.web.controller;

import cl.lindasonrisa.core.domain.model.Boleta;
import cl.lindasonrisa.core.domain.port.in.EmitirBoletaUseCase;
import cl.lindasonrisa.core.infrastructure.web.dto.BoletaResponse;
import cl.lindasonrisa.core.infrastructure.web.dto.EmitirBoletaRequest;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/boletas")
public class BoletaController {

    private final EmitirBoletaUseCase emitirBoletaUseCase;

    public BoletaController(EmitirBoletaUseCase emitirBoletaUseCase) {
        this.emitirBoletaUseCase = emitirBoletaUseCase;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCION')")
    public ResponseEntity<BoletaResponse> emitir(@Valid @RequestBody EmitirBoletaRequest request) {
        Boleta boleta = emitirBoletaUseCase.emitirBoleta(
                request.citaId(),
                request.atencionId(),
                request.metodoPago()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(boleta));
    }

    private BoletaResponse toResponse(Boleta boleta) {
        return new BoletaResponse(
                boleta.getId(),
                boleta.getNumeroBoleta(),
                boleta.getAtencionId(),
                boleta.getMontoBruto(),
                boleta.getDescuentoAplicado(),
                boleta.getMontoTotal(),
                boleta.getMetodoPago(),
                boleta.getEmitidaEn()
        );
    }
}

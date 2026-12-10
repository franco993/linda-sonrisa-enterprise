package cl.lindasonrisa.core.infrastructure.web.controller;

import cl.lindasonrisa.core.infrastructure.security.JwtService;
import cl.lindasonrisa.core.infrastructure.web.dto.LoginRequest;
import cl.lindasonrisa.core.infrastructure.web.dto.TokenResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtService jwtService;

    public AuthController(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @PostMapping("/token")
    public ResponseEntity<TokenResponse> emitirToken(@Valid @RequestBody LoginRequest request)
    {
        String token = jwtService.generarToken(request.email(), request.roles());
        return ResponseEntity.ok(new TokenResponse(token, "Bearer"));
    }

}

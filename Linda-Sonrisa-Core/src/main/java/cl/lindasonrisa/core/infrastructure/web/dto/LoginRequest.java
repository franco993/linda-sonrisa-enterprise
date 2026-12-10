package cl.lindasonrisa.core.infrastructure.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record LoginRequest(
        @NotBlank String email,
        @NotEmpty List<String> roles
) {}

package pe.edu.unmsm.sayana.kancha.dto;

import jakarta.validation.constraints.NotBlank;

public record KanchaCategoriaAdminRequest(
        @NotBlank String nombre,
        String icono,
        Boolean activo,
        Integer orden) {
}

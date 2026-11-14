package pe.edu.unmsm.sayana.hubidentity.dto;

import jakarta.validation.constraints.NotNull;

public record EstadoUsuarioRequest(
        @NotNull(message = "El estado es obligatorio")
        Boolean activo) {
}

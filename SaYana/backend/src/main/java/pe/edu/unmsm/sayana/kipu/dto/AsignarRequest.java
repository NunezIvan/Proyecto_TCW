package pe.edu.unmsm.sayana.kipu.dto;

import jakarta.validation.constraints.NotNull;

public record AsignarRequest(
        @NotNull(message = "El usuario es obligatorio") Long usuarioId) {
}

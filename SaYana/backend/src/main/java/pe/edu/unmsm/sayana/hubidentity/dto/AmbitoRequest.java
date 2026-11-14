package pe.edu.unmsm.sayana.hubidentity.dto;

import jakarta.validation.constraints.NotBlank;

public record AmbitoRequest(
        @NotBlank(message = "La facultad del ámbito es obligatoria")
        String facultadCodigo,

        @NotBlank(message = "El rol del ámbito es obligatorio")
        String rol) {
}

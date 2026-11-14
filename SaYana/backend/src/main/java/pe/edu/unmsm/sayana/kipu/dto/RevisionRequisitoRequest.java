package pe.edu.unmsm.sayana.kipu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RevisionRequisitoRequest(
        @NotBlank(message = "El estado es obligatorio")
        String estado,

        @Size(max = 500, message = "La observación no debe superar 500 caracteres")
        String observacion) {
}

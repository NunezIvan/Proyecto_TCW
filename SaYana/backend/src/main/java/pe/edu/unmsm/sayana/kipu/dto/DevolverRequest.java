package pe.edu.unmsm.sayana.kipu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DevolverRequest(
        @NotBlank(message = "Indica el motivo de la devolución")
        @Size(max = 400, message = "La nota no debe superar 400 caracteres") String nota) {
}

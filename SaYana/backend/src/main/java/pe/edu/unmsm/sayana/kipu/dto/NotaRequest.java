package pe.edu.unmsm.sayana.kipu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NotaRequest(
        @NotBlank(message = "La nota es obligatoria")
        @Size(max = 500, message = "La nota no debe superar 500 caracteres") String texto) {
}

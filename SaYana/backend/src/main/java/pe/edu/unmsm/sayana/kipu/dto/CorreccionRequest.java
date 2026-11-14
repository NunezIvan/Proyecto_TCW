package pe.edu.unmsm.sayana.kipu.dto;

import jakarta.validation.constraints.Size;

public record CorreccionRequest(
        @Size(max = 500, message = "La observación no debe superar 500 caracteres")
        String observacion) {
}

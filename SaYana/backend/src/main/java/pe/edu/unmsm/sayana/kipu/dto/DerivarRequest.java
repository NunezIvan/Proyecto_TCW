package pe.edu.unmsm.sayana.kipu.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DerivarRequest(
        @NotNull(message = "El destino es obligatorio") Long destinoId,
        @Size(max = 400, message = "La nota no debe superar 400 caracteres") String nota) {
}

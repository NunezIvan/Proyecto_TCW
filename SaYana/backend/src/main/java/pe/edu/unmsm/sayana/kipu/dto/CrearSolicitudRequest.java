package pe.edu.unmsm.sayana.kipu.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CrearSolicitudRequest(
        @NotNull(message = "El trámite es obligatorio")
        Long tramiteId,

        @Size(max = 200, message = "El asunto no debe superar 200 caracteres")
        String asunto,

        @Size(max = 20, message = "El celular no debe superar 20 caracteres")
        String celular,

        @Size(max = 150, message = "El correo no debe superar 150 caracteres")
        String correo) {
}

package pe.edu.unmsm.sayana.kipu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RequisitoAdminRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 160, message = "El nombre no debe superar 160 caracteres")
        String nombre,

        @Size(max = 400, message = "La descripción no debe superar 400 caracteres")
        String descripcion,

        Boolean obligatorio,
        Boolean admiteArchivo,
        String condicionPerfil,
        Integer orden) {
}

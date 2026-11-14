package pe.edu.unmsm.sayana.hubidentity.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FacultadRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 20, message = "El código no debe superar 20 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 160, message = "El nombre no debe superar 160 caracteres")
        String nombre,

        @Min(value = 0, message = "El orden no puede ser negativo")
        Integer orden) {
}

package pe.edu.unmsm.sayana.katu.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoriaAdminRequest(
        @NotBlank(message = "El slug es obligatorio")
        @Size(max = 60, message = "El slug no debe superar 60 caracteres")
        String slug,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 120, message = "El nombre no debe superar 120 caracteres")
        String nombre,

        @Size(max = 60, message = "El ícono no debe superar 60 caracteres")
        String icono,

        @Min(value = 0, message = "El orden no puede ser negativo")
        Integer orden) {
}

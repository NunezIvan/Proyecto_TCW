package pe.edu.unmsm.sayana.katu.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record ServicioAdminRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 30, message = "El código no debe superar 30 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 200, message = "El nombre no debe superar 200 caracteres")
        String nombre,

        @Size(max = 400, message = "La descripción no debe superar 400 caracteres")
        String descripcion,

        @NotBlank(message = "El tipo es obligatorio")
        String tipo,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId,

        @NotNull(message = "El precio interno es obligatorio")
        @DecimalMin(value = "0.00", message = "El precio interno no puede ser negativo")
        BigDecimal precioInterno,

        @NotNull(message = "El precio externo es obligatorio")
        @DecimalMin(value = "0.00", message = "El precio externo no puede ser negativo")
        BigDecimal precioExterno,

        @Min(value = 0, message = "Los trámites incluidos no pueden ser negativos")
        Integer incluyeTramites,

        @Size(max = 200, message = "La imagen no debe superar 200 caracteres")
        String imagen,

        Boolean activo) {
}

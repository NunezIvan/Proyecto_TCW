package pe.edu.unmsm.sayana.katu.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PrecioAdminRequest(
        @NotNull(message = "El servicio es obligatorio")
        Long servicioId,

        @NotBlank(message = "El código de facultad es obligatorio")
        @Size(max = 20, message = "El código de facultad no debe superar 20 caracteres")
        String facultadCodigo,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
        BigDecimal precio) {
}

package pe.edu.unmsm.sayana.katu.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.List;

public record PackAdminRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 30, message = "El código no debe superar 30 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 200, message = "El nombre no debe superar 200 caracteres")
        String nombre,

        @Size(max = 400, message = "La descripción no debe superar 400 caracteres")
        String descripcion,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.00", message = "El precio no puede ser negativo")
        BigDecimal precio,

        @Size(max = 200, message = "La imagen no debe superar 200 caracteres")
        String imagen,

        Boolean activo,

        @NotEmpty(message = "El pack debe incluir al menos un servicio")
        @Valid
        List<ItemPackRequest> items) {
}

package pe.edu.unmsm.sayana.kancha.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record KanchaEspacioAdminRequest(
        @NotBlank String codigo,
        @NotBlank String nombre,
        @NotBlank String tipo,
        @NotBlank String facultadCodigo,
        @NotBlank String ubicacion,
        @NotNull Integer capacidad,
        String descripcion,
        BigDecimal tarifaHora,
        Boolean requiereAprobacion,
        Boolean activo,
        Integer orden) {
}

package pe.edu.unmsm.sayana.katu.dto;

import java.math.BigDecimal;

public record PrecioAdminResponse(
        Long id,
        Long servicioId,
        String servicioNombre,
        String facultadCodigo,
        BigDecimal precio) {
}

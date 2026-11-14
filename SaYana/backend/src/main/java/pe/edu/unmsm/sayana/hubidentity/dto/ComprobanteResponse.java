package pe.edu.unmsm.sayana.hubidentity.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ComprobanteResponse(
        Long id,
        String tipo,
        String serie,
        String numero,
        String concepto,
        String subsistema,
        BigDecimal monto,
        String moneda,
        String estado,
        LocalDateTime emitidoEn) {
}

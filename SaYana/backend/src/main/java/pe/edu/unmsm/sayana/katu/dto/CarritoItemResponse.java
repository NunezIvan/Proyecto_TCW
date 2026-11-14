package pe.edu.unmsm.sayana.katu.dto;

import java.math.BigDecimal;

public record CarritoItemResponse(
        Long id,
        String tipo,
        Long servicioId,
        Long packId,
        String nombre,
        String detalle,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal importe) {
}

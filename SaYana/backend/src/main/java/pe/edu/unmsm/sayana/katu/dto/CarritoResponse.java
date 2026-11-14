package pe.edu.unmsm.sayana.katu.dto;

import java.math.BigDecimal;
import java.util.List;

public record CarritoResponse(
        List<CarritoItemResponse> items,
        int cantidadItems,
        BigDecimal subtotal) {
}

package pe.edu.unmsm.sayana.katu.dto;

import java.math.BigDecimal;
import java.util.List;

public record PackResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        String imagen,
        BigDecimal precio,
        List<ItemPackResponse> items) {

    public record ItemPackResponse(Long servicioId, String nombre, Integer cantidad, BigDecimal precioReferencia) {
    }
}

package pe.edu.unmsm.sayana.katu.dto;

import java.math.BigDecimal;
import java.util.List;

public record PackAdminResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        BigDecimal precio,
        String imagen,
        boolean activo,
        List<ItemPackResponse> items) {

    public record ItemPackResponse(Long servicioId, String nombre, Integer cantidad) {
    }
}

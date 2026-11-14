package pe.edu.unmsm.sayana.katu.dto;

import java.math.BigDecimal;

public record ServicioResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        String tipo,
        Long categoriaId,
        String categoria,
        String categoriaSlug,
        String categoriaIcono,
        BigDecimal precio,
        Integer incluyeTramites,
        String imagen) {
}

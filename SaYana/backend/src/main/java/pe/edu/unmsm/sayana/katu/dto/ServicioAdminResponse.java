package pe.edu.unmsm.sayana.katu.dto;

import java.math.BigDecimal;

public record ServicioAdminResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        String tipo,
        Long categoriaId,
        String categoria,
        BigDecimal precioInterno,
        BigDecimal precioExterno,
        Integer incluyeTramites,
        String imagen,
        boolean activo) {
}

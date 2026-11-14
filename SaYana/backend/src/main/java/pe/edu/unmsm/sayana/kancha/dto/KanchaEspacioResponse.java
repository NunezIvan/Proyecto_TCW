package pe.edu.unmsm.sayana.kancha.dto;

import java.math.BigDecimal;

public record KanchaEspacioResponse(
        Long id,
        String codigo,
        String nombre,
        String tipo,
        String facultadCodigo,
        String facultadNombre,
        String ubicacion,
        Integer capacidad,
        String descripcion,
        BigDecimal tarifaHora,
        boolean requiereAprobacion,
        boolean activo) {
}

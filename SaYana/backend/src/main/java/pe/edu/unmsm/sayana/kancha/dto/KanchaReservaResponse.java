package pe.edu.unmsm.sayana.kancha.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record KanchaReservaResponse(
        Long id,
        String codigo,
        Long espacioId,
        String espacioNombre,
        String facultadCodigo,
        String facultadNombre,
        Long usuarioId,
        String usuarioNombre,
        String espacioTipo,
        String espacioUbicacion,
        Integer capacidad,
        BigDecimal tarifaHora,
        boolean requiereAprobacion,
        LocalDateTime inicio,
        LocalDateTime fin,
        String motivo,
        String estado,
        String observacion,
        BigDecimal total,
        LocalDateTime creadoEn,
        List<KanchaEventoResponse> eventos) {
}

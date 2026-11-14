package pe.edu.unmsm.sayana.kipu.dto;

import java.time.LocalDateTime;

public record MovimientoResponse(
        Long id,
        String origen,
        String destino,
        String accion,
        String actor,
        String nota,
        boolean publica,
        LocalDateTime creadoEn) {
}

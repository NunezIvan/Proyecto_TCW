package pe.edu.unmsm.sayana.hubidentity.dto;

import java.time.LocalDateTime;

public record NotificacionResponse(
        Long id,
        String tipo,
        String mensaje,
        String subsistema,
        String referenciaTipo,
        Long referenciaId,
        boolean leida,
        LocalDateTime creadoEn) {
}

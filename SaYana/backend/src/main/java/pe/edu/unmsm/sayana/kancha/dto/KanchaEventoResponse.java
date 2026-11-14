package pe.edu.unmsm.sayana.kancha.dto;

import java.time.LocalDateTime;

public record KanchaEventoResponse(
        String estado,
        String descripcion,
        String actor,
        LocalDateTime creadoEn) {
}

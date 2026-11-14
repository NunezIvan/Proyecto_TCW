package pe.edu.unmsm.sayana.kipu.dto;

import java.time.LocalDateTime;

public record EventoResponse(
        String estado,
        String descripcion,
        LocalDateTime creadoEn) {
}

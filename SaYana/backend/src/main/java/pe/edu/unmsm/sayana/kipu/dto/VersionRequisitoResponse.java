package pe.edu.unmsm.sayana.kipu.dto;

import java.time.LocalDateTime;

public record VersionRequisitoResponse(
        Long id,
        String archivoNombre,
        String subidoPorNombre,
        LocalDateTime creadoEn,
        String url) {
}

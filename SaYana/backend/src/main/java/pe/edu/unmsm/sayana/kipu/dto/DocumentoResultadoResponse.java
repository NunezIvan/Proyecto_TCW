package pe.edu.unmsm.sayana.kipu.dto;

import java.time.LocalDateTime;

public record DocumentoResultadoResponse(
        Long id,
        String nombre,
        String descripcion,
        String archivoNombre,
        String subidoPorNombre,
        LocalDateTime creadoEn,
        String url) {
}

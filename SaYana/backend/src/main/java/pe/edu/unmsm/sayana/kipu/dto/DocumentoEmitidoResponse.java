package pe.edu.unmsm.sayana.kipu.dto;

import java.time.LocalDateTime;

public record DocumentoEmitidoResponse(
        Long id,
        String nombre,
        String archivoNombre,
        String codigoVerificacion,
        LocalDateTime emitidoEn,
        String url) {
}

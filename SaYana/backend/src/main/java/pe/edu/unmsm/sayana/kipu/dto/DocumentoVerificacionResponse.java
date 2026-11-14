package pe.edu.unmsm.sayana.kipu.dto;

import java.time.LocalDateTime;

public record DocumentoVerificacionResponse(
        String codigo,
        boolean valido,
        String solicitudCodigo,
        String tramite,
        String facultad,
        String solicitante,
        LocalDateTime emitidoEn) {
}

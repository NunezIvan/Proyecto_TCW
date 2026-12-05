package pe.edu.unmsm.sayana.kipu.dto;

import java.time.LocalDateTime;
import java.util.List;

public record SolicitudDetalleResponse(
        Long id,
        String codigo,
        String asunto,
        Long tramiteId,
        String tramiteCodigo,
        String tramiteNombre,
        String tipo,
        String categoriaNombre,
        String facultadCodigo,
        String facultadNombre,
        String estado,
        String observacion,
        String celular,
        String correo,
        LocalDateTime creadoEn,
        LocalDateTime actualizadoEn,
        boolean propia,
        List<SolicitudRequisitoResponse> requisitos,
        List<EventoResponse> eventos,
        boolean puedeCorregir,
        boolean puedeRevisar,
        boolean puedePagar,
        boolean requierePago,
        String pagoEstado,
        String ordenCodigo,
        LocalDateTime ordenExpiraEn,
        Long comprobanteId,
        LocalDateTime pagoVigenteHasta,
        LocalDateTime pagoUsadoEn,
        LocalDateTime pagoReembolsadoEn,
        List<DocumentoEmitidoResponse> documentos,
        boolean requiereDocumentoResultado,
        String nombreDocumentoResultado,
        boolean puedeSubirDocumentoResultado,
        List<DocumentoResultadoResponse> documentosResultado,
        ExpedienteResponse expediente) {
}

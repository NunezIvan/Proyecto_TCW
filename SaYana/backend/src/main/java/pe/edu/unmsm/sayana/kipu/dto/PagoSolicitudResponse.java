package pe.edu.unmsm.sayana.kipu.dto;

public record PagoSolicitudResponse(
        Long solicitudId,
        String ordenCodigo,
        String pagoEstado) {
}

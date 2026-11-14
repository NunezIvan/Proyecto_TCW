package pe.edu.unmsm.sayana.kipu.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PagoAdminResponse(
        Long solicitudId,
        String solicitudCodigo,
        String solicitante,
        String tramite,
        String facultadCodigo,
        String facultadNombre,
        String pagoEstado,
        String ordenEstado,
        BigDecimal total,
        LocalDateTime pagadoEn,
        LocalDateTime vigenteHasta,
        LocalDateTime usadoEn,
        LocalDateTime reembolsadoEn,
        String notaReembolso) {
}

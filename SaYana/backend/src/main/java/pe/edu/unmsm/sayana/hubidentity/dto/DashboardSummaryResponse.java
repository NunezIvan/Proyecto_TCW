package pe.edu.unmsm.sayana.hubidentity.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record DashboardSummaryResponse(
        LocalDate desde,
        LocalDate hasta,
        String facultadCodigo,
        UsuariosIndicador usuarios,
        long sesiones,
        long notificaciones,
        ComprobantesIndicador comprobantes,
        SolicitudesIndicador solicitudes) {

    public record UsuariosIndicador(
            long total,
            long activos,
            long naturales,
            long juridicas,
            Map<String, Long> porPerfil) {
    }

    public record ComprobantesIndicador(
            long emitidos,
            BigDecimal montoTotal) {
    }

    public record SolicitudesIndicador(
            long total,
            long pendientes,
            long observadas,
            long aprobadas,
            long rechazadas,
            long vencidas,
            double promedioAtencionDias) {
    }
}

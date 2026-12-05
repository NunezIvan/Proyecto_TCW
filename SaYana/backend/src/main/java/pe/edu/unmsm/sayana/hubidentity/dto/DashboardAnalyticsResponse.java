package pe.edu.unmsm.sayana.hubidentity.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record DashboardAnalyticsResponse(
        LocalDate desde,
        LocalDate hasta,
        String facultadCodigo,
        String facultadNombre,
        General general,
        Katu katu,
        Kipu kipu,
        Kancha kancha) {

    public record General(
            long usuariosTotal,
            long usuariosActivos,
            long usuariosNuevos,
            long naturales,
            long juridicas,
            long sesiones,
            long notificaciones,
            long comprobantes,
            BigDecimal montoTotal,
            Map<String, Long> usuariosPorPerfil) {
    }

    public record Katu(
            long ordenes,
            long pagadas,
            long pendientes,
            long vencidas,
            long reembolsos,
            BigDecimal ingresos,
            BigDecimal ticketPromedio,
            double tasaPago,
            Map<String, Long> porEstado,
            List<MetodoPago> porMetodo,
            List<Ranking> topServicios,
            List<SerieMonto> ingresosPorDia) {
    }

    public record Kipu(
            long total,
            long pendientes,
            long observadas,
            long aprobadas,
            long rechazadas,
            long vencidas,
            double promedioAtencionDias,
            double tasaAprobacion,
            double slaCumplimiento,
            long pagosAplicados,
            long resenas,
            double resenaPromedio,
            Map<Integer, Long> resenasPorCalificacion,
            Map<String, Long> porEstado,
            List<Ranking> topTramites,
            List<SerieDia> solicitudesPorDia) {
    }

    public record Kancha(
            long espacios,
            long espaciosActivos,
            long reservas,
            long reservasPendientes,
            long reservasAprobadas,
            long reservasRechazadas,
            long reservasCanceladas,
            long incidencias,
            long incidenciasAbiertas,
            long incidenciasResueltas,
            long incidenciasVencidas,
            double promedioResolucionDias,
            double slaIncidencias,
            long horasReservadas,
            BigDecimal ingresosReservas,
            double ocupacionEstimada,
            long resenas,
            double resenaPromedio,
            Map<Integer, Long> resenasPorCalificacion,
            Map<String, Long> reservasPorEstado,
            Map<String, Long> incidenciasPorEstado,
            List<Ranking> topEspacios,
            List<Ranking> incidenciasPorCategoria,
            List<SerieDia> reservasPorDia,
            List<SerieDia> incidenciasPorDia) {
    }

    public record Ranking(String label, long cantidad, BigDecimal monto) {
    }

    public record MetodoPago(String metodo, long cantidad, BigDecimal monto) {
    }

    public record SerieDia(LocalDate fecha, long cantidad) {
    }

    public record SerieMonto(LocalDate fecha, BigDecimal monto) {
    }
}

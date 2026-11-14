package pe.edu.unmsm.sayana.kancha.dto;

public record KanchaResumenResponse(
        long espacios,
        long reservasPendientes,
        long reservasAprobadas,
        long incidenciasAbiertas,
        long incidenciasResueltas) {
}

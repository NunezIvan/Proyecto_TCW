package pe.edu.unmsm.sayana.kipu.dto;

import java.time.LocalDate;
import java.util.List;

public record ExpedienteResponse(
        Long dependenciaActualId,
        String dependenciaActualNombre,
        Long asignadoA,
        String asignadoNombre,
        Long siguienteDependenciaId,
        String siguienteDependenciaNombre,
        LocalDate fechaLimite,
        boolean vencida,
        boolean puedeDerivar,
        boolean puedeDevolver,
        boolean puedeAsignar,
        boolean puedeNota,
        List<RutaPasoResponse> ruta,
        List<MovimientoResponse> movimientos,
        List<NotaResponse> notas) {
}

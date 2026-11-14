package pe.edu.unmsm.sayana.kipu.dto;

import java.time.LocalDateTime;

public record SolicitudResumenResponse(
        Long id,
        String codigo,
        String asunto,
        String tramiteNombre,
        String facultadCodigo,
        String facultadNombre,
        String estado,
        String pagoEstado,
        LocalDateTime creadoEn,
        int requisitosTotal,
        int requisitosVistos,
        int requisitosObservados,
        Long dependenciaActualId,
        String dependenciaActualNombre,
        Long asignadoA,
        String asignadoNombre,
        java.time.LocalDate fechaLimite,
        boolean vencida) {
}

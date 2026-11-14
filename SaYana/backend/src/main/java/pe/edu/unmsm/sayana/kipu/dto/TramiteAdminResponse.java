package pe.edu.unmsm.sayana.kipu.dto;

import java.time.LocalDate;

public record TramiteAdminResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        Long categoriaId,
        String categoriaNombre,
        String facultadCodigo,
        String facultadNombre,
        String tipo,
        Long katuServicioId,
        String servicioNombre,
        boolean disponible,
        LocalDate cronogramaInicio,
        LocalDate cronogramaFin,
        Integer orden,
        boolean requiereDocumentoResultado,
        String nombreDocumentoResultado,
        long requisitos,
        long plantillas) {
}

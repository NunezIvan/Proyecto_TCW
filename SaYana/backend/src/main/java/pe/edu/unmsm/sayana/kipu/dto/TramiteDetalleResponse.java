package pe.edu.unmsm.sayana.kipu.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record TramiteDetalleResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        String categoriaSlug,
        String categoriaNombre,
        String facultadCodigo,
        String facultadNombre,
        String tipo,
        boolean requierePago,
        Long katuServicioId,
        BigDecimal precio,
        boolean disponible,
        LocalDate cronogramaInicio,
        LocalDate cronogramaFin,
        List<RequisitoResponse> requisitos,
        List<PlantillaResponse> plantillas,
        List<SolicitudResumenResponse> misSolicitudes) {
}

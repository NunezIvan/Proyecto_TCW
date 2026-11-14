package pe.edu.unmsm.sayana.kipu.dto;

import java.time.LocalDate;
import java.util.List;

public record TramitePublicoResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        String categoriaNombre,
        String facultadCodigo,
        String facultadNombre,
        String tipo,
        LocalDate cronogramaInicio,
        LocalDate cronogramaFin,
        List<RequisitoResponse> requisitos,
        List<PlantillaPublicaResponse> plantillas) {
}

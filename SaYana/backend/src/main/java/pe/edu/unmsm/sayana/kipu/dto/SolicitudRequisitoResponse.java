package pe.edu.unmsm.sayana.kipu.dto;

import java.time.LocalDateTime;
import java.util.List;

public record SolicitudRequisitoResponse(
        Long id,
        Long requisitoId,
        String nombre,
        boolean admiteArchivo,
        Long dependenciaId,
        String dependenciaNombre,
        String condicionPerfil,
        String estado,
        String observacion,
        String archivoNombre,
        boolean tieneArchivo,
        String revisadoPorNombre,
        LocalDateTime revisadoEn,
        List<VersionRequisitoResponse> versiones) {
}

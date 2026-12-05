package pe.edu.unmsm.sayana.kancha.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record KanchaIncidenciaResponse(
        Long id,
        String codigo,
        Long usuarioId,
        Long espacioId,
        String espacioNombre,
        String facultadCodigo,
        String facultadNombre,
        String categoriaNombre,
        String categoriaIcono,
        String prioridad,
        String descripcion,
        String ubicacion,
        String estado,
        String usuarioNombre,
        Long asignadoA,
        String asignadoNombre,
        String fotoNombre,
        boolean tieneFoto,
        LocalDate fechaLimite,
        String observacion,
        LocalDateTime creadoEn,
        List<KanchaEventoResponse> eventos) {
}

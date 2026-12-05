package pe.edu.unmsm.sayana.shared.resenas.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record ResenaBandejaResponse(
        String modulo,
        long total,
        double promedio,
        Map<Integer, Long> distribucion,
        List<Item> items) {

    public record Item(
            Long id,
            String tipo,
            Long referenciaId,
            String referenciaCodigo,
            String referenciaTitulo,
            String referenciaEstado,
            String usuarioNombre,
            Integer calificacion,
            String comentario,
            String facultadCodigo,
            String facultadNombre,
            LocalDateTime creadoEn) {
    }
}

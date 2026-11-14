package pe.edu.unmsm.sayana.kipu.dto;

public record RutaPasoResponse(
        Long dependenciaId,
        String codigo,
        String nombre,
        Integer orden,
        Integer plazoDias) {
}

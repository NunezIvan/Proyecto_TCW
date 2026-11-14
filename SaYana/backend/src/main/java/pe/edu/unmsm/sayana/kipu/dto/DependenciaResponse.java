package pe.edu.unmsm.sayana.kipu.dto;

public record DependenciaResponse(
        Long id,
        String facultadCodigo,
        String codigo,
        String nombre,
        Integer orden,
        boolean activo) {
}

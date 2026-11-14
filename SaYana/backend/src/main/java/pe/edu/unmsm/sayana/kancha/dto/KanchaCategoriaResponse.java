package pe.edu.unmsm.sayana.kancha.dto;

public record KanchaCategoriaResponse(
        Long id,
        String nombre,
        String icono,
        boolean activo,
        Integer orden) {
}

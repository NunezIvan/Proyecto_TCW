package pe.edu.unmsm.sayana.hubidentity.dto;

public record CatalogoItemResponse(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        boolean activo) {
}

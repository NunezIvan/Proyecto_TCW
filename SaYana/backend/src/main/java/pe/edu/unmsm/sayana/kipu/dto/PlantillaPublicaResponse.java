package pe.edu.unmsm.sayana.kipu.dto;

public record PlantillaPublicaResponse(
        Long id,
        String nombre,
        String descripcion,
        String archivoNombre,
        String url) {
}

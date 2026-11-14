package pe.edu.unmsm.sayana.kipu.dto;

public record PlantillaResponse(
        Long id,
        String nombre,
        String descripcion,
        String archivoNombre,
        String url) {
}

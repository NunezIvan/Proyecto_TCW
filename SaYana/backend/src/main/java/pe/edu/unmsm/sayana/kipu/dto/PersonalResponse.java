package pe.edu.unmsm.sayana.kipu.dto;

public record PersonalResponse(
        Long id,
        String nombre,
        String correo,
        boolean asignado) {
}

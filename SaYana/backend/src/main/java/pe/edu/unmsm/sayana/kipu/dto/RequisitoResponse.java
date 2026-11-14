package pe.edu.unmsm.sayana.kipu.dto;

public record RequisitoResponse(
        Long id,
        String nombre,
        String descripcion,
        boolean obligatorio,
        boolean admiteArchivo,
        String condicionPerfil,
        Integer orden) {
}

package pe.edu.unmsm.sayana.hubidentity.dto;

import java.time.LocalDateTime;
import java.util.List;

public record UsuarioAdminResponse(
        Long id,
        String nombre,
        String correo,
        String tipoDocumento,
        String numeroDocumento,
        List<String> roles,
        String perfil,
        String organizacion,
        String facultadCodigo,
        String facultad,
        List<AmbitoResumen> ambitos,
        boolean activo,
        LocalDateTime creadoEn) {
}

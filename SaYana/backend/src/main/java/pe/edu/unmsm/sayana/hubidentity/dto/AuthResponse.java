package pe.edu.unmsm.sayana.hubidentity.dto;

public record AuthResponse(
        String token,
        String tipo,
        java.time.LocalDateTime expiraEn,
        UsuarioResumen usuario) {
}

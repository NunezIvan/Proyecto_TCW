package pe.edu.unmsm.sayana.hubidentity.dto;

import java.util.List;

public record UsuarioResumen(
        Long id,
        String correo,
        String nombre,
        List<String> roles,
        List<String> rolesGlobales,
        String perfil,
        String organizacion,
        String facultad,
        String unidepCodigo,
        List<AmbitoResumen> ambitos) {
}

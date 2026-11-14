package pe.edu.unmsm.sayana.hubidentity.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PerfilResponse(
        Long id,
        String correo,
        String nombre,
        String tipoDocumento,
        String numeroDocumento,
        String nombres,
        String apellidoPaterno,
        String apellidoMaterno,
        String razonSocial,
        String representante,
        String correoPersonal,
        String celular,
        String telefonoFijo,
        String sexo,
        String estadoCivil,
        LocalDate fechaNacimiento,
        String direccion,
        String distrito,
        String provincia,
        String departamento,
        String referencia,
        String perfil,
        String organizacion,
        List<String> roles,
        LocalDateTime creadoEn) {
}

package pe.edu.unmsm.sayana.hubidentity.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record UsuarioAltaRequest(
        @NotBlank(message = "El tipo de documento es obligatorio")
        String tipoDocumento,

        @NotBlank(message = "El número de documento es obligatorio")
        @Size(max = 20, message = "El número de documento no debe superar 20 caracteres")
        String numeroDocumento,

        @Size(max = 120, message = "Los nombres no deben superar 120 caracteres")
        String nombres,

        @Size(max = 120, message = "Los apellidos no deben superar 120 caracteres")
        String apellidos,

        @Size(max = 200, message = "La razón social no debe superar 200 caracteres")
        String razonSocial,

        @Size(max = 200, message = "El representante no debe superar 200 caracteres")
        String representante,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
        String password,

        String rol,

        String perfil,

        String facultadCodigo,

        @Valid
        List<AmbitoRequest> ambitos) {
}

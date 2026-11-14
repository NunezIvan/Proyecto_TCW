package pe.edu.unmsm.sayana.hubidentity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegistroLegalRequest(
        @NotBlank(message = "El RUC es obligatorio")
        @Pattern(regexp = "\\d{11}", message = "El RUC debe tener 11 dígitos numéricos")
        String ruc,

        @NotBlank(message = "La razón social es obligatoria")
        @Size(max = 200, message = "La razón social no debe superar 200 caracteres")
        String razonSocial,

        @NotBlank(message = "El representante legal es obligatorio")
        @Size(max = 200, message = "El representante no debe superar 200 caracteres")
        String representante,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido")
        @Size(max = 150, message = "El correo no debe superar 150 caracteres")
        String correo,

        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
        String password,

        @Size(max = 20, message = "El teléfono no debe superar 20 caracteres")
        String telefono) {
}

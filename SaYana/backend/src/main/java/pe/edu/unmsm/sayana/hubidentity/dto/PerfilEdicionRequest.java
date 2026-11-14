package pe.edu.unmsm.sayana.hubidentity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PerfilEdicionRequest(
        @Size(max = 120, message = "Los nombres no deben superar 120 caracteres")
        String nombres,

        @Size(max = 120, message = "El apellido paterno no debe superar 120 caracteres")
        String apellidoPaterno,

        @Size(max = 120, message = "El apellido materno no debe superar 120 caracteres")
        String apellidoMaterno,

        @Size(max = 200, message = "La razón social no debe superar 200 caracteres")
        String razonSocial,

        @Size(max = 200, message = "El representante no debe superar 200 caracteres")
        String representante,

        @Email(message = "El correo personal no es válido")
        @Size(max = 150, message = "El correo personal no debe superar 150 caracteres")
        String correoPersonal,

        @Size(max = 20, message = "El celular no debe superar 20 caracteres")
        String celular,

        @Size(max = 20, message = "El teléfono fijo no debe superar 20 caracteres")
        String telefonoFijo,

        @Size(max = 1, message = "El sexo no es válido")
        String sexo,

        @Size(max = 20, message = "El estado civil no debe superar 20 caracteres")
        String estadoCivil,

        LocalDate fechaNacimiento,

        @Size(max = 200, message = "La dirección no debe superar 200 caracteres")
        String direccion,

        @Size(max = 100, message = "El distrito no debe superar 100 caracteres")
        String distrito,

        @Size(max = 100, message = "La provincia no debe superar 100 caracteres")
        String provincia,

        @Size(max = 100, message = "El departamento no debe superar 100 caracteres")
        String departamento,

        @Size(max = 200, message = "La referencia no debe superar 200 caracteres")
        String referencia) {
}

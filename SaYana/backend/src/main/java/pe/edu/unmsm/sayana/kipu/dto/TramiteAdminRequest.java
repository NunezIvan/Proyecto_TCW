package pe.edu.unmsm.sayana.kipu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record TramiteAdminRequest(
        @NotBlank(message = "El código es obligatorio")
        @Size(max = 20, message = "El código no debe superar 20 caracteres")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 160, message = "El nombre no debe superar 160 caracteres")
        String nombre,

        @Size(max = 1000, message = "La descripción no debe superar 1000 caracteres")
        String descripcion,

        @NotNull(message = "La categoría es obligatoria")
        Long categoriaId,

        @NotBlank(message = "La facultad es obligatoria")
        String facultadCodigo,

        @NotBlank(message = "El tipo es obligatorio")
        String tipo,

        Long katuServicioId,
        Boolean disponible,
        LocalDate cronogramaInicio,
        LocalDate cronogramaFin,
        Integer orden,
        Boolean requiereDocumentoResultado,
        @Size(max = 160, message = "El nombre del documento no debe superar 160 caracteres")
        String nombreDocumentoResultado) {
}

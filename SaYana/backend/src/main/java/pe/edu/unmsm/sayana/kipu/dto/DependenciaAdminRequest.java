package pe.edu.unmsm.sayana.kipu.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DependenciaAdminRequest(
        Long id,
        @NotBlank String facultadCodigo,
        @NotBlank @Size(max = 20) String codigo,
        @NotBlank @Size(max = 120) String nombre,
        Integer orden,
        Boolean activo) {
}

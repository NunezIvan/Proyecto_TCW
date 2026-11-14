package pe.edu.unmsm.sayana.kancha.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record KanchaIncidenciaRequest(
        @NotNull Long categoriaId,
        Long espacioId,
        @NotBlank String prioridad,
        @NotBlank @Size(max = 500) String descripcion,
        @NotBlank @Size(max = 200) String ubicacion,
        BigDecimal latitud,
        BigDecimal longitud) {
}

package pe.edu.unmsm.sayana.kipu.dto;

import jakarta.validation.constraints.NotNull;

public record RutaPasoRequest(
        @NotNull Long dependenciaId,
        Integer plazoDias) {
}

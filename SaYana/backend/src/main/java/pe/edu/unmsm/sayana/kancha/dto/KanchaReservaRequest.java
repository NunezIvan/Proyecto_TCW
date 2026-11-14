package pe.edu.unmsm.sayana.kancha.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record KanchaReservaRequest(
        @NotNull Long espacioId,
        @NotNull LocalDateTime inicio,
        @NotNull LocalDateTime fin,
        @NotBlank String motivo) {
}

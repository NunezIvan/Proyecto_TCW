package pe.edu.unmsm.sayana.kancha.dto;

import jakarta.validation.constraints.NotNull;

public record KanchaAsignarRequest(@NotNull Long usuarioId) {
}

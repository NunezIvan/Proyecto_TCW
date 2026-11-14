package pe.edu.unmsm.sayana.katu.dto;

import jakarta.validation.constraints.NotNull;

public record EstadoKatuRequest(@NotNull(message = "El estado es obligatorio") Boolean activo) {
}

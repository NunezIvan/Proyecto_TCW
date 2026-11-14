package pe.edu.unmsm.sayana.katu.dto;

import jakarta.validation.constraints.Min;

public record ActualizarCantidadRequest(@Min(0) Integer cantidad) {
}

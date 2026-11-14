package pe.edu.unmsm.sayana.katu.dto;

import jakarta.validation.constraints.Min;

public record AgregarItemRequest(Long servicioId, Long packId, String facultad, @Min(1) Integer cantidad) {
}

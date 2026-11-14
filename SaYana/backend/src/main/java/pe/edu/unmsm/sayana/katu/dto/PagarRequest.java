package pe.edu.unmsm.sayana.katu.dto;

import jakarta.validation.constraints.NotBlank;

public record PagarRequest(@NotBlank String metodo) {
}

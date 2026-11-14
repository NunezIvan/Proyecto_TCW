package pe.edu.unmsm.sayana.kancha.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record KanchaRevisionRequest(
        @NotBlank String estado,
        @Size(max = 300) String observacion) {
}

package pe.edu.unmsm.sayana.shared.resenas.dto;

import jakarta.validation.constraints.*;

public record ResenaRequest(
    @NotBlank String modulo,
    @NotBlank String tipo,
    @NotNull Long referenciaId,
    @NotNull @Min(1) @Max(5) Integer calificacion,
    @Size(max = 500) String comentario) {}

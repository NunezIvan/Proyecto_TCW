package pe.edu.unmsm.sayana.kipu.dto;

import java.time.LocalDateTime;

public record NotaResponse(
        Long id,
        String actor,
        String texto,
        LocalDateTime creadaEn) {
}

package pe.edu.unmsm.sayana.kancha.dto;

import java.time.LocalDateTime;

public record KanchaIntervaloResponse(
        LocalDateTime inicio,
        LocalDateTime fin,
        String estado) {
}

package pe.edu.unmsm.sayana.hubidentity.dto;

import java.util.List;

public record NotificacionesResponse(
        List<NotificacionResponse> items,
        long noLeidas) {
}

package pe.edu.unmsm.sayana.hubidentity.dto;

import java.time.LocalDateTime;
import java.util.List;
import pe.edu.unmsm.sayana.shared.notificaciones.DetalleNotificacion;

public record NotificacionDetalleResponse(
        Long id,
        String tipo,
        String mensaje,
        String subsistema,
        boolean leida,
        LocalDateTime creadoEn,
        String referenciaTipo,
        Long referenciaId,
        List<DetalleNotificacion> detalle) {
}

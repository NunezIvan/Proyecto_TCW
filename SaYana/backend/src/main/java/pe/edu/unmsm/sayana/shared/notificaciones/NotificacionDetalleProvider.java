package pe.edu.unmsm.sayana.shared.notificaciones;

import java.util.List;

/** Enriquecen el detalle de una notificación según su referencia (comprobante, solicitud, ...). */
public interface NotificacionDetalleProvider {

    String tipo();

    List<DetalleNotificacion> detalle(Long referenciaId, Long usuarioId);
}

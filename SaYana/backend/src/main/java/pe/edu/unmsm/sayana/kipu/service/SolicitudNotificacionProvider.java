package pe.edu.unmsm.sayana.kipu.service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pe.edu.unmsm.sayana.hubidentity.domain.Facultad;
import pe.edu.unmsm.sayana.hubidentity.repository.FacultadRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitud;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramiteRepository;
import pe.edu.unmsm.sayana.shared.notificaciones.DetalleNotificacion;
import pe.edu.unmsm.sayana.shared.notificaciones.NotificacionDetalleProvider;

@Component
@RequiredArgsConstructor
public class SolicitudNotificacionProvider implements NotificacionDetalleProvider {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final KipuSolicitudRepository solicitudRepository;
    private final KipuTramiteRepository tramiteRepository;
    private final FacultadRepository facultadRepository;

    @Override
    public String tipo() {
        return "SOLICITUD";
    }

    @Override
    public List<DetalleNotificacion> detalle(Long referenciaId, Long usuarioId) {
        return solicitudRepository.findByIdAndUsuarioId(referenciaId, usuarioId)
                .map(this::filas)
                .orElseGet(List::of);
    }

    private List<DetalleNotificacion> filas(KipuSolicitud solicitud) {
        String tramite = tramiteRepository.findById(solicitud.getTramiteId())
                .map(t -> t.getNombre()).orElse("-");
        String facultad = facultadRepository.findByCodigo(solicitud.getFacultadCodigo())
                .map(Facultad::getNombre).orElse(solicitud.getFacultadCodigo());
        return List.of(
                new DetalleNotificacion("Solicitud", solicitud.getCodigo()),
                new DetalleNotificacion("Trámite", tramite),
                new DetalleNotificacion("Asunto", solicitud.getAsunto()),
                new DetalleNotificacion("Facultad", facultad),
                new DetalleNotificacion("Estado", solicitud.getEstado()),
                new DetalleNotificacion("Registrada", solicitud.getCreadoEn().format(FECHA)));
    }
}

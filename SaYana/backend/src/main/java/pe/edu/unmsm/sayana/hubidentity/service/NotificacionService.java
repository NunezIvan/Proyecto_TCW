package pe.edu.unmsm.sayana.hubidentity.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.domain.Notificacion;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.dto.NotificacionDetalleResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.NotificacionResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.NotificacionesResponse;
import pe.edu.unmsm.sayana.hubidentity.repository.NotificacionRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;
import pe.edu.unmsm.sayana.shared.notificaciones.DetalleNotificacion;
import pe.edu.unmsm.sayana.shared.notificaciones.NotificacionDetalleProvider;

@Service
@RequiredArgsConstructor
public class NotificacionService {

    private final NotificacionRepository notificacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final List<NotificacionDetalleProvider> detalleProviders;

    @Transactional(readOnly = true)
    public NotificacionesResponse listar(Long usuarioId) {
        List<NotificacionResponse> items = notificacionRepository
                .findByUsuarioIdOrderByCreadoEnDesc(usuarioId)
                .stream()
                .map(this::aRespuesta)
                .toList();
        long noLeidas = notificacionRepository.countByUsuarioIdAndLeidaFalse(usuarioId);
        return new NotificacionesResponse(items, noLeidas);
    }

    @Transactional(readOnly = true)
    public NotificacionDetalleResponse detalle(Long usuarioId, Long notificacionId) {
        Notificacion notificacion = notificacionRepository.findByIdAndUsuarioId(notificacionId, usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADA",
                        "La notificación no existe"));
        List<DetalleNotificacion> detalle = List.of();
        if (notificacion.getReferenciaTipo() != null && notificacion.getReferenciaId() != null) {
            detalle = detalleProviders.stream()
                    .filter(provider -> provider.tipo().equalsIgnoreCase(notificacion.getReferenciaTipo()))
                    .findFirst()
                    .map(provider -> provider.detalle(notificacion.getReferenciaId(), usuarioId))
                    .orElse(List.of());
        }
        return new NotificacionDetalleResponse(
                notificacion.getId(),
                notificacion.getTipo(),
                notificacion.getMensaje(),
                notificacion.getSubsistema(),
                notificacion.isLeida(),
                notificacion.getCreadoEn(),
                notificacion.getReferenciaTipo(),
                notificacion.getReferenciaId(),
                detalle);
    }

    @Transactional
    public void marcarLeida(Long usuarioId, Long notificacionId) {
        Notificacion notificacion = notificacionRepository.findByIdAndUsuarioId(notificacionId, usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADA",
                        "La notificación no existe"));
        notificacion.setLeida(true);
        notificacionRepository.save(notificacion);
    }

    @Transactional
    public void eliminar(Long usuarioId, Long notificacionId) {
        Notificacion notificacion = notificacionRepository.findByIdAndUsuarioId(notificacionId, usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADA",
                        "La notificación no existe"));
        notificacionRepository.delete(notificacion);
    }

    @Transactional
    public void eliminarTodas(Long usuarioId) {
        notificacionRepository.deleteByUsuarioId(usuarioId);
    }

    @Transactional
    public NotificacionResponse registrarEvento(Long usuarioId, String tipo, String mensaje) {
        return registrarEvento(usuarioId, null, tipo, mensaje, null, null);
    }

    @Transactional
    public NotificacionResponse registrarEvento(Long usuarioId, String subsistema, String tipo, String mensaje,
                                                 String referenciaTipo, Long referenciaId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USUARIO_NO_ENCONTRADO",
                        "El usuario no existe"));
        Notificacion notificacion = new Notificacion();
        notificacion.setUsuario(usuario);
        notificacion.setSubsistema(subsistema);
        notificacion.setTipo(tipo);
        notificacion.setMensaje(mensaje);
        notificacion.setReferenciaTipo(referenciaTipo);
        notificacion.setReferenciaId(referenciaId);
        notificacionRepository.save(notificacion);
        return aRespuesta(notificacion);
    }

    private NotificacionResponse aRespuesta(Notificacion notificacion) {
        return new NotificacionResponse(
                notificacion.getId(),
                notificacion.getTipo(),
                notificacion.getMensaje(),
                notificacion.getSubsistema(),
                notificacion.getReferenciaTipo(),
                notificacion.getReferenciaId(),
                notificacion.isLeida(),
                notificacion.getCreadoEn());
    }
}

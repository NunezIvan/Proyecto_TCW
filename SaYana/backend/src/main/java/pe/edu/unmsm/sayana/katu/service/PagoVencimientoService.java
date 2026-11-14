package pe.edu.unmsm.sayana.katu.service;

import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.service.NotificacionService;
import pe.edu.unmsm.sayana.katu.domain.Orden;
import pe.edu.unmsm.sayana.katu.repository.OrdenRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitud;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitudEvento;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudEventoRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRepository;

@Service
@RequiredArgsConstructor
public class PagoVencimientoService {

    private static final Logger log = LoggerFactory.getLogger(PagoVencimientoService.class);

    private final OrdenRepository ordenRepository;
    private final KipuSolicitudRepository solicitudRepository;
    private final KipuSolicitudEventoRepository eventoRepository;
    private final NotificacionService notificacionService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void vencer(Long solicitudId, Long ordenId, Long actorId) {
        solicitudRepository.findById(solicitudId).ifPresent(solicitud ->
                ordenRepository.findById(ordenId).ifPresent(orden ->
                        aplicarVencimiento(solicitud, orden, actorId)));
    }

    @Scheduled(cron = "0 15 3 * * *")
    @Transactional
    public void vencerPendientes() {
        List<Orden> vencidas = ordenRepository.findByEstadoAndVigenteHastaBefore(
                "PAGADA", LocalDateTime.now());
        for (Orden orden : vencidas) {
            solicitudRepository.findByOrdenId(orden.getId()).ifPresent(solicitud -> {
                vencer(solicitud.getId(), orden.getId(), null);
                log.info("Kipu: pago vencido de la solicitud {}", solicitud.getCodigo());
            });
        }
    }

    private void aplicarVencimiento(KipuSolicitud solicitud, Orden orden, Long actorId) {
        orden.setEstado("REEMBOLSO_PENDIENTE");
        ordenRepository.save(orden);
        solicitud.setPagoEstado("REEMBOLSO_PENDIENTE");
        solicitudRepository.save(solicitud);

        KipuSolicitudEvento evento = new KipuSolicitudEvento();
        evento.setSolicitudId(solicitud.getId());
        evento.setEstado("REEMBOLSO");
        evento.setDescripcion("Pago de tasa vencido sin usar; pendiente de reembolso.");
        evento.setActorId(actorId);
        eventoRepository.save(evento);
        notificacionService.registrarEvento(solicitud.getUsuarioId(), "KIPU", "REEMBOLSO",
                "El pago de la tasa de tu solicitud " + solicitud.getCodigo()
                        + " venció sin usarse; el reembolso está pendiente.",
                "SOLICITUD", solicitud.getId());
    }
}

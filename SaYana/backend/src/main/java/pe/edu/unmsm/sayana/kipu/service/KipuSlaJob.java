package pe.edu.unmsm.sayana.kipu.service;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.service.NotificacionService;
import pe.edu.unmsm.sayana.kipu.domain.KipuDependencia;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitud;
import pe.edu.unmsm.sayana.kipu.domain.UsuarioDependencia;
import pe.edu.unmsm.sayana.kipu.repository.KipuDependenciaRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRepository;
import pe.edu.unmsm.sayana.kipu.repository.UsuarioDependenciaRepository;

@Service
@RequiredArgsConstructor
public class KipuSlaJob {

    private static final Logger log = LoggerFactory.getLogger(KipuSlaJob.class);

    private final KipuSolicitudRepository solicitudRepository;
    private final KipuDependenciaRepository dependenciaRepository;
    private final UsuarioDependenciaRepository usuarioDependenciaRepository;
    private final NotificacionService notificacionService;

    @Scheduled(cron = "0 0 8 * * *")
    @Transactional
    public void alertarVencimientos() {
        List<KipuSolicitud> solicitudes = solicitudRepository.findByEstadoInAndFechaLimiteLessThanEqual(
                List.of("REGISTRADO", "EN_REVISION", "CORREGIDO", "DERIVADO"), LocalDate.now());
        for (KipuSolicitud solicitud : solicitudes) {
            KipuDependencia dependencia = solicitud.getDependenciaActualId() == null ? null
                    : dependenciaRepository.findById(solicitud.getDependenciaActualId()).orElse(null);
            String unidad = dependencia == null ? "la unidad" : dependencia.getNombre();
            if (solicitud.getAsignadoA() != null) {
                notificacionService.registrarEvento(solicitud.getAsignadoA(), "KIPU", "SLA",
                        "El expediente " + solicitud.getCodigo() + " venció en " + unidad + ".",
                        "SOLICITUD", solicitud.getId());
            } else if (solicitud.getDependenciaActualId() != null) {
                for (UsuarioDependencia asignacion : usuarioDependenciaRepository
                        .findByDependenciaId(solicitud.getDependenciaActualId())) {
                    notificacionService.registrarEvento(asignacion.getUsuarioId(), "KIPU", "SLA",
                            "El expediente " + solicitud.getCodigo() + " venció en " + unidad + ".",
                            "SOLICITUD", solicitud.getId());
                }
            }
            log.info("Kipu: alerta de SLA para {}", solicitud.getCodigo());
        }
    }
}

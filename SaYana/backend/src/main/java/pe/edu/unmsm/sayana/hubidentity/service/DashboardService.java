package pe.edu.unmsm.sayana.hubidentity.service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.domain.PerfilInstitucional;
import pe.edu.unmsm.sayana.hubidentity.domain.TipoPersona;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardSummaryResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardSummaryResponse.ComprobantesIndicador;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardSummaryResponse.SolicitudesIndicador;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardSummaryResponse.UsuariosIndicador;
import pe.edu.unmsm.sayana.hubidentity.repository.ComprobanteRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.NotificacionRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.PersonaRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.SesionRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitud;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRepository;
import pe.edu.unmsm.sayana.shared.security.PermisoService;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final SesionRepository sesionRepository;
    private final NotificacionRepository notificacionRepository;
    private final ComprobanteRepository comprobanteRepository;
    private final KipuSolicitudRepository solicitudKipuRepository;
    private final PermisoService permisoService;

    @Transactional(readOnly = true)
    public DashboardSummaryResponse resumen(Long actorId, LocalDate desde, LocalDate hasta,
                                            String facultadSolicitada) {
        LocalDateTime inicio = desde.atStartOfDay();
        LocalDateTime fin = hasta.plusDays(1).atStartOfDay();
        String facultad = permisoService.facultadEfectiva(actorId, facultadSolicitada);

        Map<String, Long> porPerfil = new LinkedHashMap<>();
        for (PerfilInstitucional perfil : PerfilInstitucional.values()) {
            porPerfil.put(perfil.name(), 0L);
        }
        List<Object[]> perfiles = facultad == null
                ? usuarioRepository.contarPorPerfil()
                : usuarioRepository.contarPorPerfilPorFacultad(facultad);
        for (Object[] fila : perfiles) {
            porPerfil.put(((PerfilInstitucional) fila[0]).name(), (Long) fila[1]);
        }

        long total;
        long activos;
        long naturales;
        long juridicas;
        if (facultad == null) {
            total = usuarioRepository.count();
            activos = usuarioRepository.countByActivoTrue();
            naturales = personaRepository.countByTipo(TipoPersona.NATURAL);
            juridicas = personaRepository.countByTipo(TipoPersona.JURIDICA);
        } else {
            total = usuarioRepository.countByUnidepCodigo(facultad);
            activos = usuarioRepository.countByUnidepCodigoAndActivoTrue(facultad);
            naturales = 0;
            juridicas = 0;
            for (Object[] fila : usuarioRepository.contarPersonasPorTipoPorFacultad(facultad)) {
                if (fila[0] == TipoPersona.NATURAL) {
                    naturales = (Long) fila[1];
                } else if (fila[0] == TipoPersona.JURIDICA) {
                    juridicas = (Long) fila[1];
                }
            }
        }

        UsuariosIndicador usuarios = new UsuariosIndicador(total, activos, naturales, juridicas, porPerfil);
        long sesiones = facultad == null
                ? sesionRepository.countByEmitidoEnBetween(inicio, fin)
                : sesionRepository.countByFacultadEntre(facultad, inicio, fin);
        long notificaciones = facultad == null
                ? notificacionRepository.countByCreadoEnBetween(inicio, fin)
                : notificacionRepository.countByFacultadEntre(facultad, inicio, fin);
        long comprobantes = facultad == null
                ? comprobanteRepository.countByEmitidoEnBetween(inicio, fin)
                : comprobanteRepository.countByFacultadEntre(facultad, inicio, fin);
        BigDecimal monto = facultad == null
                ? comprobanteRepository.sumarMontoEntre(inicio, fin)
                : comprobanteRepository.sumarMontoEntreFacultad(facultad, inicio, fin);

        List<KipuSolicitud> solicitudes = facultad == null
                ? solicitudKipuRepository.findByCreadoEnBetween(inicio, fin)
                : solicitudKipuRepository.findByFacultadCodigoAndCreadoEnBetween(facultad, inicio, fin);
        long pendientes = solicitudes.stream()
                .filter(solicitud -> List.of("REGISTRADO", "CORREGIDO").contains(solicitud.getEstado()))
                .count();
        long observadas = solicitudes.stream().filter(solicitud -> "OBSERVADO".equals(solicitud.getEstado()))
                .count();
        long aprobadas = solicitudes.stream().filter(solicitud -> "APROBADO".equals(solicitud.getEstado()))
                .count();
        long rechazadas = solicitudes.stream().filter(solicitud -> "RECHAZADO".equals(solicitud.getEstado()))
                .count();
        long vencidas = solicitudes.stream()
                .filter(solicitud -> solicitud.getFechaLimite() != null
                        && solicitud.getFechaLimite().isBefore(LocalDate.now())
                        && List.of("REGISTRADO", "EN_REVISION", "CORREGIDO", "DERIVADO")
                                .contains(solicitud.getEstado()))
                .count();
        double promedio = solicitudes.stream()
                .filter(solicitud -> List.of("APROBADO", "RECHAZADO").contains(solicitud.getEstado()))
                .filter(solicitud -> solicitud.getCreadoEn() != null && solicitud.getActualizadoEn() != null)
                .mapToLong(solicitud -> Duration.between(solicitud.getCreadoEn(), solicitud.getActualizadoEn())
                        .toMinutes())
                .average()
                .orElse(0);
        double promedioDias = Math.round(promedio / 1440.0 * 10) / 10.0;

        return new DashboardSummaryResponse(
                desde,
                hasta,
                facultad,
                usuarios,
                sesiones,
                notificaciones,
                new ComprobantesIndicador(comprobantes, monto == null ? BigDecimal.ZERO : monto),
                new SolicitudesIndicador(solicitudes.size(), pendientes, observadas, aprobadas, rechazadas,
                        vencidas, promedioDias));
    }
}

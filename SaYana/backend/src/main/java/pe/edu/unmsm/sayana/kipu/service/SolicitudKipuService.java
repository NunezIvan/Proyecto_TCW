package pe.edu.unmsm.sayana.kipu.service;

import java.security.SecureRandom;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.unmsm.sayana.hubidentity.domain.Facultad;
import pe.edu.unmsm.sayana.hubidentity.domain.Persona;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.repository.FacultadRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.hubidentity.service.NotificacionService;
import pe.edu.unmsm.sayana.katu.domain.Orden;
import pe.edu.unmsm.sayana.katu.dto.OrdenResponse;
import pe.edu.unmsm.sayana.katu.repository.OrdenRepository;
import pe.edu.unmsm.sayana.katu.service.OrdenService;
import pe.edu.unmsm.sayana.kipu.domain.KipuDependencia;
import pe.edu.unmsm.sayana.kipu.domain.KipuExpedienteMovimiento;
import pe.edu.unmsm.sayana.kipu.domain.KipuFeriado;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitud;
import pe.edu.unmsm.sayana.kipu.domain.KipuDocumentoResultado;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitudNota;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitudRequisitoVersion;
import pe.edu.unmsm.sayana.kipu.domain.UsuarioDependencia;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitudEvento;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitudRequisito;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramite;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramiteRuta;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramiteRequisito;
import pe.edu.unmsm.sayana.kipu.dto.AsignarRequest;
import pe.edu.unmsm.sayana.kipu.dto.CorreccionRequest;
import pe.edu.unmsm.sayana.kipu.dto.DerivarRequest;
import pe.edu.unmsm.sayana.kipu.dto.DevolverRequest;
import pe.edu.unmsm.sayana.kipu.dto.DependenciaResponse;
import pe.edu.unmsm.sayana.kipu.dto.ExpedienteResponse;
import pe.edu.unmsm.sayana.kipu.dto.MovimientoResponse;
import pe.edu.unmsm.sayana.kipu.dto.NotaRequest;
import pe.edu.unmsm.sayana.kipu.dto.NotaResponse;
import pe.edu.unmsm.sayana.kipu.dto.VersionRequisitoResponse;
import pe.edu.unmsm.sayana.kipu.dto.RutaPasoResponse;
import pe.edu.unmsm.sayana.kipu.dto.CrearSolicitudRequest;
import pe.edu.unmsm.sayana.kipu.dto.DocumentoEmitidoResponse;
import pe.edu.unmsm.sayana.kipu.dto.DocumentoResultadoResponse;
import pe.edu.unmsm.sayana.kipu.dto.EventoResponse;
import pe.edu.unmsm.sayana.kipu.dto.PagoSolicitudResponse;
import pe.edu.unmsm.sayana.kipu.dto.RevisionRequisitoRequest;
import pe.edu.unmsm.sayana.kipu.dto.RevisionRequest;
import pe.edu.unmsm.sayana.kipu.dto.SolicitudDetalleResponse;
import pe.edu.unmsm.sayana.kipu.dto.SolicitudRequisitoResponse;
import pe.edu.unmsm.sayana.kipu.dto.SolicitudResumenResponse;
import pe.edu.unmsm.sayana.kipu.repository.KipuDependenciaRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuDocumentoResultadoRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuExpedienteMovimientoRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuFeriadoRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudEventoRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRequisitoVersionRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudNotaRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramiteRutaRepository;
import pe.edu.unmsm.sayana.kipu.repository.UsuarioDependenciaRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRequisitoRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramiteRequisitoRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramiteRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;
import pe.edu.unmsm.sayana.shared.security.PermisoService;

@Service
@RequiredArgsConstructor
public class SolicitudKipuService {

    private static final Set<String> EDITABLES = Set.of("REGISTRADO", "OBSERVADO", "CORREGIDO");
    private static final Set<String> REVISABLES = Set.of("REGISTRADO", "CORREGIDO", "DERIVADO", "EN_REVISION");
    private static final Set<String> PAGO_BLOQUEANTE = Set.of("PENDIENTE", "VENCIDO");
    private static final Set<String> REVISION = Set.of("OBSERVADO", "APROBADO", "RECHAZADO");
    private static final Set<String> ESTADOS_REQUISITO = Set.of("PENDIENTE", "VISTO", "OBSERVADO");
    private static final DateTimeFormatter ANIO = DateTimeFormatter.ofPattern("yyyy");
    private static final SecureRandom RANDOM = new SecureRandom();

    private final KipuSolicitudRepository solicitudRepository;
    private final KipuSolicitudRequisitoRepository requisitoRepository;
    private final KipuSolicitudEventoRepository eventoRepository;
    private final KipuTramiteRepository tramiteRepository;
    private final KipuTramiteRequisitoRepository plantillaRequisitoRepository;
    private final FacultadRepository facultadRepository;
    private final UsuarioRepository usuarioRepository;
    private final KipuDocumentoService documentoService;
    private final NotificacionService notificacionService;
    private final PermisoService permisoService;
    private final OrdenService ordenService;
    private final OrdenRepository ordenRepository;
    private final KipuDocumentoEmitidoService documentoEmitidoService;
    private final KipuDependenciaRepository dependenciaRepository;
    private final UsuarioDependenciaRepository usuarioDependenciaRepository;
    private final KipuTramiteRutaRepository rutaRepository;
    private final KipuFeriadoRepository feriadoRepository;
    private final KipuExpedienteMovimientoRepository movimientoRepository;
    private final KipuSolicitudNotaRepository notaRepository;
    private final KipuSolicitudRequisitoVersionRepository versionRepository;
    private final KipuDocumentoResultadoRepository resultadoRepository;

    @Transactional
    public SolicitudDetalleResponse crear(Long usuarioId, CrearSolicitudRequest request) {
        KipuTramite tramite = tramiteRepository.findById(request.tramiteId())
                .orElseThrow(() -> notFound("El trámite no existe"));
        KipuSolicitud solicitud = new KipuSolicitud();
        solicitud.setCodigo(codigo());
        solicitud.setUsuarioId(usuarioId);
        solicitud.setTramiteId(tramite.getId());
        solicitud.setFacultadCodigo(tramite.getFacultadCodigo());
        solicitud.setAsunto(asunto(request.asunto(), tramite.getNombre()));
        solicitud.setEstado("REGISTRADO");
        solicitud.setCelular(request.celular());
        solicitud.setCorreo(request.correo());
        solicitud.setPagoEstado(tramite.getKatuServicioId() == null ? "NO_REQUIERE" : "PENDIENTE");
        solicitudRepository.save(solicitud);

        Usuario solicitante = usuarioRepository.findById(usuarioId).orElse(null);
        String perfil = solicitante == null || solicitante.getPerfilInstitucional() == null
                ? null : solicitante.getPerfilInstitucional().name();
        int orden = 1;
        for (KipuTramiteRequisito plantilla : plantillaRequisitoRepository
                .findByTramiteIdOrderByOrdenAsc(tramite.getId())) {
            if (plantilla.getCondicionPerfil() != null && !plantilla.getCondicionPerfil().equals(perfil)) {
                continue;
            }
            KipuSolicitudRequisito item = new KipuSolicitudRequisito();
            item.setSolicitudId(solicitud.getId());
            item.setRequisitoId(plantilla.getId());
            item.setDependenciaId(plantilla.getDependenciaId());
            item.setCondicionPerfil(plantilla.getCondicionPerfil());
            item.setNombre(plantilla.getNombre());
            item.setAdmiteArchivo(plantilla.isAdmiteArchivo());
            item.setEstado("PENDIENTE");
            item.setOrden(orden++);
            requisitoRepository.save(item);
        }
        KipuTramiteRuta primerPaso = primerPaso(tramite.getId());
        if (primerPaso != null) {
            solicitud.setDependenciaActualId(primerPaso.getDependenciaId());
            solicitud.setFechaLimite(fechaLimite(primerPaso.getPlazoDias()));
            solicitudRepository.save(solicitud);
            movimiento(solicitud, null, primerPaso.getDependenciaId(), "REGISTRADO", usuarioId,
                    "Solicitud registrada en " + nombreDependencia(primerPaso.getDependenciaId()) + ".", true);
        }
        evento(solicitud, "REGISTRADO", "Solicitud registrada por el solicitante", usuarioId);
        if (tramite.getKatuServicioId() == null) {
            notificar(solicitud, "SOLICITUD",
                    "Tu solicitud " + solicitud.getCodigo() + " fue registrada: " + tramite.getNombre() + ".");
            notificarStaff(solicitud, "SOLICITUD_NUEVA",
                    "Nueva solicitud " + solicitud.getCodigo() + ": " + tramite.getNombre() + ".");
        } else {
            notificar(solicitud, "PAGO_PENDIENTE",
                    "Tu solicitud " + solicitud.getCodigo() + " fue registrada. Paga la tasa en Katu para iniciar la atención.");
        }
        return detalle(usuarioId, solicitud.getId());
    }

    @Transactional(readOnly = true)
    public List<SolicitudResumenResponse> listar(Long usuarioId) {
        List<KipuSolicitud> solicitudes = solicitudRepository.findByUsuarioIdOrderByCreadoEnDesc(usuarioId);
        Map<Long, List<KipuSolicitudRequisito>> requisitos = requisitosPorSolicitud(solicitudes);
        return solicitudes.stream()
                .map(solicitud -> aResumen(solicitud, requisitos.getOrDefault(solicitud.getId(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public SolicitudDetalleResponse detalle(Long usuarioId, Long id) {
        KipuSolicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        boolean propia = solicitud.getUsuarioId().equals(usuarioId);
        boolean staff = permisoService.puedeAtenderKipu(usuarioId, solicitud.getFacultadCodigo());
        if (!propia && !staff) {
            throw sinPermiso();
        }
        KipuTramite tramite = tramiteRepository.findById(solicitud.getTramiteId()).orElse(null);
        Facultad facultad = facultadRepository.findByCodigo(solicitud.getFacultadCodigo()).orElse(null);
        List<SolicitudRequisitoResponse> requisitos = requisitoRepository
                .findBySolicitudIdOrderByOrdenAsc(id).stream()
                .map(item -> new SolicitudRequisitoResponse(item.getId(), item.getRequisitoId(), item.getNombre(),
                        item.isAdmiteArchivo(), item.getDependenciaId(),
                        nombreDependencia(item.getDependenciaId()), item.getCondicionPerfil(), item.getEstado(), item.getObservacion(),
                        item.getArchivoNombre(), item.getArchivo() != null,
                        nombreRevisor(item.getRevisadoPor()), item.getRevisadoEn(),
                        versiones(item)))
                .toList();
        List<EventoResponse> eventos = eventoRepository.findBySolicitudIdOrderByCreadoEnAsc(id).stream()
                .map(evento -> new EventoResponse(evento.getEstado(), evento.getDescripcion(), evento.getCreadoEn()))
                .toList();
        boolean requierePago = tramite != null && tramite.getKatuServicioId() != null;
        boolean pagoPendiente = requierePago && PAGO_BLOQUEANTE.contains(solicitud.getPagoEstado());
        boolean puedeCorregir = propia && "OBSERVADO".equals(solicitud.getEstado());
        boolean puedePagar = propia && pagoPendiente && EDITABLES.contains(solicitud.getEstado());
        boolean puedeRevisar = staff && puedeAtenderUnidad(usuarioId, solicitud.getDependenciaActualId())
                && REVISABLES.contains(solicitud.getEstado()) && !pagoPendiente;
        Orden ordenPago = solicitud.getOrdenId() == null ? null
                : ordenRepository.findById(solicitud.getOrdenId()).orElse(null);
        String ordenCodigo = ordenPago == null ? null : ordenPago.getCodigo();
        LocalDateTime ordenExpiraEn = ordenPago == null ? null : ordenPago.getExpiraEn();
        LocalDateTime pagoVigenteHasta = ordenPago == null ? null : ordenPago.getVigenteHasta();
        LocalDateTime pagoUsadoEn = ordenPago == null ? null : ordenPago.getUsadoEn();
        LocalDateTime pagoReembolsadoEn = ordenPago == null ? null : ordenPago.getReembolsadoEn();
        List<DocumentoEmitidoResponse> documentos = documentoEmitidoService.documentos(id);
        boolean puedeSubirDocumentoResultado = (staff && puedeAtenderUnidad(usuarioId, solicitud.getDependenciaActualId()))
                || puedeSupervisar(usuarioId, solicitud.getFacultadCodigo());
        boolean visibleResultado = puedeSubirDocumentoResultado
                || (propia && List.of("APROBADO", "ATENDIDO").contains(solicitud.getEstado()));
        List<DocumentoResultadoResponse> documentosResultado = visibleResultado
                ? resultadoRepository.findBySolicitudIdOrderByCreadoEnDesc(id).stream()
                        .map(this::aResultado).toList()
                : List.of();
        return new SolicitudDetalleResponse(
                solicitud.getId(), solicitud.getCodigo(), solicitud.getAsunto(),
                solicitud.getTramiteId(),
                tramite == null ? null : tramite.getCodigo(),
                tramite == null ? null : tramite.getNombre(),
                tramite == null ? null : tramite.getTipo(),
                null,
                solicitud.getFacultadCodigo(),
                facultad == null ? solicitud.getFacultadCodigo() : facultad.getNombre(),
                solicitud.getEstado(), solicitud.getObservacion(), solicitud.getCelular(), solicitud.getCorreo(),
                solicitud.getCreadoEn(), solicitud.getActualizadoEn(),
                propia,
                requisitos, eventos, puedeCorregir, puedeRevisar, puedePagar, requierePago,
                solicitud.getPagoEstado(), ordenCodigo, ordenExpiraEn, solicitud.getComprobanteId(),
                pagoVigenteHasta, pagoUsadoEn, pagoReembolsadoEn, documentos,
                tramite != null && tramite.isRequiereDocumentoResultado(),
                tramite == null ? null : tramite.getNombreDocumentoResultado(),
                puedeSubirDocumentoResultado, documentosResultado,
                expediente(usuarioId, solicitud));
    }

    @Transactional
    public SolicitudDetalleResponse subirRequisito(Long usuarioId, Long solicitudId, Long requisitoId,
                                                   MultipartFile archivo) {
        KipuSolicitud solicitud = propia(usuarioId, solicitudId);
        if (!EDITABLES.contains(solicitud.getEstado())) {
            throw bad("La solicitud ya no admite cambios");
        }
        KipuSolicitudRequisito item = requisitoRepository.findByIdAndSolicitudId(requisitoId, solicitudId)
                .orElseThrow(() -> notFound("El requisito no existe"));
        if (item.getArchivo() != null) {
            registrarVersion(item, null);
        }
        KipuDocumentoService.Guardado guardado = documentoService.guardar(archivo, "solicitudes/" + solicitudId);
        item.setArchivo(guardado.ruta());
        item.setArchivoNombre(guardado.nombreOriginal());
        item.setEstado("PENDIENTE");
        item.setObservacion(null);
        item.setRevisadoPor(null);
        item.setRevisadoEn(null);
        requisitoRepository.save(item);
        registrarVersion(item, usuarioId);
        return detalle(usuarioId, solicitudId);
    }

    @Transactional
    public SolicitudDetalleResponse corregir(Long usuarioId, Long id, CorreccionRequest request) {
        KipuSolicitud solicitud = propia(usuarioId, id);
        if (!"OBSERVADO".equals(solicitud.getEstado())) {
            throw bad("La solicitud no está observada");
        }
        boolean quedanObservados = requisitoRepository.findBySolicitudIdOrderByOrdenAsc(id).stream()
                .anyMatch(item -> "OBSERVADO".equals(item.getEstado()));
        if (quedanObservados) {
            throw bad("Reemplaza los documentos observados antes de enviar la corrección");
        }
        solicitud.setEstado("CORREGIDO");
        solicitudRepository.save(solicitud);
        String nota = request == null || request.observacion() == null || request.observacion().isBlank()
                ? "Solicitud corregida por el solicitante"
                : "Solicitud corregida: " + request.observacion().trim();
        evento(solicitud, "CORREGIDO", nota, usuarioId);
        movimiento(solicitud, solicitud.getDependenciaActualId(), solicitud.getDependenciaActualId(),
                "CORREGIDO", usuarioId, nota, true);
        notificarStaff(solicitud, "SOLICITUD_CORREGIDA",
                "Solicitud corregida " + solicitud.getCodigo() + ", lista para revisión.");
        notificarUnidad(solicitud.getDependenciaActualId(), solicitud, "SOLICITUD_CORREGIDA",
                "Solicitud corregida " + solicitud.getCodigo() + ", lista para revisión.");
        return detalle(usuarioId, id);
    }

    @Transactional
    public SolicitudDetalleResponse revisar(Long actorId, Long id, RevisionRequest request) {
        KipuSolicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        if (!permisoService.puedeAtenderKipu(actorId, solicitud.getFacultadCodigo())
                || !puedeAtenderUnidad(actorId, solicitud.getDependenciaActualId())) {
            throw sinPermiso();
        }
        String estado = request.estado() == null ? "" : request.estado().trim().toUpperCase(Locale.ROOT);
        if (!REVISION.contains(estado)) {
            throw bad("Estado de revisión no válido");
        }
        if (!REVISABLES.contains(solicitud.getEstado())) {
            throw bad("La solicitud ya fue revisada");
        }
        validarPagoHabilitado(solicitud);
        String observacion = request.observacion() == null ? null : request.observacion().trim();
        KipuTramite tramitePago = tramiteRepository.findById(solicitud.getTramiteId()).orElse(null);
        if ("APROBADO".equals(estado) && tramitePago != null && tramitePago.getKatuServicioId() != null) {
            ordenService.validarPagoVigente(solicitud);
        }
        if ("APROBADO".equals(estado) && tramitePago != null && tramitePago.isRequiereDocumentoResultado()
                && resultadoRepository.countBySolicitudId(id) == 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "DOCUMENTO_RESULTADO_REQUERIDO",
                    "Adjunta el documento resultante: " + (tramitePago.getNombreDocumentoResultado() == null
                            ? "documento de resultado" : tramitePago.getNombreDocumentoResultado()));
        }
        List<KipuSolicitudRequisito> requisitos = requisitoRepository.findBySolicitudIdOrderByOrdenAsc(id);
        if ("APROBADO".equals(estado)) {
            List<String> pendientes = requisitos.stream()
                    .filter(item -> !"VISTO".equals(item.getEstado()))
                    .map(KipuSolicitudRequisito::getNombre)
                    .toList();
            if (!pendientes.isEmpty()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "REQUISITOS_PENDIENTES",
                        "Faltan documentos por revisar: " + String.join(", ", pendientes));
            }
        }
        if ("OBSERVADO".equals(estado)) {
            List<KipuSolicitudRequisito> observados = requisitos.stream()
                    .filter(item -> "OBSERVADO".equals(item.getEstado()))
                    .toList();
            if (observados.isEmpty()) {
                if (observacion == null || observacion.isBlank()) {
                    throw bad("Indica la observación: por ejemplo, que no se adjuntó ningún documento");
                }
            } else if (observacion == null || observacion.isBlank()) {
                observacion = consolidado(observados);
            }
        }
        if ("RECHAZADO".equals(estado) && (observacion == null || observacion.isBlank())) {
            throw bad("Indica el motivo del rechazo");
        }
        if ("APROBADO".equals(estado)) {
            ordenService.aplicarPagoKipu(solicitud);
        }
        solicitud.setEstado(estado);
        solicitud.setObservacion("OBSERVADO".equals(estado) ? observacion : null);
        boolean reembolso = "RECHAZADO".equals(estado) && "PAGADO".equals(solicitud.getPagoEstado());
        if (reembolso) {
            solicitud.setPagoEstado("REEMBOLSO_PENDIENTE");
            if (solicitud.getOrdenId() != null) {
                ordenRepository.findById(solicitud.getOrdenId()).ifPresent(orden -> {
                    orden.setEstado("REEMBOLSO_PENDIENTE");
                    ordenRepository.save(orden);
                });
            }
        }
        solicitudRepository.save(solicitud);
        evento(solicitud, estado, "Solicitud " + estado.toLowerCase(Locale.ROOT)
                + (observacion == null || observacion.isBlank() ? "" : ": " + observacion), actorId);
        notificar(solicitud, "SOLICITUD_" + estado,
                "Tu solicitud " + solicitud.getCodigo() + " pasó a estado " + estado
                        + (observacion == null || observacion.isBlank() ? "" : ": " + observacion));
        if (reembolso) {
            evento(solicitud, "REEMBOLSO", "Pago de tasa pendiente de reembolso.", actorId);
            notificar(solicitud, "REEMBOLSO",
                    "El pago de la tasa de tu solicitud " + solicitud.getCodigo()
                            + " será reembolsado.");
        }
        if ("APROBADO".equals(estado)) {
            documentoEmitidoService.emitir(solicitud);
            movimiento(solicitud, solicitud.getDependenciaActualId(), null, "ATENDIDO", actorId,
                    "Expediente atendido.", true);
        } else {
            movimiento(solicitud, solicitud.getDependenciaActualId(), solicitud.getDependenciaActualId(),
                    estado, actorId, observacion, true);
        }
        return detalle(actorId, id);
    }

    @Transactional
    public SolicitudDetalleResponse subirDocumentoResultado(Long actorId, Long solicitudId,
                                                           MultipartFile archivo, String nombre,
                                                           String descripcion) {
        KipuSolicitud solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        if (!puedeSubirResultado(actorId, solicitud)) {
            throw sinPermiso();
        }
        if ("RECHAZADO".equals(solicitud.getEstado())) {
            throw bad("La solicitud rechazada no admite documentos resultantes");
        }
        KipuTramite tramite = tramiteRepository.findById(solicitud.getTramiteId()).orElse(null);
        String nombreFinal = nombre == null || nombre.isBlank()
                ? (tramite == null || tramite.getNombreDocumentoResultado() == null
                        ? "Documento resultante" : tramite.getNombreDocumentoResultado())
                : nombre.trim();
        if (nombreFinal.length() > 160) {
            throw bad("El nombre del documento no debe superar 160 caracteres");
        }
        KipuDocumentoService.Guardado guardado = documentoService.guardar(
                archivo, "resultados/" + solicitudId);
        KipuDocumentoResultado documento = new KipuDocumentoResultado();
        documento.setSolicitudId(solicitudId);
        documento.setNombre(nombreFinal);
        documento.setDescripcion(descripcion == null ? null : descripcion.trim());
        documento.setArchivo(guardado.ruta());
        documento.setArchivoNombre(guardado.nombreOriginal());
        documento.setSubidoPor(actorId);
        resultadoRepository.save(documento);
        evento(solicitud, "DOCUMENTO_RESULTADO",
                "Documento resultante agregado: " + nombreFinal, actorId);
        if (List.of("APROBADO", "ATENDIDO").contains(solicitud.getEstado())) {
            notificar(solicitud, "DOCUMENTO_RESULTADO",
                    "Ya está disponible el documento resultante de tu solicitud "
                            + solicitud.getCodigo() + ": " + nombreFinal);
        }
        return detalle(actorId, solicitudId);
    }

    @Transactional
    public SolicitudDetalleResponse eliminarDocumentoResultado(Long actorId, Long solicitudId, Long documentoId) {
        KipuSolicitud solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        if (!puedeSubirResultado(actorId, solicitud)) {
            throw sinPermiso();
        }
        KipuDocumentoResultado documento = resultadoRepository.findByIdAndSolicitudId(documentoId, solicitudId)
                .orElseThrow(() -> notFound("El documento resultante no existe"));
        resultadoRepository.delete(documento);
        evento(solicitud, "DOCUMENTO_RESULTADO",
                "Documento resultante eliminado: " + documento.getNombre(), actorId);
        return detalle(actorId, solicitudId);
    }

    @Transactional(readOnly = true)
    public ArchivoResultado leerDocumentoResultado(Long actorId, Long solicitudId, Long documentoId) {
        KipuSolicitud solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        boolean propia = solicitud.getUsuarioId().equals(actorId);
        boolean staff = puedeSubirResultado(actorId, solicitud);
        if (!propia && !staff) {
            throw sinPermiso();
        }
        if (propia && !staff && !List.of("APROBADO", "ATENDIDO").contains(solicitud.getEstado())) {
            throw sinPermiso();
        }
        KipuDocumentoResultado documento = resultadoRepository.findByIdAndSolicitudId(documentoId, solicitudId)
                .orElseThrow(() -> notFound("El documento resultante no existe"));
        return new ArchivoResultado(documentoService.leer(documento.getArchivo()),
                documento.getArchivoNombre());
    }

    public record ArchivoResultado(byte[] contenido, String nombre) {
    }

    private boolean puedeSubirResultado(Long actorId, KipuSolicitud solicitud) {
        return (permisoService.puedeAtenderKipu(actorId, solicitud.getFacultadCodigo())
                && puedeAtenderUnidad(actorId, solicitud.getDependenciaActualId()))
                || puedeSupervisar(actorId, solicitud.getFacultadCodigo());
    }

    private DocumentoResultadoResponse aResultado(KipuDocumentoResultado documento) {
        return new DocumentoResultadoResponse(documento.getId(), documento.getNombre(),
                documento.getDescripcion(), documento.getArchivoNombre(),
                nombreRevisor(documento.getSubidoPor()), documento.getCreadoEn(),
                "/api/kipu/solicitudes/" + documento.getSolicitudId() + "/documentos-resultado/"
                        + documento.getId() + "/archivo");
    }

    @Transactional
    public PagoSolicitudResponse crearPago(Long usuarioId, Long solicitudId) {
        KipuSolicitud solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        if (!solicitud.getUsuarioId().equals(usuarioId)) {
            throw sinPermiso();
        }
        if (!EDITABLES.contains(solicitud.getEstado())) {
            throw bad("La solicitud ya no admite pagos");
        }
        KipuTramite tramite = tramiteRepository.findById(solicitud.getTramiteId())
                .orElseThrow(() -> notFound("El trámite no existe"));
        if (tramite.getKatuServicioId() == null) {
            throw bad("El trámite no requiere pago");
        }
        OrdenResponse orden = ordenService.crearDesdeKipu(usuarioId, solicitudId, tramite.getKatuServicioId());
        solicitud.setOrdenId(orden.id());
        if (solicitud.getPagoEstado() == null || Set.of("NO_REQUIERE", "VENCIDO").contains(solicitud.getPagoEstado())) {
            solicitud.setPagoEstado("PENDIENTE");
        }
        if ("PAGADA".equals(orden.estado())) {
            solicitud.setPagoEstado("PAGADO");
        }
        solicitudRepository.save(solicitud);
        return new PagoSolicitudResponse(solicitudId, orden.codigo(), solicitud.getPagoEstado());
    }

    @Transactional
    public SolicitudDetalleResponse revisarRequisito(Long actorId, Long solicitudId, Long requisitoId,
                                                     RevisionRequisitoRequest request) {
        KipuSolicitud solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        if (!permisoService.puedeAtenderKipu(actorId, solicitud.getFacultadCodigo())
                || !puedeAtenderUnidad(actorId, solicitud.getDependenciaActualId())) {
            throw sinPermiso();
        }
        if (!REVISABLES.contains(solicitud.getEstado())) {
            throw bad("La solicitud ya no admite revisión documental");
        }
        validarPagoHabilitado(solicitud);
        KipuSolicitudRequisito item = requisitoRepository.findByIdAndSolicitudId(requisitoId, solicitudId)
                .orElseThrow(() -> notFound("El requisito no existe"));
        if (item.getDependenciaId() != null
                && !item.getDependenciaId().equals(solicitud.getDependenciaActualId())) {
            throw bad("El documento pertenece a otra unidad del expediente");
        }
        String estado = request.estado() == null ? "" : request.estado().trim().toUpperCase(Locale.ROOT);
        if (!ESTADOS_REQUISITO.contains(estado)) {
            throw bad("Estado de requisito no válido");
        }
        String observacion = request.observacion() == null ? null : request.observacion().trim();
        if ("OBSERVADO".equals(estado) && (observacion == null || observacion.isBlank())) {
            throw bad("Indica la observación del documento");
        }
        if ("VISTO".equals(estado) && item.isAdmiteArchivo() && item.getArchivo() == null) {
            throw bad("El documento no tiene archivo adjunto");
        }
        item.setEstado(estado);
        item.setObservacion("OBSERVADO".equals(estado) ? observacion : null);
        if ("PENDIENTE".equals(estado)) {
            item.setRevisadoPor(null);
            item.setRevisadoEn(null);
        } else {
            item.setRevisadoPor(actorId);
            item.setRevisadoEn(LocalDateTime.now());
        }
        requisitoRepository.save(item);
        return detalle(actorId, solicitudId);
    }

    @Transactional(readOnly = true)
    public List<SolicitudResumenResponse> bandeja(Long actorId, String facultadSolicitada, Long unidadId) {
        String facultad = permisoService.facultadEfectiva(actorId, facultadSolicitada);
        boolean global = permisoService.esAdminGlobal(actorId);
        if (facultad == null && !global) {
            throw sinPermiso();
        }
        if (facultad != null && !permisoService.puedeAtenderKipu(actorId, facultad)) {
            throw sinPermiso();
        }
        List<String> facultades = facultad == null
                ? permisoService.facultadesVisibles(actorId)
                : List.of(facultad);
        if (facultades.isEmpty()) {
            return List.of();
        }
        List<Long> unidades;
        if (unidadId != null) {
            if (!puedeAtenderUnidad(actorId, unidadId)) {
                throw sinPermiso();
            }
            unidades = List.of(unidadId);
        } else if (global && facultad == null) {
            unidades = facultades.stream()
                    .flatMap(codigo -> dependenciaRepository
                            .findByFacultadCodigoAndActivoTrueOrderByOrdenAsc(codigo).stream())
                    .map(KipuDependencia::getId)
                    .toList();
        } else if (puedeSupervisar(actorId, facultad)) {
            unidades = dependenciaRepository.findByFacultadCodigoAndActivoTrueOrderByOrdenAsc(facultad)
                    .stream().map(KipuDependencia::getId).toList();
        } else {
            unidades = usuarioDependenciaRepository.findByUsuarioId(actorId).stream()
                    .map(UsuarioDependencia::getDependenciaId)
                    .filter(id -> {
                        KipuDependencia dependencia = dependencia(id);
                        return dependencia != null && facultad.equals(dependencia.getFacultadCodigo());
                    })
                    .toList();
        }
        List<KipuSolicitud> solicitudes =
                solicitudRepository.findByFacultadCodigoInOrderByCreadoEnDesc(facultades).stream()
                        .filter(solicitud -> solicitud.getDependenciaActualId() != null
                                && unidades.contains(solicitud.getDependenciaActualId()))
                        .filter(solicitud -> !pagoBloqueante(solicitud))
                        .toList();
        Map<Long, List<KipuSolicitudRequisito>> requisitos = requisitosPorSolicitud(solicitudes);
        return solicitudes.stream()
                .map(solicitud -> aResumen(solicitud, requisitos.getOrDefault(solicitud.getId(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public pe.edu.unmsm.sayana.kipu.dto.DocumentoVerificacionResponse verificarDocumento(String codigo) {
        return documentoEmitidoService.verificar(codigo);
    }

    @Transactional(readOnly = true)
    public KipuDocumentoEmitidoService.ArchivoDocumento documentoArchivo(Long usuarioId, Long solicitudId,
                                                                        Long documentoId) {
        KipuSolicitud solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        boolean propia = solicitud.getUsuarioId().equals(usuarioId);
        if (!propia && !permisoService.puedeAtenderKipu(usuarioId, solicitud.getFacultadCodigo())) {
            throw sinPermiso();
        }
        return documentoEmitidoService.leer(solicitudId, documentoId);
    }

    @Transactional(readOnly = true)
    public ArchivoSolicitud versionArchivo(Long usuarioId, Long solicitudId, Long requisitoId,
                                          Long versionId) {
        KipuSolicitud solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        boolean propia = solicitud.getUsuarioId().equals(usuarioId);
        if (!propia && !permisoService.puedeAtenderKipu(usuarioId, solicitud.getFacultadCodigo())) {
            throw sinPermiso();
        }
        requisitoRepository.findByIdAndSolicitudId(requisitoId, solicitudId)
                .orElseThrow(() -> notFound("El requisito no existe"));
        KipuSolicitudRequisitoVersion version = versionRepository.findById(versionId)
                .filter(item -> item.getRequisitoSolicitudId().equals(requisitoId))
                .orElseThrow(() -> notFound("La versión no existe"));
        return new ArchivoSolicitud(documentoService.leer(version.getArchivo()),
                version.getArchivoNombre());
    }

    @Transactional(readOnly = true)
    public ArchivoSolicitud archivo(Long usuarioId, Long solicitudId, Long requisitoId) {
        KipuSolicitud solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        boolean propia = solicitud.getUsuarioId().equals(usuarioId);
        if (!propia && !permisoService.puedeAtenderKipu(usuarioId, solicitud.getFacultadCodigo())) {
            throw sinPermiso();
        }
        KipuSolicitudRequisito item = requisitoRepository.findByIdAndSolicitudId(requisitoId, solicitudId)
                .orElseThrow(() -> notFound("El requisito no existe"));
        return new ArchivoSolicitud(documentoService.leer(item.getArchivo()), item.getArchivoNombre());
    }

    public record ArchivoSolicitud(byte[] contenido, String nombre) {
    }

    private KipuSolicitud propia(Long usuarioId, Long id) {
        return solicitudRepository.findByIdAndUsuarioId(id, usuarioId)
                .orElseThrow(() -> notFound("La solicitud no existe"));
    }

    private List<VersionRequisitoResponse> versiones(KipuSolicitudRequisito item) {
        return versionRepository.findByRequisitoSolicitudIdOrderByCreadoEnDesc(item.getId()).stream()
                .map(version -> new VersionRequisitoResponse(version.getId(), version.getArchivoNombre(),
                        nombreRevisor(version.getSubidoPor()), version.getCreadoEn(),
                        "/api/kipu/solicitudes/" + item.getSolicitudId() + "/requisitos/" + item.getId()
                                + "/versiones/" + version.getId() + "/archivo"))
                .toList();
    }

    private void registrarVersion(KipuSolicitudRequisito item, Long actorId) {
        if (item.getArchivo() == null
                || versionRepository.existsByRequisitoSolicitudIdAndArchivo(item.getId(), item.getArchivo())) {
            return;
        }
        KipuSolicitudRequisitoVersion version = new KipuSolicitudRequisitoVersion();
        version.setRequisitoSolicitudId(item.getId());
        version.setArchivo(item.getArchivo());
        version.setArchivoNombre(item.getArchivoNombre());
        version.setSubidoPor(actorId);
        versionRepository.save(version);
    }

    private void evento(KipuSolicitud solicitud, String estado, String descripcion, Long actorId) {
        KipuSolicitudEvento evento = new KipuSolicitudEvento();
        evento.setSolicitudId(solicitud.getId());
        evento.setEstado(estado);
        evento.setDescripcion(descripcion);
        evento.setActorId(actorId);
        eventoRepository.save(evento);
    }

    private boolean pagoBloqueante(KipuSolicitud solicitud) {
        KipuTramite tramite = tramiteRepository.findById(solicitud.getTramiteId()).orElse(null);
        return tramite != null && tramite.getKatuServicioId() != null
                && PAGO_BLOQUEANTE.contains(solicitud.getPagoEstado());
    }

    private void validarPagoHabilitado(KipuSolicitud solicitud) {
        if (pagoBloqueante(solicitud)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PAGO_PENDIENTE",
                    "La tasa del trámite aún no está pagada");
        }
    }

    private void notificarStaff(KipuSolicitud solicitud, String tipo, String mensaje) {
        for (Long staffId : usuarioRepository.idsStaffFacultad(solicitud.getFacultadCodigo())) {
            if (!staffId.equals(solicitud.getUsuarioId())) {
                notificacionService.registrarEvento(staffId, "KIPU", tipo, mensaje,
                        "SOLICITUD", solicitud.getId());
            }
        }
    }

    private void notificar(KipuSolicitud solicitud, String tipo, String mensaje) {
        notificacionService.registrarEvento(solicitud.getUsuarioId(), "KIPU", tipo, mensaje,
                "SOLICITUD", solicitud.getId());
    }

    private SolicitudResumenResponse aResumen(KipuSolicitud solicitud, List<KipuSolicitudRequisito> requisitos) {
        KipuTramite tramite = tramiteRepository.findById(solicitud.getTramiteId()).orElse(null);
        Facultad facultad = facultadRepository.findByCodigo(solicitud.getFacultadCodigo()).orElse(null);
        int vistos = (int) requisitos.stream().filter(item -> "VISTO".equals(item.getEstado())).count();
        int observados = (int) requisitos.stream().filter(item -> "OBSERVADO".equals(item.getEstado())).count();
        return new SolicitudResumenResponse(
                solicitud.getId(), solicitud.getCodigo(), solicitud.getAsunto(),
                tramite == null ? null : tramite.getNombre(),
                solicitud.getFacultadCodigo(),
                facultad == null ? solicitud.getFacultadCodigo() : facultad.getNombre(),
                solicitud.getEstado(), solicitud.getPagoEstado(), solicitud.getCreadoEn(),
                requisitos.size(), vistos, observados,
                solicitud.getDependenciaActualId(), nombreDependencia(solicitud.getDependenciaActualId()),
                solicitud.getAsignadoA(), nombreRevisor(solicitud.getAsignadoA()),
                solicitud.getFechaLimite(), estaVencida(solicitud));
    }

    private Map<Long, List<KipuSolicitudRequisito>> requisitosPorSolicitud(List<KipuSolicitud> solicitudes) {
        if (solicitudes.isEmpty()) {
            return Map.of();
        }
        List<Long> ids = solicitudes.stream().map(KipuSolicitud::getId).toList();
        return requisitoRepository.findBySolicitudIdIn(ids).stream()
                .collect(Collectors.groupingBy(KipuSolicitudRequisito::getSolicitudId));
    }

    private String consolidado(List<KipuSolicitudRequisito> observados) {
        String texto = "Documentos observados: " + observados.stream()
                .map(item -> item.getNombre() + (item.getObservacion() == null || item.getObservacion().isBlank()
                        ? "" : " (" + item.getObservacion() + ")"))
                .collect(Collectors.joining("; "));
        return texto.length() > 500 ? texto.substring(0, 500) : texto;
    }

    private String nombreRevisor(Long usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
        if (usuario == null || usuario.getPersona() == null) {
            return null;
        }
        Persona persona = usuario.getPersona();
        String nombre = ((persona.getNombres() == null ? "" : persona.getNombres()) + " "
                + (persona.getApellidos() == null ? "" : persona.getApellidos())).trim();
        return nombre.isBlank() ? null : nombre;
    }

    private String asunto(String asunto, String defecto) {
        return asunto == null || asunto.isBlank() ? defecto : asunto.trim();
    }

    private String codigo() {
        for (int intento = 0; intento < 10; intento++) {
            String codigo = "UNMSM-" + LocalDate.now().format(ANIO)
                    + String.format("%07d", RANDOM.nextInt(10_000_000));
            if (!solicitudRepository.existsByCodigo(codigo)) {
                return codigo;
            }
        }
        return "UNMSM-" + System.nanoTime() % 100_000_000L;
    }

    private ApiException notFound(String mensaje) {
        return new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", mensaje);
    }

    private ApiException bad(String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", mensaje);
    }

    private ApiException sinPermiso() {
        return new ApiException(HttpStatus.FORBIDDEN, "SIN_PERMISO", "No tienes acceso a esta solicitud");
    }

    private KipuDependencia dependencia(Long id) {
        return id == null ? null : dependenciaRepository.findById(id).orElse(null);
    }

    private String nombreDependencia(Long id) {
        KipuDependencia dependencia = dependencia(id);
        return dependencia == null ? null : dependencia.getNombre();
    }

    private List<KipuTramiteRuta> ruta(Long tramiteId) {
        return rutaRepository.findByTramiteIdOrderByOrdenAsc(tramiteId);
    }

    private KipuTramiteRuta primerPaso(Long tramiteId) {
        List<KipuTramiteRuta> pasos = ruta(tramiteId);
        return pasos.isEmpty() ? null : pasos.get(0);
    }

    private KipuTramiteRuta pasoActual(KipuSolicitud solicitud) {
        if (solicitud.getDependenciaActualId() == null) {
            return null;
        }
        return ruta(solicitud.getTramiteId()).stream()
                .filter(paso -> paso.getDependenciaId().equals(solicitud.getDependenciaActualId()))
                .findFirst().orElse(null);
    }

    private KipuTramiteRuta siguientePaso(KipuSolicitud solicitud) {
        List<KipuTramiteRuta> pasos = ruta(solicitud.getTramiteId());
        KipuTramiteRuta actual = pasoActual(solicitud);
        if (actual == null) {
            return null;
        }
        int indice = pasos.indexOf(actual);
        return indice >= 0 && indice + 1 < pasos.size() ? pasos.get(indice + 1) : null;
    }

    private KipuTramiteRuta pasoAnterior(KipuSolicitud solicitud) {
        List<KipuTramiteRuta> pasos = ruta(solicitud.getTramiteId());
        KipuTramiteRuta actual = pasoActual(solicitud);
        if (actual == null) {
            return null;
        }
        int indice = pasos.indexOf(actual);
        return indice > 0 ? pasos.get(indice - 1) : null;
    }

    private LocalDate fechaLimite(int plazoDias) {
        Set<LocalDate> feriados = new HashSet<>();
        for (KipuFeriado feriado : feriadoRepository.findAll()) {
            feriados.add(feriado.getFecha());
        }
        LocalDate fecha = LocalDate.now();
        int sumados = 0;
        int objetivo = Math.max(1, plazoDias);
        while (sumados < objetivo) {
            fecha = fecha.plusDays(1);
            DayOfWeek dia = fecha.getDayOfWeek();
            if (dia != DayOfWeek.SATURDAY && dia != DayOfWeek.SUNDAY && !feriados.contains(fecha)) {
                sumados++;
            }
        }
        return fecha;
    }

    private boolean estaVencida(KipuSolicitud solicitud) {
        return solicitud.getFechaLimite() != null
                && solicitud.getFechaLimite().isBefore(LocalDate.now())
                && !List.of("APROBADO", "RECHAZADO", "ATENDIDO").contains(solicitud.getEstado());
    }

    private void movimiento(KipuSolicitud solicitud, Long origen, Long destino, String accion, Long actorId,
                            String nota, boolean publica) {
        KipuExpedienteMovimiento movimiento = new KipuExpedienteMovimiento();
        movimiento.setSolicitudId(solicitud.getId());
        movimiento.setOrigenDependenciaId(origen);
        movimiento.setDestinoDependenciaId(destino);
        movimiento.setAccion(accion);
        movimiento.setActorId(actorId);
        movimiento.setNota(nota);
        movimiento.setPublica(publica);
        movimientoRepository.save(movimiento);
    }

    private void notificarUnidad(Long dependenciaId, KipuSolicitud solicitud, String tipo, String mensaje) {
        for (var asignacion : usuarioDependenciaRepository.findByDependenciaId(dependenciaId)) {
            if (!asignacion.getUsuarioId().equals(solicitud.getUsuarioId())) {
                notificacionService.registrarEvento(asignacion.getUsuarioId(), "KIPU", tipo, mensaje,
                        "SOLICITUD", solicitud.getId());
            }
        }
    }

    private boolean puedeAtenderUnidad(Long usuarioId, Long dependenciaId) {
        KipuDependencia dependencia = dependencia(dependenciaId);
        if (dependencia == null) {
            return false;
        }
        if (permisoService.esAdminGlobal(usuarioId)) {
            return true;
        }
        List<String> roles = permisoService.rolesEfectivos(usuarioId, dependencia.getFacultadCodigo());
        if (roles.contains(PermisoService.SUPERVISOR) || roles.contains(PermisoService.ADMINISTRADOR)) {
            return true;
        }
        return roles.contains(PermisoService.TECNICO)
                && usuarioDependenciaRepository.existsByUsuarioIdAndDependenciaId(usuarioId, dependenciaId);
    }

    private boolean puedeSupervisar(Long usuarioId, String facultadCodigo) {
        if (permisoService.esAdminGlobal(usuarioId)) {
            return true;
        }
        List<String> roles = permisoService.rolesEfectivos(usuarioId, facultadCodigo);
        return roles.contains(PermisoService.SUPERVISOR) || roles.contains(PermisoService.ADMINISTRADOR);
    }

    private ExpedienteResponse expediente(Long actorId, KipuSolicitud solicitud) {
        KipuDependencia actual = dependencia(solicitud.getDependenciaActualId());
        boolean unidad = puedeAtenderUnidad(actorId, solicitud.getDependenciaActualId());
        boolean supervisor = puedeSupervisar(actorId, solicitud.getFacultadCodigo());
        boolean pagoHabilitado = !pagoBloqueante(solicitud);
        boolean verNotas = (unidad || supervisor) && pagoHabilitado;
        boolean activo = List.of("REGISTRADO", "EN_REVISION", "CORREGIDO", "DERIVADO")
                .contains(solicitud.getEstado());
        List<MovimientoResponse> movimientos = movimientoRepository
                .findBySolicitudIdOrderByCreadoEnAsc(solicitud.getId()).stream()
                .filter(item -> item.isPublica() || verNotas)
                .map(item -> new MovimientoResponse(item.getId(),
                        nombreDependencia(item.getOrigenDependenciaId()),
                        nombreDependencia(item.getDestinoDependenciaId()),
                        item.getAccion(), nombreRevisor(item.getActorId()), item.getNota(),
                        item.isPublica(), item.getCreadoEn()))
                .toList();
        List<NotaResponse> notas = verNotas
                ? notaRepository.findBySolicitudIdOrderByCreadaEnAsc(solicitud.getId()).stream()
                        .map(item -> new NotaResponse(item.getId(), nombreRevisor(item.getActorId()),
                                item.getTexto(), item.getCreadaEn()))
                        .toList()
                : List.of();
        KipuTramiteRuta siguiente = siguientePaso(solicitud);
        return new ExpedienteResponse(
                solicitud.getDependenciaActualId(), actual == null ? null : actual.getNombre(),
                solicitud.getAsignadoA(), nombreRevisor(solicitud.getAsignadoA()),
                siguiente == null ? null : siguiente.getDependenciaId(),
                siguiente == null ? null : nombreDependencia(siguiente.getDependenciaId()),
                solicitud.getFechaLimite(), estaVencida(solicitud),
                supervisor && activo && pagoHabilitado && siguientePaso(solicitud) != null,
                supervisor && activo && pagoHabilitado && pasoAnterior(solicitud) != null,
                supervisor && activo && pagoHabilitado,
                verNotas,
                ruta(solicitud.getTramiteId()).stream()
                        .map(paso -> new RutaPasoResponse(paso.getDependenciaId(),
                                nombreDependencia(paso.getDependenciaId()) == null ? null
                                        : dependencia(paso.getDependenciaId()).getCodigo(),
                                nombreDependencia(paso.getDependenciaId()), paso.getOrden(),
                                paso.getPlazoDias()))
                        .toList(),
                movimientos, notas);
    }

    private List<DependenciaResponse> dependencias(String facultadCodigo) {
        return dependenciaRepository.findByFacultadCodigoAndActivoTrueOrderByOrdenAsc(facultadCodigo).stream()
                .map(item -> new DependenciaResponse(item.getId(), item.getFacultadCodigo(), item.getCodigo(),
                        item.getNombre(), item.getOrden(), item.isActivo()))
                .toList();
    }

    @Transactional
    public SolicitudDetalleResponse tomar(Long actorId, Long id) {
        KipuSolicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        if (!puedeAtenderUnidad(actorId, solicitud.getDependenciaActualId())) {
            throw sinPermiso();
        }
        validarPagoHabilitado(solicitud);
        if (!List.of("REGISTRADO", "CORREGIDO", "EN_REVISION", "DERIVADO").contains(solicitud.getEstado())) {
            throw bad("La solicitud no está disponible para tomar");
        }
        solicitud.setAsignadoA(actorId);
        solicitud.setEstado("EN_REVISION");
        solicitudRepository.save(solicitud);
        movimiento(solicitud, solicitud.getDependenciaActualId(), solicitud.getDependenciaActualId(),
                "TOMADO", actorId, "Expediente tomado por " + nombreRevisor(actorId) + ".", false);
        return detalle(actorId, id);
    }

    @Transactional
    public SolicitudDetalleResponse asignar(Long actorId, Long id, AsignarRequest request) {
        KipuSolicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        if (!puedeSupervisar(actorId, solicitud.getFacultadCodigo())) {
            throw sinPermiso();
        }
        validarPagoHabilitado(solicitud);
        if (!usuarioDependenciaRepository.existsByUsuarioIdAndDependenciaId(request.usuarioId(),
                solicitud.getDependenciaActualId())) {
            throw bad("El usuario no pertenece a la unidad actual");
        }
        solicitud.setAsignadoA(request.usuarioId());
        solicitud.setEstado("EN_REVISION");
        solicitudRepository.save(solicitud);
        movimiento(solicitud, solicitud.getDependenciaActualId(), solicitud.getDependenciaActualId(),
                "ASIGNADO", actorId, "Asignado a " + nombreRevisor(request.usuarioId()) + ".", false);
        notificacionService.registrarEvento(request.usuarioId(), "KIPU", "ASIGNACION",
                "Se te asignó la solicitud " + solicitud.getCodigo() + ".", "SOLICITUD", solicitud.getId());
        return detalle(actorId, id);
    }

    @Transactional
    public SolicitudDetalleResponse derivar(Long actorId, Long id, DerivarRequest request) {
        KipuSolicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        if (!puedeAtenderUnidad(actorId, solicitud.getDependenciaActualId())) {
            throw sinPermiso();
        }
        if (!puedeSupervisar(actorId, solicitud.getFacultadCodigo())) {
            throw sinPermiso();
        }
        validarPagoHabilitado(solicitud);
        if (!List.of("REGISTRADO", "CORREGIDO", "EN_REVISION", "DERIVADO").contains(solicitud.getEstado())) {
            throw bad("La solicitud no se puede derivar en su estado actual");
        }
        KipuTramiteRuta siguiente = siguientePaso(solicitud);
        if (siguiente == null || !siguiente.getDependenciaId().equals(request.destinoId())) {
            throw bad("El destino no corresponde al siguiente paso de la ruta");
        }
        KipuDependencia destino = dependencia(siguiente.getDependenciaId());
        if (destino == null || !destino.isActivo()
                || !destino.getFacultadCodigo().equals(solicitud.getFacultadCodigo())) {
            throw bad("La unidad de destino no es válida para esta facultad");
        }
        List<KipuSolicitudRequisito> requisitos =
                requisitoRepository.findBySolicitudIdOrderByOrdenAsc(id);
        boolean pendientes = requisitos.stream()
                .filter(item -> item.getDependenciaId() == null
                        || item.getDependenciaId().equals(solicitud.getDependenciaActualId()))
                .anyMatch(item -> !"VISTO".equals(item.getEstado()));
        if (pendientes) {
            throw bad("Marca como vistos todos los documentos de la unidad antes de derivar");
        }
        Long origen = solicitud.getDependenciaActualId();
        solicitud.setDependenciaActualId(destino.getId());
        solicitud.setAsignadoA(null);
        solicitud.setEstado("DERIVADO");
        solicitud.setFechaLimite(fechaLimite(siguiente.getPlazoDias()));
        solicitudRepository.save(solicitud);
        movimiento(solicitud, origen, destino.getId(), "DERIVADO", actorId,
                request.nota() == null || request.nota().isBlank() ? null : request.nota().trim(), true);
        notificarUnidad(destino.getId(), solicitud, "DERIVACION",
                "Nueva solicitud derivada: " + solicitud.getCodigo() + ".");
        notificar(solicitud, "DERIVACION",
                "Tu solicitud " + solicitud.getCodigo() + " fue derivada a " + destino.getNombre() + ".");
        return detalle(actorId, id);
    }

    @Transactional
    public SolicitudDetalleResponse devolver(Long actorId, Long id, DevolverRequest request) {
        KipuSolicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        if (!puedeSupervisar(actorId, solicitud.getFacultadCodigo())) {
            throw sinPermiso();
        }
        KipuTramiteRuta anterior = pasoAnterior(solicitud);
        if (anterior == null) {
            throw bad("La solicitud ya está en el primer paso de la ruta");
        }
        Long origen = solicitud.getDependenciaActualId();
        solicitud.setDependenciaActualId(anterior.getDependenciaId());
        solicitud.setAsignadoA(null);
        solicitud.setEstado("EN_REVISION");
        solicitud.setFechaLimite(fechaLimite(anterior.getPlazoDias()));
        solicitudRepository.save(solicitud);
        movimiento(solicitud, origen, anterior.getDependenciaId(), "DEVUELTO", actorId,
                request.nota().trim(), true);
        notificarUnidad(anterior.getDependenciaId(), solicitud, "DEVOLUCION",
                "Solicitud devuelta: " + solicitud.getCodigo() + ".");
        notificar(solicitud, "DEVOLUCION",
                "Tu solicitud " + solicitud.getCodigo() + " fue devuelta a "
                        + nombreDependencia(anterior.getDependenciaId()) + ".");
        return detalle(actorId, id);
    }

    @Transactional
    public NotaResponse agregarNota(Long actorId, Long id, NotaRequest request) {
        KipuSolicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        if (!puedeAtenderUnidad(actorId, solicitud.getDependenciaActualId())
                && !puedeSupervisar(actorId, solicitud.getFacultadCodigo())) {
            throw sinPermiso();
        }
        KipuSolicitudNota nota = new KipuSolicitudNota();
        nota.setSolicitudId(id);
        nota.setActorId(actorId);
        nota.setTexto(request.texto().trim());
        notaRepository.save(nota);
        return new NotaResponse(nota.getId(), nombreRevisor(actorId), nota.getTexto(), nota.getCreadaEn());
    }

    @Transactional(readOnly = true)
    public List<DependenciaResponse> dependencias(Long actorId, String facultadSolicitada) {
        String facultad = permisoService.facultadEfectiva(actorId, facultadSolicitada);
        if (facultad == null) {
            if (!permisoService.esAdminGlobal(actorId)) {
                throw sinPermiso();
            }
            return dependenciaRepository.findAll().stream()
                    .filter(KipuDependencia::isActivo)
                    .map(item -> new DependenciaResponse(item.getId(), item.getFacultadCodigo(), item.getCodigo(),
                            item.getNombre(), item.getOrden(), item.isActivo()))
                    .toList();
        }
        if (!permisoService.facultadesVisibles(actorId).contains(facultad)) {
            throw sinPermiso();
        }
        List<DependenciaResponse> unidades = dependencias(facultad);
        if (puedeSupervisar(actorId, facultad)) {
            return unidades;
        }
        return unidades.stream()
                .filter(unidad -> usuarioDependenciaRepository.existsByUsuarioIdAndDependenciaId(actorId, unidad.id()))
                .toList();
    }

    @Transactional(readOnly = true)
    public String reporteCsv(Long actorId, String facultad) {
        List<SolicitudResumenResponse> lista = bandeja(actorId, facultad, null);
        StringBuilder csv = new StringBuilder();
        csv.append("codigo,tramite,facultad,estado,pago,unidad,asignado,vencida,creado_en\n");
        for (SolicitudResumenResponse item : lista) {
            csv.append(csv(item.codigo())).append(',')
                    .append(csv(item.tramiteNombre())).append(',')
                    .append(csv(item.facultadNombre())).append(',')
                    .append(csv(item.estado())).append(',')
                    .append(csv(item.pagoEstado() == null ? "" : item.pagoEstado())).append(',')
                    .append(csv(item.dependenciaActualNombre())).append(',')
                    .append(csv(item.asignadoNombre())).append(',')
                    .append(item.vencida() ? "SI" : "NO").append(',')
                    .append(csv(item.creadoEn() == null ? "" : item.creadoEn().toString())).append('\n');
        }
        return csv.toString();
    }

    private String csv(String valor) {
        if (valor == null) {
            return "";
        }
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }

    @Transactional(readOnly = true)
    public List<MovimientoResponse> movimientos(Long actorId, Long id) {
        KipuSolicitud solicitud = solicitudRepository.findById(id)
                .orElseThrow(() -> notFound("La solicitud no existe"));
        boolean propia = solicitud.getUsuarioId().equals(actorId);
        boolean staff = permisoService.puedeAtenderKipu(actorId, solicitud.getFacultadCodigo());
        if (!propia && !staff) {
            throw sinPermiso();
        }
        boolean verInternos = puedeAtenderUnidad(actorId, solicitud.getDependenciaActualId())
                || puedeSupervisar(actorId, solicitud.getFacultadCodigo());
        return movimientoRepository.findBySolicitudIdOrderByCreadoEnAsc(id).stream()
                .filter(item -> item.isPublica() || verInternos)
                .map(item -> new MovimientoResponse(item.getId(),
                        nombreDependencia(item.getOrigenDependenciaId()),
                        nombreDependencia(item.getDestinoDependenciaId()), item.getAccion(),
                        nombreRevisor(item.getActorId()), item.getNota(), item.isPublica(), item.getCreadoEn()))
                .toList();
    }
}

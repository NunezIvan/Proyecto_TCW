package pe.edu.unmsm.sayana.kancha.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.unmsm.sayana.hubidentity.domain.Facultad;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.repository.FacultadRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.hubidentity.service.NotificacionService;
import pe.edu.unmsm.sayana.kancha.domain.KanchaCategoriaIncidencia;
import pe.edu.unmsm.sayana.kancha.domain.KanchaEspacio;
import pe.edu.unmsm.sayana.kancha.domain.KanchaEspacioBloqueo;
import pe.edu.unmsm.sayana.kancha.domain.KanchaIncidencia;
import pe.edu.unmsm.sayana.kancha.domain.KanchaIncidenciaEvento;
import pe.edu.unmsm.sayana.kancha.domain.KanchaReserva;
import pe.edu.unmsm.sayana.kancha.domain.KanchaReservaEvento;
import pe.edu.unmsm.sayana.kancha.dto.*;
import pe.edu.unmsm.sayana.kancha.repository.*;
import pe.edu.unmsm.sayana.shared.error.ApiException;
import pe.edu.unmsm.sayana.shared.security.PermisoService;

@Service
@RequiredArgsConstructor
public class KanchaService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Set<String> RESERVA_ESTADOS = Set.of("PENDIENTE", "APROBADA", "RECHAZADA", "CANCELADA");
    private static final Set<String> INCIDENCIA_ESTADOS =
            Set.of("REPORTADO", "ASIGNADO", "EN_ATENCION", "RESUELTO", "CERRADO");
    private static final Set<String> INCIDENCIA_PRIORIDADES = Set.of("BAJA", "MEDIA", "ALTA");

    private final KanchaEspacioRepository espacioRepository;
    private final KanchaEspacioBloqueoRepository bloqueoRepository;
    private final KanchaReservaRepository reservaRepository;
    private final KanchaReservaEventoRepository reservaEventoRepository;
    private final KanchaCategoriaIncidenciaRepository categoriaRepository;
    private final KanchaIncidenciaRepository incidenciaRepository;
    private final KanchaIncidenciaEventoRepository incidenciaEventoRepository;
    private final KanchaDocumentoService documentoService;
    private final UsuarioRepository usuarioRepository;
    private final FacultadRepository facultadRepository;
    private final NotificacionService notificacionService;
    private final PermisoService permisoService;

    @Transactional(readOnly = true)
    public List<KanchaEspacioResponse> espacios(Long actorId, String facultad, String tipo, String q) {
        String efectiva = permisoService.facultadEfectiva(actorId, facultad);
        Map<String, Facultad> facultades = facultadRepository.findAll().stream()
                .collect(Collectors.toMap(Facultad::getCodigo, Function.identity()));
        String texto = q == null ? null : q.trim().toLowerCase(Locale.ROOT);
        List<KanchaEspacio> base = efectiva == null
                ? espacioRepository.findAllByOrderByOrdenAsc()
                : tipo == null || tipo.isBlank()
                        ? espacioRepository.findByFacultadCodigoAndActivoTrueOrderByOrdenAsc(efectiva)
                        : espacioRepository.findByFacultadCodigoOrderByOrdenAsc(efectiva);
        return base.stream()
                .filter(KanchaEspacio::isActivo)
                .filter(espacio -> tipo == null || tipo.isBlank() || tipo.equalsIgnoreCase(espacio.getTipo()))
                .filter(espacio -> texto == null || texto.isBlank()
                        || (espacio.getNombre() + " " + espacio.getCodigo() + " " + espacio.getUbicacion())
                                .toLowerCase(Locale.ROOT).contains(texto))
                .map(espacio -> aEspacio(espacio, facultades))
                .toList();
    }

    @Transactional(readOnly = true)
    public KanchaEspacioResponse espacio(Long id) {
        Map<String, Facultad> facultades = facultadRepository.findAll().stream()
                .collect(Collectors.toMap(Facultad::getCodigo, Function.identity()));
        return aEspacio(espacioEntidad(id), facultades);
    }

    @Transactional(readOnly = true)
    public List<KanchaIntervaloResponse> disponibilidad(Long espacioId, LocalDate fecha) {
        espacioEntidad(espacioId);
        LocalDate dia = fecha == null ? LocalDate.now() : fecha;
        LocalDateTime inicio = dia.atStartOfDay();
        LocalDateTime fin = dia.plusDays(1).atStartOfDay();
        List<KanchaIntervaloResponse> intervalos = new ArrayList<>();
        reservaRepository.findByEspacioIdAndEstadoInAndInicioLessThanAndFinGreaterThan(
                        espacioId, List.of("PENDIENTE", "APROBADA"), fin, inicio)
                .forEach(reserva -> intervalos.add(new KanchaIntervaloResponse(
                        reserva.getInicio(), reserva.getFin(), reserva.getEstado())));
        bloqueoRepository.findByEspacioIdAndInicioLessThanAndFinGreaterThan(espacioId, fin, inicio)
                .forEach(bloqueo -> intervalos.add(new KanchaIntervaloResponse(
                        bloqueo.getInicio(), bloqueo.getFin(), "BLOQUEADO")));
        return intervalos.stream().sorted(java.util.Comparator.comparing(KanchaIntervaloResponse::inicio)).toList();
    }

    @Transactional
    public KanchaReservaResponse crearReserva(Long usuarioId, KanchaReservaRequest request) {
        KanchaEspacio espacio = espacioEntidad(request.espacioId());
        if (!espacio.isActivo()) {
            throw bad("El espacio no está disponible");
        }
        if (!request.inicio().isBefore(request.fin())) {
            throw bad("La hora de inicio debe ser anterior a la de fin");
        }
        if (request.inicio().isBefore(LocalDateTime.now())) {
            throw bad("No se puede reservar en el pasado");
        }
        boolean cruce = !reservaRepository.findByEspacioIdAndEstadoInAndInicioLessThanAndFinGreaterThan(
                espacio.getId(), List.of("PENDIENTE", "APROBADA"), request.fin(), request.inicio()).isEmpty()
                || !bloqueoRepository.findByEspacioIdAndInicioLessThanAndFinGreaterThan(
                        espacio.getId(), request.fin(), request.inicio()).isEmpty();
        if (cruce) {
            throw new ApiException(HttpStatus.CONFLICT, "HORARIO_OCUPADO",
                    "El espacio ya tiene una reserva o bloqueo en ese horario");
        }
        BigDecimal horas = BigDecimal.valueOf(Duration.between(request.inicio(), request.fin()).toMinutes())
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        KanchaReserva reserva = new KanchaReserva();
        reserva.setCodigo(codigo("RES", reservaRepository::existsByCodigo));
        reserva.setUsuarioId(usuarioId);
        reserva.setEspacioId(espacio.getId());
        reserva.setFacultadCodigo(espacio.getFacultadCodigo());
        reserva.setInicio(request.inicio());
        reserva.setFin(request.fin());
        reserva.setMotivo(request.motivo().trim());
        reserva.setEstado(espacio.isRequiereAprobacion() ? "PENDIENTE" : "APROBADA");
        reserva.setTotal(espacio.getTarifaHora().multiply(horas).setScale(2, RoundingMode.HALF_UP));
        reservaRepository.save(reserva);
        eventoReserva(reserva, reserva.getEstado(),
                espacio.isRequiereAprobacion() ? "Reserva registrada, pendiente de aprobación."
                        : "Reserva confirmada automáticamente.", usuarioId);
        if (espacio.isRequiereAprobacion()) {
            notificarStaff(reserva.getFacultadCodigo(), "RESERVA_NUEVA",
                    "Nueva reserva " + reserva.getCodigo() + " de " + espacio.getNombre(), "RESERVA", reserva.getId());
        } else {
            notificar(usuarioId, "RESERVA_APROBADA",
                    "Tu reserva " + reserva.getCodigo() + " fue confirmada.", "RESERVA", reserva.getId());
        }
        return aReserva(reserva);
    }

    @Transactional(readOnly = true)
    public List<KanchaReservaResponse> misReservas(Long usuarioId) {
        return reservaRepository.findByUsuarioIdOrderByCreadoEnDesc(usuarioId).stream()
                .map(this::aReserva).toList();
    }

    @Transactional(readOnly = true)
    public KanchaReservaResponse reserva(Long usuarioId, Long id) {
        KanchaReserva reserva = reserva(id);
        boolean propia = reserva.getUsuarioId().equals(usuarioId);
        if (!propia && !permisoService.puedeAtenderKancha(usuarioId, reserva.getFacultadCodigo())) {
            throw sinPermiso();
        }
        return aReserva(reserva);
    }

    @Transactional
    public KanchaReservaResponse cancelarReserva(Long usuarioId, Long id) {
        KanchaReserva reserva = reserva(id);
        if (!reserva.getUsuarioId().equals(usuarioId)) {
            throw sinPermiso();
        }
        if (!List.of("PENDIENTE", "APROBADA").contains(reserva.getEstado())) {
            throw bad("La reserva ya no se puede cancelar");
        }
        reserva.setEstado("CANCELADA");
        reservaRepository.save(reserva);
        eventoReserva(reserva, "CANCELADA", "Reserva cancelada por el solicitante.", usuarioId);
        notificarStaff(reserva.getFacultadCodigo(), "RESERVA_CANCELADA",
                "Reserva cancelada: " + reserva.getCodigo(), "RESERVA", reserva.getId());
        return aReserva(reserva);
    }

    @Transactional(readOnly = true)
    public List<KanchaReservaResponse> bandejaReservas(Long actorId, String facultadSolicitada) {
        String facultad = permisoService.facultadEfectiva(actorId, facultadSolicitada);
        if (facultad == null) {
            if (!permisoService.esAdminGlobal(actorId)) {
                throw sinPermiso();
            }
            return reservaRepository.findAll().stream()
                    .sorted((a, b) -> b.getCreadoEn().compareTo(a.getCreadoEn()))
                    .map(this::aReserva).toList();
        }
        if (!permisoService.puedeAtenderKancha(actorId, facultad)) {
            throw sinPermiso();
        }
        return reservaRepository.findByFacultadCodigoInOrderByCreadoEnDesc(List.of(facultad)).stream()
                .map(this::aReserva).toList();
    }

    @Transactional
    public KanchaReservaResponse revisarReserva(Long actorId, Long id, KanchaRevisionRequest request) {
        KanchaReserva reserva = reserva(id);
        if (!permisoService.puedeAprobarReservasKancha(actorId, reserva.getFacultadCodigo())) {
            throw sinPermiso();
        }
        String estado = request.estado() == null ? "" : request.estado().trim().toUpperCase(Locale.ROOT);
        if (!Set.of("APROBADA", "RECHAZADA").contains(estado)) {
            throw bad("Estado de reserva no válido");
        }
        if (!"PENDIENTE".equals(reserva.getEstado())) {
            throw bad("La reserva ya fue revisada");
        }
        String observacion = request.observacion() == null ? null : request.observacion().trim();
        if ("RECHAZADA".equals(estado) && (observacion == null || observacion.isBlank())) {
            throw bad("Indica el motivo del rechazo");
        }
        reserva.setEstado(estado);
        reserva.setObservacion(observacion);
        reservaRepository.save(reserva);
        eventoReserva(reserva, estado, "Reserva " + estado.toLowerCase(Locale.ROOT)
                + (observacion == null ? "" : ": " + observacion), actorId);
        notificar(reserva.getUsuarioId(), "RESERVA_" + estado,
                "Tu reserva " + reserva.getCodigo() + " pasó a " + estado + ".", "RESERVA", reserva.getId());
        return aReserva(reserva);
    }

    @Transactional
    public KanchaIncidenciaResponse crearIncidencia(Long usuarioId, KanchaIncidenciaRequest request) {
        KanchaEspacio espacio = request.espacioId() == null ? null : espacioEntidad(request.espacioId());
        KanchaCategoriaIncidencia categoria = categoria(request.categoriaId());
        String facultad = espacio != null ? espacio.getFacultadCodigo()
                : permisoService.facultadEfectiva(usuarioId, null);
        if (facultad == null) {
            facultad = permisoService.facultadesVisibles(usuarioId).stream().findFirst().orElse(null);
        }
        if (facultad == null) {
            throw bad("Selecciona un espacio o una facultad para reportar la incidencia");
        }
        String prioridad = request.prioridad().trim().toUpperCase(Locale.ROOT);
        if (!INCIDENCIA_PRIORIDADES.contains(prioridad)) {
            throw bad("Prioridad no válida");
        }
        KanchaIncidencia incidencia = new KanchaIncidencia();
        incidencia.setCodigo(codigo("INC", incidenciaRepository::existsByCodigo));
        incidencia.setUsuarioId(usuarioId);
        incidencia.setEspacioId(espacio == null ? null : espacio.getId());
        incidencia.setFacultadCodigo(facultad);
        incidencia.setCategoriaId(categoria.getId());
        incidencia.setPrioridad(prioridad);
        incidencia.setDescripcion(request.descripcion().trim());
        incidencia.setUbicacion(request.ubicacion().trim());
        incidencia.setLatitud(request.latitud());
        incidencia.setLongitud(request.longitud());
        incidencia.setEstado("REPORTADO");
        incidencia.setFechaLimite(fechaLimite(prioridad));
        incidenciaRepository.save(incidencia);
        eventoIncidencia(incidencia, "REPORTADO", "Incidencia reportada.", usuarioId);
        notificarStaff(facultad, "INCIDENCIA_NUEVA",
                "Nueva incidencia " + incidencia.getCodigo() + ": " + incidencia.getDescripcion(),
                "INCIDENCIA", incidencia.getId());
        return aIncidencia(incidencia);
    }

    @Transactional
    public KanchaIncidenciaResponse subirFoto(Long usuarioId, Long id, MultipartFile archivo) {
        KanchaIncidencia incidencia = incidencia(id);
        if (!incidencia.getUsuarioId().equals(usuarioId)) {
            throw sinPermiso();
        }
        if ("CERRADO".equals(incidencia.getEstado())) {
            throw bad("La incidencia ya está cerrada");
        }
        KanchaDocumentoService.Guardado guardado = documentoService.guardar(archivo, "incidencias/" + id);
        incidencia.setFoto(guardado.ruta());
        incidencia.setFotoNombre(guardado.nombreOriginal());
        incidenciaRepository.save(incidencia);
        return aIncidencia(incidencia);
    }

    @Transactional(readOnly = true)
    public List<KanchaIncidenciaResponse> misIncidencias(Long usuarioId) {
        return incidenciaRepository.findByUsuarioIdOrderByCreadoEnDesc(usuarioId).stream()
                .map(this::aIncidencia).toList();
    }

    @Transactional(readOnly = true)
    public KanchaIncidenciaResponse incidencia(Long usuarioId, Long id) {
        KanchaIncidencia incidencia = incidencia(id);
        boolean propia = incidencia.getUsuarioId().equals(usuarioId);
        if (!propia && !permisoService.puedeAtenderKancha(usuarioId, incidencia.getFacultadCodigo())) {
            throw sinPermiso();
        }
        return aIncidencia(incidencia);
    }

    @Transactional(readOnly = true)
    public ArchivoFoto foto(Long usuarioId, Long id) {
        KanchaIncidencia incidencia = incidencia(id);
        if (!incidencia.getUsuarioId().equals(usuarioId)
                && !permisoService.puedeAtenderKancha(usuarioId, incidencia.getFacultadCodigo())) {
            throw sinPermiso();
        }
        return new ArchivoFoto(documentoService.leer(incidencia.getFoto()), incidencia.getFotoNombre());
    }

    public record ArchivoFoto(byte[] contenido, String nombre) {
    }

    @Transactional(readOnly = true)
    public List<KanchaIncidenciaResponse> bandejaIncidencias(Long actorId, String facultadSolicitada) {
        String facultad = permisoService.facultadEfectiva(actorId, facultadSolicitada);
        if (facultad == null) {
            if (!permisoService.esAdminGlobal(actorId)) {
                throw sinPermiso();
            }
            return incidenciaRepository.findAll().stream()
                    .sorted((a, b) -> b.getCreadoEn().compareTo(a.getCreadoEn()))
                    .map(this::aIncidencia).toList();
        }
        if (!permisoService.puedeAtenderKancha(actorId, facultad)) {
            throw sinPermiso();
        }
        return incidenciaRepository.findByFacultadCodigoInOrderByCreadoEnDesc(List.of(facultad)).stream()
                .map(this::aIncidencia).toList();
    }

    @Transactional
    public KanchaIncidenciaResponse asignarIncidencia(Long actorId, Long id, Long usuarioId) {
        KanchaIncidencia incidencia = incidencia(id);
        if (!permisoService.puedeAtenderKancha(actorId, incidencia.getFacultadCodigo())) {
            throw sinPermiso();
        }
        boolean supervisor = permisoService.puedeMantenerKancha(actorId, incidencia.getFacultadCodigo());
        if (!supervisor && !usuarioId.equals(actorId)) {
            throw sinPermiso();
        }
        if (!"REPORTADO".equals(incidencia.getEstado())
                && !(supervisor && "ASIGNADO".equals(incidencia.getEstado()))) {
            throw bad("La incidencia no está disponible para asignación");
        }
        if (!usuarioRepository.idsStaffFacultad(incidencia.getFacultadCodigo()).contains(usuarioId)) {
            throw bad("El usuario no es personal de la facultad");
        }
        incidencia.setAsignadoA(usuarioId);
        incidencia.setEstado("ASIGNADO");
        incidenciaRepository.save(incidencia);
        eventoIncidencia(incidencia, "ASIGNADO", "Asignada a " + nombre(usuarioId) + ".", actorId);
        notificar(usuarioId, "INCIDENCIA_ASIGNADA",
                "Se te asignó la incidencia " + incidencia.getCodigo() + ".", "INCIDENCIA", id);
        notificar(incidencia.getUsuarioId(), "INCIDENCIA_ASIGNADA",
                "Tu incidencia " + incidencia.getCodigo() + " fue asignada.", "INCIDENCIA", id);
        return aIncidencia(incidencia);
    }

    @Transactional
    public KanchaIncidenciaResponse revisarIncidencia(Long actorId, Long id, KanchaRevisionRequest request) {
        KanchaIncidencia incidencia = incidencia(id);
        if (!permisoService.puedeAtenderKancha(actorId, incidencia.getFacultadCodigo())) {
            throw sinPermiso();
        }
        String estado = request.estado() == null ? "" : request.estado().trim().toUpperCase(Locale.ROOT);
        if (!Set.of("EN_ATENCION", "RESUELTO", "CERRADO").contains(estado)) {
            throw bad("Estado de incidencia no válido");
        }
        boolean supervisor = permisoService.puedeMantenerKancha(actorId, incidencia.getFacultadCodigo());
        boolean asignado = incidencia.getAsignadoA() != null && incidencia.getAsignadoA().equals(actorId);
        if ("EN_ATENCION".equals(estado) && !"ASIGNADO".equals(incidencia.getEstado())) {
            throw bad("La incidencia debe estar asignada antes de atenderla");
        }
        if ("RESUELTO".equals(estado) && !"EN_ATENCION".equals(incidencia.getEstado())) {
            throw bad("La incidencia debe estar en atención antes de resolverla");
        }
        if ("CERRADO".equals(estado) && !"RESUELTO".equals(incidencia.getEstado())) {
            throw bad("La incidencia debe estar resuelta antes de cerrarla");
        }
        if ("CERRADO".equals(estado) && !supervisor) {
            throw sinPermiso();
        }
        if (!supervisor && !asignado) {
            throw sinPermiso();
        }
        incidencia.setEstado(estado);
        incidencia.setObservacion(request.observacion());
        incidenciaRepository.save(incidencia);
        eventoIncidencia(incidencia, estado,
                "Estado actualizado a " + estado + (request.observacion() == null || request.observacion().isBlank()
                        ? "." : ": " + request.observacion().trim()), actorId);
        notificar(incidencia.getUsuarioId(), "INCIDENCIA_" + estado,
                "Tu incidencia " + incidencia.getCodigo() + " pasó a " + estado + ".",
                "INCIDENCIA", id);
        return aIncidencia(incidencia);
    }

    @Transactional(readOnly = true)
    public List<KanchaCategoriaResponse> categorias() {
        return categoriaRepository.findByActivoTrueOrderByOrdenAsc().stream()
                .map(this::aCategoria).toList();
    }

    @Transactional(readOnly = true)
    public List<KanchaEspacioResponse> espaciosAdmin(Long actorId) {
        List<String> visibles = permisoService.facultadesVisibles(actorId);
        Map<String, Facultad> facultades = facultadRepository.findAll().stream()
                .collect(Collectors.toMap(Facultad::getCodigo, Function.identity()));
        return espacioRepository.findAllByOrderByOrdenAsc().stream()
                .filter(espacio -> visibles.contains(espacio.getFacultadCodigo()))
                .map(espacio -> aEspacio(espacio, facultades)).toList();
    }

    @Transactional
    public KanchaEspacioResponse crearEspacio(Long actorId, KanchaEspacioAdminRequest request) {
        if (!permisoService.puedeEditarKancha(actorId, request.facultadCodigo())) {
            throw sinPermiso();
        }
        if (espacioRepository.findByCodigo(request.codigo().trim().toUpperCase(Locale.ROOT)).isPresent()) {
            throw conflicto("Ya existe un espacio con ese código");
        }
        KanchaEspacio espacio = new KanchaEspacio();
        aplicarEspacio(espacio, request);
        espacioRepository.save(espacio);
        return espacio(espacio.getId());
    }

    @Transactional
    public KanchaEspacioResponse editarEspacio(Long actorId, Long id, KanchaEspacioAdminRequest request) {
        KanchaEspacio espacio = espacioEntidad(id);
        if (!permisoService.puedeEditarKancha(actorId, espacio.getFacultadCodigo())) {
            throw sinPermiso();
        }
        aplicarEspacio(espacio, request);
        espacioRepository.save(espacio);
        return espacio(id);
    }

    @Transactional
    public KanchaCategoriaResponse guardarCategoria(Long actorId, Long id, KanchaCategoriaAdminRequest request) {
        if (!permisoService.esAdminGlobal(actorId)) {
            throw sinPermiso();
        }
        KanchaCategoriaIncidencia categoria = id == null ? new KanchaCategoriaIncidencia() : categoria(id);
        categoria.setNombre(request.nombre().trim());
        categoria.setIcono(request.icono() == null || request.icono().isBlank()
                ? "pi-exclamation-circle" : request.icono().trim());
        categoria.setActivo(request.activo() == null || request.activo());
        categoria.setOrden(request.orden() == null ? 0 : request.orden());
        categoriaRepository.save(categoria);
        return aCategoria(categoria);
    }

    @Transactional(readOnly = true)
    public KanchaResumenResponse resumen(Long actorId) {
        List<String> visibles = permisoService.facultadesVisibles(actorId);
        List<KanchaReserva> reservas = reservaRepository.findAll().stream()
                .filter(item -> visibles.contains(item.getFacultadCodigo())).toList();
        List<KanchaIncidencia> incidencias = incidenciaRepository.findAll().stream()
                .filter(item -> visibles.contains(item.getFacultadCodigo())).toList();
        return new KanchaResumenResponse(
                espacioRepository.findAll().stream().filter(item -> visibles.contains(item.getFacultadCodigo())).count(),
                reservas.stream().filter(item -> "PENDIENTE".equals(item.getEstado())).count(),
                reservas.stream().filter(item -> "APROBADA".equals(item.getEstado())).count(),
                incidencias.stream().filter(item -> List.of("REPORTADO", "ASIGNADO", "EN_ATENCION")
                        .contains(item.getEstado())).count(),
                incidencias.stream().filter(item -> "RESUELTO".equals(item.getEstado())).count());
    }

    private KanchaEspacio espacioEntidad(Long id) {
        return espacioRepository.findById(id)
                .orElseThrow(() -> notFound("El espacio no existe"));
    }

    private KanchaReserva reserva(Long id) {
        return reservaRepository.findById(id)
                .orElseThrow(() -> notFound("La reserva no existe"));
    }

    private KanchaIncidencia incidencia(Long id) {
        return incidenciaRepository.findById(id)
                .orElseThrow(() -> notFound("La incidencia no existe"));
    }

    private KanchaCategoriaIncidencia categoria(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> notFound("La categoría no existe"));
    }

    private void aplicarEspacio(KanchaEspacio espacio, KanchaEspacioAdminRequest request) {
        espacio.setCodigo(request.codigo().trim().toUpperCase(Locale.ROOT));
        espacio.setNombre(request.nombre().trim());
        espacio.setTipo(request.tipo().trim().toUpperCase(Locale.ROOT));
        espacio.setFacultadCodigo(request.facultadCodigo().trim());
        espacio.setUbicacion(request.ubicacion().trim());
        espacio.setCapacidad(Math.max(0, request.capacidad()));
        espacio.setDescripcion(request.descripcion());
        espacio.setTarifaHora(request.tarifaHora() == null ? BigDecimal.ZERO : request.tarifaHora());
        espacio.setRequiereAprobacion(request.requiereAprobacion() == null || request.requiereAprobacion());
        espacio.setActivo(request.activo() == null || request.activo());
        espacio.setOrden(request.orden() == null ? 0 : request.orden());
    }

    private KanchaEspacioResponse aEspacio(KanchaEspacio espacio, Map<String, Facultad> facultades) {
        Facultad facultad = facultades.get(espacio.getFacultadCodigo());
        return new KanchaEspacioResponse(espacio.getId(), espacio.getCodigo(), espacio.getNombre(),
                espacio.getTipo(), espacio.getFacultadCodigo(),
                facultad == null ? espacio.getFacultadCodigo() : facultad.getNombre(),
                espacio.getUbicacion(), espacio.getCapacidad(), espacio.getDescripcion(),
                espacio.getTarifaHora(), espacio.isRequiereAprobacion(), espacio.isActivo());
    }

    private KanchaReservaResponse aReserva(KanchaReserva reserva) {
        KanchaEspacio espacio = espacioRepository.findById(reserva.getEspacioId()).orElse(null);
        Facultad facultad = facultadRepository.findByCodigo(reserva.getFacultadCodigo()).orElse(null);
        List<KanchaEventoResponse> eventos = reservaEventoRepository
                .findByReservaIdOrderByCreadoEnAsc(reserva.getId()).stream()
                .map(evento -> new KanchaEventoResponse(evento.getEstado(), evento.getDescripcion(),
                        nombre(evento.getActorId()), evento.getCreadoEn()))
                .toList();
        return new KanchaReservaResponse(reserva.getId(), reserva.getCodigo(), reserva.getEspacioId(),
                espacio == null ? null : espacio.getNombre(), reserva.getFacultadCodigo(),
                facultad == null ? reserva.getFacultadCodigo() : facultad.getNombre(),
                reserva.getUsuarioId(), nombre(reserva.getUsuarioId()),
                espacio == null ? null : espacio.getTipo(),
                espacio == null ? null : espacio.getUbicacion(),
                espacio == null ? null : espacio.getCapacidad(),
                espacio == null ? BigDecimal.ZERO : espacio.getTarifaHora(),
                espacio != null && espacio.isRequiereAprobacion(),
                reserva.getInicio(), reserva.getFin(), reserva.getMotivo(),
                reserva.getEstado(), reserva.getObservacion(), reserva.getTotal(), reserva.getCreadoEn(), eventos);
    }

    private KanchaIncidenciaResponse aIncidencia(KanchaIncidencia incidencia) {
        KanchaEspacio espacio = incidencia.getEspacioId() == null ? null
                : espacioRepository.findById(incidencia.getEspacioId()).orElse(null);
        KanchaCategoriaIncidencia categoria = categoriaRepository.findById(incidencia.getCategoriaId()).orElse(null);
        Facultad facultad = facultadRepository.findByCodigo(incidencia.getFacultadCodigo()).orElse(null);
        List<KanchaEventoResponse> eventos = incidenciaEventoRepository
                .findByIncidenciaIdOrderByCreadoEnAsc(incidencia.getId()).stream()
                .map(evento -> new KanchaEventoResponse(evento.getEstado(), evento.getDescripcion(),
                        nombre(evento.getActorId()), evento.getCreadoEn()))
                .toList();
        return new KanchaIncidenciaResponse(incidencia.getId(), incidencia.getCodigo(),
                incidencia.getUsuarioId(), incidencia.getEspacioId(),
                espacio == null ? null : espacio.getNombre(),
                incidencia.getFacultadCodigo(), facultad == null ? incidencia.getFacultadCodigo() : facultad.getNombre(),
                categoria == null ? null : categoria.getNombre(), categoria == null ? null : categoria.getIcono(),
                incidencia.getPrioridad(), incidencia.getDescripcion(), incidencia.getUbicacion(),
                incidencia.getEstado(), nombre(incidencia.getUsuarioId()), incidencia.getAsignadoA(),
                nombre(incidencia.getAsignadoA()), incidencia.getFotoNombre(), incidencia.getFoto() != null,
                incidencia.getFechaLimite(), incidencia.getObservacion(), incidencia.getCreadoEn(), eventos);
    }

    private KanchaCategoriaResponse aCategoria(KanchaCategoriaIncidencia categoria) {
        return new KanchaCategoriaResponse(categoria.getId(), categoria.getNombre(), categoria.getIcono(),
                categoria.isActivo(), categoria.getOrden());
    }

    private void eventoReserva(KanchaReserva reserva, String estado, String descripcion, Long actorId) {
        KanchaReservaEvento evento = new KanchaReservaEvento();
        evento.setReservaId(reserva.getId());
        evento.setEstado(estado);
        evento.setDescripcion(descripcion);
        evento.setActorId(actorId);
        reservaEventoRepository.save(evento);
    }

    private void eventoIncidencia(KanchaIncidencia incidencia, String estado, String descripcion, Long actorId) {
        KanchaIncidenciaEvento evento = new KanchaIncidenciaEvento();
        evento.setIncidenciaId(incidencia.getId());
        evento.setEstado(estado);
        evento.setDescripcion(descripcion);
        evento.setActorId(actorId);
        incidenciaEventoRepository.save(evento);
    }

    private void notificar(Long usuarioId, String tipo, String mensaje, String referenciaTipo, Long referenciaId) {
        notificacionService.registrarEvento(usuarioId, "KANCHA", tipo, mensaje, referenciaTipo, referenciaId);
    }

    private void notificarStaff(String facultad, String tipo, String mensaje, String referenciaTipo, Long referenciaId) {
        for (Long staffId : usuarioRepository.idsStaffFacultad(facultad)) {
            notificar(staffId, tipo, mensaje, referenciaTipo, referenciaId);
        }
    }

    private String nombre(Long usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        Usuario usuario = usuarioRepository.findById(usuarioId).orElse(null);
        if (usuario == null || usuario.getPersona() == null) {
            return null;
        }
        String nombre = ((usuario.getPersona().getNombres() == null ? "" : usuario.getPersona().getNombres())
                + " " + (usuario.getPersona().getApellidos() == null ? "" : usuario.getPersona().getApellidos())).trim();
        return nombre.isBlank() ? null : nombre;
    }

    private LocalDate fechaLimite(String prioridad) {
        int dias = "ALTA".equals(prioridad) ? 1 : "BAJA".equals(prioridad) ? 5 : 3;
        LocalDate fecha = LocalDate.now();
        int sumados = 0;
        while (sumados < dias) {
            fecha = fecha.plusDays(1);
            if (fecha.getDayOfWeek() != DayOfWeek.SATURDAY && fecha.getDayOfWeek() != DayOfWeek.SUNDAY) {
                sumados++;
            }
        }
        return fecha;
    }

    private String codigo(String prefijo, java.util.function.Predicate<String> existe) {
        for (int intento = 0; intento < 10; intento++) {
            String codigo = prefijo + "-" + LocalDate.now().getYear() + String.format("%05d", RANDOM.nextInt(100_000));
            if (!existe.test(codigo)) {
                return codigo;
            }
        }
        return prefijo + "-" + System.nanoTime();
    }

    private ApiException notFound(String mensaje) {
        return new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", mensaje);
    }

    private ApiException bad(String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", mensaje);
    }

    private ApiException conflicto(String mensaje) {
        return new ApiException(HttpStatus.CONFLICT, "CONFLICTO", mensaje);
    }

    private ApiException sinPermiso() {
        return new ApiException(HttpStatus.FORBIDDEN, "SIN_PERMISO", "No tienes acceso a este recurso");
    }
}

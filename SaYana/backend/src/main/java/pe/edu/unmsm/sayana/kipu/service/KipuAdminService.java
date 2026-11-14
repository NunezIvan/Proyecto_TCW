package pe.edu.unmsm.sayana.kipu.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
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
import pe.edu.unmsm.sayana.katu.domain.CategoriaKatu;
import pe.edu.unmsm.sayana.katu.domain.ServicioKatu;
import pe.edu.unmsm.sayana.katu.repository.CategoriaKatuRepository;
import pe.edu.unmsm.sayana.katu.repository.ServicioKatuRepository;
import pe.edu.unmsm.sayana.katu.repository.OrdenRepository;
import pe.edu.unmsm.sayana.katu.domain.Orden;
import pe.edu.unmsm.sayana.kipu.domain.KipuDependencia;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitud;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitudEvento;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramite;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramiteRuta;
import pe.edu.unmsm.sayana.kipu.domain.UsuarioDependencia;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramitePlantilla;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramiteRequisito;
import pe.edu.unmsm.sayana.kipu.dto.DependenciaAdminRequest;
import pe.edu.unmsm.sayana.kipu.dto.PagoAdminResponse;
import pe.edu.unmsm.sayana.kipu.dto.PersonalResponse;
import pe.edu.unmsm.sayana.kipu.dto.RutaPasoRequest;
import pe.edu.unmsm.sayana.kipu.dto.RutaPasoResponse;
import pe.edu.unmsm.sayana.kipu.dto.RutaRequest;
import pe.edu.unmsm.sayana.kipu.dto.PlantillaResponse;
import pe.edu.unmsm.sayana.kipu.dto.RequisitoAdminRequest;
import pe.edu.unmsm.sayana.kipu.dto.RequisitoResponse;
import pe.edu.unmsm.sayana.kipu.dto.TramiteAdminRequest;
import pe.edu.unmsm.sayana.kipu.dto.TramiteAdminResponse;
import pe.edu.unmsm.sayana.kipu.repository.KipuDependenciaRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudEventoRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramiteRutaRepository;
import pe.edu.unmsm.sayana.kipu.repository.UsuarioDependenciaRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramitePlantillaRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramiteRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramiteRequisitoRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;
import pe.edu.unmsm.sayana.shared.security.PermisoService;

@Service
@RequiredArgsConstructor
public class KipuAdminService {

    private final KipuTramiteRepository tramiteRepository;
    private final KipuTramiteRequisitoRepository requisitoRepository;
    private final KipuTramitePlantillaRepository plantillaRepository;
    private final KipuSolicitudRepository solicitudRepository;
    private final FacultadRepository facultadRepository;
    private final CategoriaKatuRepository categoriaRepository;
    private final ServicioKatuRepository servicioRepository;
    private final KipuDocumentoService documentoService;
    private final PermisoService permisoService;
    private final UsuarioRepository usuarioRepository;
    private final OrdenRepository ordenRepository;
    private final KipuSolicitudEventoRepository eventoRepository;
    private final NotificacionService notificacionService;
    private final KipuDependenciaRepository dependenciaRepository;
    private final UsuarioDependenciaRepository usuarioDependenciaRepository;
    private final KipuTramiteRutaRepository rutaRepository;

    @Transactional(readOnly = true)
    public List<TramiteAdminResponse> tramites(Long actorId) {
        List<String> visibles = permisoService.facultadesVisibles(actorId);
        return tramiteRepository.findAllByOrderByOrdenAsc().stream()
                .filter(tramite -> visibles.contains(tramite.getFacultadCodigo()))
                .map(this::aAdmin)
                .toList();
    }

    @Transactional
    public TramiteAdminResponse crear(Long actorId, TramiteAdminRequest request) {
        String facultad = facultad(request.facultadCodigo());
        validarEdicion(actorId, facultad);
        String codigo = codigo(request.codigo());
        if (tramiteRepository.existsByCodigo(codigo)) {
            throw conflicto("Ya existe un trámite con el código " + codigo);
        }
        KipuTramite tramite = new KipuTramite();
        aplicar(tramite, request, codigo, facultad);
        return aAdmin(tramiteRepository.save(tramite));
    }

    @Transactional
    public TramiteAdminResponse editar(Long actorId, Long id, TramiteAdminRequest request) {
        KipuTramite tramite = tramite(id);
        validarEdicion(actorId, tramite.getFacultadCodigo());
        String facultad = facultad(request.facultadCodigo());
        validarEdicion(actorId, facultad);
        String codigo = codigo(request.codigo());
        if (tramiteRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw conflicto("Ya existe un trámite con el código " + codigo);
        }
        aplicar(tramite, request, codigo, facultad);
        return aAdmin(tramiteRepository.save(tramite));
    }

    @Transactional
    public TramiteAdminResponse disponible(Long actorId, Long id, boolean disponible) {
        KipuTramite tramite = tramite(id);
        validarEdicion(actorId, tramite.getFacultadCodigo());
        tramite.setDisponible(disponible);
        return aAdmin(tramiteRepository.save(tramite));
    }

    @Transactional
    public void eliminar(Long actorId, Long id) {
        KipuTramite tramite = tramite(id);
        validarEdicion(actorId, tramite.getFacultadCodigo());
        if (solicitudRepository.countByTramiteId(id) > 0) {
            throw conflicto("El trámite tiene solicitudes asociadas");
        }
        plantillaRepository.deleteAll(plantillaRepository.findByTramiteIdOrderByOrdenAsc(id));
        requisitoRepository.deleteAll(requisitoRepository.findByTramiteIdOrderByOrdenAsc(id));
        tramiteRepository.delete(tramite);
    }

    @Transactional(readOnly = true)
    public List<RequisitoResponse> requisitos(Long actorId, Long tramiteId) {
        KipuTramite tramite = tramite(tramiteId);
        validarLectura(actorId, tramite.getFacultadCodigo());
        return requisitoRepository.findByTramiteIdOrderByOrdenAsc(tramiteId).stream()
                .map(requisito -> new RequisitoResponse(requisito.getId(), requisito.getNombre(),
                        requisito.getDescripcion(), requisito.isObligatorio(), requisito.isAdmiteArchivo(),
                        requisito.getCondicionPerfil(), requisito.getOrden()))
                .toList();
    }

    @Transactional
    public RequisitoResponse crearRequisito(Long actorId, Long tramiteId, RequisitoAdminRequest request) {
        KipuTramite tramite = tramite(tramiteId);
        validarEdicion(actorId, tramite.getFacultadCodigo());
        KipuTramiteRequisito requisito = new KipuTramiteRequisito();
        requisito.setTramiteId(tramiteId);
        aplicar(requisito, request);
        return aRequisito(requisitoRepository.save(requisito));
    }

    @Transactional
    public RequisitoResponse editarRequisito(Long actorId, Long tramiteId, Long requisitoId,
                                             RequisitoAdminRequest request) {
        KipuTramite tramite = tramite(tramiteId);
        validarEdicion(actorId, tramite.getFacultadCodigo());
        KipuTramiteRequisito requisito = requisitoRepository.findByIdAndTramiteId(requisitoId, tramiteId)
                .orElseThrow(() -> notFound("El requisito no existe"));
        aplicar(requisito, request);
        return aRequisito(requisitoRepository.save(requisito));
    }

    @Transactional
    public void eliminarRequisito(Long actorId, Long tramiteId, Long requisitoId) {
        KipuTramite tramite = tramite(tramiteId);
        validarEdicion(actorId, tramite.getFacultadCodigo());
        KipuTramiteRequisito requisito = requisitoRepository.findByIdAndTramiteId(requisitoId, tramiteId)
                .orElseThrow(() -> notFound("El requisito no existe"));
        requisitoRepository.delete(requisito);
    }

    @Transactional(readOnly = true)
    public List<PlantillaResponse> plantillas(Long actorId, Long tramiteId) {
        KipuTramite tramite = tramite(tramiteId);
        validarLectura(actorId, tramite.getFacultadCodigo());
        return plantillaRepository.findByTramiteIdOrderByOrdenAsc(tramiteId).stream()
                .map(this::aPlantilla)
                .toList();
    }

    @Transactional
    public PlantillaResponse subirPlantilla(Long actorId, Long tramiteId, MultipartFile archivo,
                                            String nombre, String descripcion) {
        KipuTramite tramite = tramite(tramiteId);
        validarEdicion(actorId, tramite.getFacultadCodigo());
        KipuDocumentoService.Guardado guardado = documentoService.guardar(archivo, "plantillas/" + tramiteId);
        KipuTramitePlantilla plantilla = new KipuTramitePlantilla();
        plantilla.setTramiteId(tramiteId);
        plantilla.setNombre(nombre == null || nombre.isBlank() ? guardado.nombreOriginal() : nombre.trim());
        plantilla.setDescripcion(descripcion);
        plantilla.setArchivo(guardado.ruta());
        plantilla.setArchivoNombre(guardado.nombreOriginal());
        plantilla.setOrden(plantillaRepository.findByTramiteIdOrderByOrdenAsc(tramiteId).size() + 1);
        return aPlantilla(plantillaRepository.save(plantilla));
    }

    @Transactional
    public void eliminarPlantilla(Long actorId, Long tramiteId, Long plantillaId) {
        KipuTramite tramite = tramite(tramiteId);
        validarEdicion(actorId, tramite.getFacultadCodigo());
        KipuTramitePlantilla plantilla = plantillaRepository.findByIdAndTramiteId(plantillaId, tramiteId)
                .orElseThrow(() -> notFound("La plantilla no existe"));
        plantillaRepository.delete(plantilla);
    }

    private void aplicar(KipuTramite tramite, TramiteAdminRequest request, String codigo, String facultad) {
        if (!categoriaRepository.existsById(request.categoriaId())) {
            throw bad("La categoría no existe");
        }
        if (request.katuServicioId() != null && !servicioRepository.existsById(request.katuServicioId())) {
            throw bad("El servicio Katu no existe");
        }
        String tipo = request.tipo().trim().toUpperCase(Locale.ROOT);
        if (!tipo.equals("TUPA") && !tipo.equals("NO_TUPA")) {
            throw bad("El tipo debe ser TUPA o NO_TUPA");
        }
        tramite.setCodigo(codigo);
        tramite.setNombre(request.nombre().trim());
        tramite.setDescripcion(limpiar(request.descripcion()));
        tramite.setCategoriaId(request.categoriaId());
        tramite.setFacultadCodigo(facultad);
        tramite.setTipo(tipo);
        tramite.setKatuServicioId(request.katuServicioId());
        tramite.setDisponible(request.disponible() == null || request.disponible());
        tramite.setCronogramaInicio(request.cronogramaInicio());
        tramite.setCronogramaFin(request.cronogramaFin());
        tramite.setOrden(request.orden() == null ? 0 : request.orden());
        tramite.setRequiereDocumentoResultado(Boolean.TRUE.equals(request.requiereDocumentoResultado()));
        tramite.setNombreDocumentoResultado(limpiar(request.nombreDocumentoResultado()));
        if (!tramite.isRequiereDocumentoResultado()) {
            tramite.setNombreDocumentoResultado(null);
        }
    }

    private void aplicar(KipuTramiteRequisito requisito, RequisitoAdminRequest request) {
        requisito.setNombre(request.nombre().trim());
        requisito.setDescripcion(limpiar(request.descripcion()));
        requisito.setObligatorio(request.obligatorio() == null || request.obligatorio());
        requisito.setAdmiteArchivo(request.admiteArchivo() == null || request.admiteArchivo());
        requisito.setCondicionPerfil(request.condicionPerfil() == null || request.condicionPerfil().isBlank()
                ? null : request.condicionPerfil().trim().toUpperCase(Locale.ROOT));
        requisito.setOrden(request.orden() == null ? 0 : request.orden());
    }

    private TramiteAdminResponse aAdmin(KipuTramite tramite) {
        CategoriaKatu categoria = categoriaRepository.findById(tramite.getCategoriaId()).orElse(null);
        Facultad facultad = facultadRepository.findByCodigo(tramite.getFacultadCodigo()).orElse(null);
        ServicioKatu servicio = tramite.getKatuServicioId() == null ? null
                : servicioRepository.findById(tramite.getKatuServicioId()).orElse(null);
        return new TramiteAdminResponse(
                tramite.getId(), tramite.getCodigo(), tramite.getNombre(), tramite.getDescripcion(),
                tramite.getCategoriaId(), categoria == null ? null : categoria.getNombre(),
                tramite.getFacultadCodigo(), facultad == null ? tramite.getFacultadCodigo() : facultad.getNombre(),
                tramite.getTipo(), tramite.getKatuServicioId(), servicio == null ? null : servicio.getNombre(),
                tramite.isDisponible(), tramite.getCronogramaInicio(), tramite.getCronogramaFin(), tramite.getOrden(),
                tramite.isRequiereDocumentoResultado(), tramite.getNombreDocumentoResultado(),
                requisitoRepository.findByTramiteIdOrderByOrdenAsc(tramite.getId()).size(),
                plantillaRepository.findByTramiteIdOrderByOrdenAsc(tramite.getId()).size());
    }

    private RequisitoResponse aRequisito(KipuTramiteRequisito requisito) {
        return new RequisitoResponse(requisito.getId(), requisito.getNombre(), requisito.getDescripcion(),
                requisito.isObligatorio(), requisito.isAdmiteArchivo(), requisito.getCondicionPerfil(),
                requisito.getOrden());
    }

    private PlantillaResponse aPlantilla(KipuTramitePlantilla plantilla) {
        return new PlantillaResponse(plantilla.getId(), plantilla.getNombre(), plantilla.getDescripcion(),
                plantilla.getArchivoNombre(),
                "/api/kipu/tramites/" + plantilla.getTramiteId() + "/plantillas/" + plantilla.getId() + "/archivo");
    }

    private void validarLectura(Long actorId, String facultad) {
        if (!permisoService.facultadesVisibles(actorId).contains(facultad)) {
            throw sinPermiso();
        }
    }

    private void validarEdicion(Long actorId, String facultad) {
        if (!permisoService.puedeEditarKipu(actorId, facultad)) {
            throw sinPermiso();
        }
    }

    private KipuTramite tramite(Long id) {
        return tramiteRepository.findById(id)
                .orElseThrow(() -> notFound("El trámite no existe"));
    }

    private String facultad(String codigo) {
        return facultadRepository.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT))
                .map(Facultad::getCodigo)
                .orElseThrow(() -> bad("La facultad no existe"));
    }

    private String codigo(String valor) {
        return valor.trim().toUpperCase(Locale.ROOT);
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private ApiException bad(String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", mensaje);
    }

    private ApiException conflicto(String mensaje) {
        return new ApiException(HttpStatus.CONFLICT, "CONFLICTO", mensaje);
    }

    private ApiException notFound(String mensaje) {
        return new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", mensaje);
    }

    private ApiException sinPermiso() {
        return new ApiException(HttpStatus.FORBIDDEN, "SIN_PERMISO",
                "No puedes gestionar trámites de esa facultad");
    }

    @Transactional(readOnly = true)
    public List<PagoAdminResponse> pagos(Long actorId) {
        List<String> visibles = permisoService.facultadesVisibles(actorId);
        return solicitudRepository.findAll().stream()
                .filter(solicitud -> solicitud.getOrdenId() != null && visibles.contains(solicitud.getFacultadCodigo()))
                .map(this::aPago)
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    @Transactional
    public PagoAdminResponse reembolsar(Long actorId, Long solicitudId, String nota) {
        KipuSolicitud solicitud = solicitudRepository.findById(solicitudId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SOLICITUD_NO_ENCONTRADA",
                        "La solicitud no existe"));
        if (!permisoService.puedeEditarKipu(actorId, solicitud.getFacultadCodigo())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "SIN_PERMISO",
                    "Solo un administrador puede registrar reembolsos");
        }
        Orden orden = solicitud.getOrdenId() == null ? null
                : ordenRepository.findById(solicitud.getOrdenId()).orElse(null);
        if (orden == null || (!"REEMBOLSO_PENDIENTE".equals(orden.getEstado())
                && !"REEMBOLSO_PENDIENTE".equals(solicitud.getPagoEstado()))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "SIN_REEMBOLSO",
                    "La solicitud no tiene un reembolso pendiente");
        }
        orden.setEstado("REEMBOLSADA");
        orden.setReembolsadoEn(LocalDateTime.now());
        orden.setReembolsadoPor(actorId);
        orden.setNotaReembolso(nota == null || nota.isBlank() ? null : nota.trim());
        ordenRepository.save(orden);
        solicitud.setPagoEstado("REEMBOLSADO");
        solicitudRepository.save(solicitud);

        KipuSolicitudEvento evento = new KipuSolicitudEvento();
        evento.setSolicitudId(solicitud.getId());
        evento.setEstado("REEMBOLSO");
        evento.setDescripcion("Reembolso registrado: " + orden.getCodigo());
        evento.setActorId(actorId);
        eventoRepository.save(evento);
        notificacionService.registrarEvento(solicitud.getUsuarioId(), "KIPU", "REEMBOLSO",
                "El reembolso de la tasa de tu solicitud " + solicitud.getCodigo() + " fue registrado.",
                "SOLICITUD", solicitud.getId());
        return aPago(solicitud);
    }

    private PagoAdminResponse aPago(KipuSolicitud solicitud) {
        Orden orden = solicitud.getOrdenId() == null ? null
                : ordenRepository.findById(solicitud.getOrdenId()).orElse(null);
        if (orden == null) {
            return null;
        }
        Usuario usuario = usuarioRepository.findById(solicitud.getUsuarioId()).orElse(null);
        KipuTramite tramite = tramiteRepository.findById(solicitud.getTramiteId()).orElse(null);
        Facultad facultad = facultadRepository.findByCodigo(solicitud.getFacultadCodigo()).orElse(null);
        return new PagoAdminResponse(
                solicitud.getId(), solicitud.getCodigo(), nombre(usuario),
                tramite == null ? null : tramite.getNombre(),
                solicitud.getFacultadCodigo(), facultad == null ? null : facultad.getNombre(),
                solicitud.getPagoEstado(), orden.getEstado(),
                orden.getTotal() == null ? BigDecimal.ZERO : orden.getTotal(),
                orden.getPagadoEn(), orden.getVigenteHasta(), orden.getUsadoEn(),
                orden.getReembolsadoEn(), orden.getNotaReembolso());
    }

    private String nombre(Usuario usuario) {
        if (usuario == null || usuario.getPersona() == null) {
            return "Solicitante";
        }
        Persona persona = usuario.getPersona();
        String nombre = ((persona.getNombres() == null ? "" : persona.getNombres()) + " "
                + (persona.getApellidos() == null ? "" : persona.getApellidos())).trim();
        return nombre.isBlank() ? "Solicitante" : nombre;
    }

    @Transactional(readOnly = true)
    public List<DependenciaAdminRequest> dependenciasAdmin(Long actorId) {
        List<String> visibles = permisoService.facultadesVisibles(actorId);
        return dependenciaRepository.findAll().stream()
                .filter(item -> visibles.contains(item.getFacultadCodigo()))
                .sorted((a, b) -> a.getFacultadCodigo().equals(b.getFacultadCodigo())
                        ? a.getOrden().compareTo(b.getOrden())
                        : a.getFacultadCodigo().compareTo(b.getFacultadCodigo()))
                .map(item -> new DependenciaAdminRequest(item.getId(), item.getFacultadCodigo(), item.getCodigo(),
                        item.getNombre(), item.getOrden(), item.isActivo()))
                .toList();
    }

    @Transactional
    public DependenciaAdminRequest crearDependencia(Long actorId, DependenciaAdminRequest request) {
        String facultad = facultad(request.facultadCodigo());
        validarEdicion(actorId, facultad);
        if (dependenciaRepository.findByFacultadCodigoAndCodigo(facultad, request.codigo()).isPresent()) {
            throw conflicto("Ya existe una unidad con ese código en la facultad");
        }
        KipuDependencia dependencia = new KipuDependencia();
        dependencia.setFacultadCodigo(facultad);
        dependencia.setCodigo(request.codigo().trim().toUpperCase(Locale.ROOT));
        dependencia.setNombre(request.nombre().trim());
        dependencia.setOrden(request.orden() == null ? 0 : request.orden());
        dependencia.setActivo(request.activo() == null || request.activo());
        dependenciaRepository.save(dependencia);
        return new DependenciaAdminRequest(dependencia.getId(), dependencia.getFacultadCodigo(),
                dependencia.getCodigo(), dependencia.getNombre(), dependencia.getOrden(), dependencia.isActivo());
    }

    @Transactional
    public DependenciaAdminRequest editarDependencia(Long actorId, Long id, DependenciaAdminRequest request) {
        KipuDependencia dependencia = dependenciaRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DEPENDENCIA_NO_ENCONTRADA",
                        "La unidad no existe"));
        validarEdicion(actorId, dependencia.getFacultadCodigo());
        if (!dependencia.getFacultadCodigo().equals(request.facultadCodigo())) {
            throw bad("No se puede cambiar la facultad de la unidad");
        }
        dependencia.setNombre(request.nombre().trim());
        dependencia.setOrden(request.orden() == null ? dependencia.getOrden() : request.orden());
        dependencia.setActivo(request.activo() == null || request.activo());
        dependenciaRepository.save(dependencia);
        return new DependenciaAdminRequest(dependencia.getId(), dependencia.getFacultadCodigo(),
                dependencia.getCodigo(), dependencia.getNombre(), dependencia.getOrden(), dependencia.isActivo());
    }

    @Transactional(readOnly = true)
    public List<PersonalResponse> personal(Long actorId, Long dependenciaId) {
        KipuDependencia dependencia = dependenciaRepository.findById(dependenciaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DEPENDENCIA_NO_ENCONTRADA",
                        "La unidad no existe"));
        if (!permisoService.facultadesVisibles(actorId).contains(dependencia.getFacultadCodigo())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "SIN_PERMISO", "No tienes acceso a esta unidad");
        }
        List<Long> staff = usuarioRepository.idsStaffFacultad(dependencia.getFacultadCodigo());
        List<Long> asignados = usuarioDependenciaRepository.findByDependenciaId(dependenciaId).stream()
                .map(UsuarioDependencia::getUsuarioId).toList();
        return staff.stream()
                .map(usuarioRepository::findById)
                .flatMap(java.util.Optional::stream)
                .map(usuario -> new PersonalResponse(usuario.getId(), nombre(usuario),
                        usuario.getCorreo(), asignados.contains(usuario.getId())))
                .toList();
    }

    @Transactional
    public void guardarPersonal(Long actorId, Long dependenciaId, List<Long> usuarios) {
        KipuDependencia dependencia = dependenciaRepository.findById(dependenciaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DEPENDENCIA_NO_ENCONTRADA",
                        "La unidad no existe"));
        validarEdicion(actorId, dependencia.getFacultadCodigo());
        List<Long> staff = usuarioRepository.idsStaffFacultad(dependencia.getFacultadCodigo());
        for (Long usuarioId : usuarios == null ? List.<Long>of() : usuarios) {
            if (!staff.contains(usuarioId)) {
                throw bad("El usuario no pertenece al personal de la facultad");
            }
        }
        usuarioDependenciaRepository.deleteByDependenciaId(dependenciaId);
        for (Long usuarioId : usuarios == null ? List.<Long>of() : usuarios) {
            UsuarioDependencia asignacion = new UsuarioDependencia();
            asignacion.setUsuarioId(usuarioId);
            asignacion.setDependenciaId(dependenciaId);
            usuarioDependenciaRepository.save(asignacion);
        }
    }

    @Transactional(readOnly = true)
    public List<RutaPasoResponse> ruta(Long actorId, Long tramiteId) {
        KipuTramite tramite = tramite(tramiteId);
        if (!permisoService.facultadesVisibles(actorId).contains(tramite.getFacultadCodigo())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "SIN_PERMISO", "No tienes acceso a este trámite");
        }
        return rutaRepository.findByTramiteIdOrderByOrdenAsc(tramiteId).stream()
                .map(paso -> {
                    KipuDependencia dependencia = dependenciaRepository.findById(paso.getDependenciaId())
                            .orElse(null);
                    return new RutaPasoResponse(paso.getDependenciaId(),
                            dependencia == null ? null : dependencia.getCodigo(),
                            dependencia == null ? null : dependencia.getNombre(),
                            paso.getOrden(), paso.getPlazoDias());
                })
                .toList();
    }

    @Transactional
    public List<RutaPasoResponse> guardarRuta(Long actorId, Long tramiteId, RutaRequest request) {
        KipuTramite tramite = tramite(tramiteId);
        validarEdicion(actorId, tramite.getFacultadCodigo());
        if (request.pasos() == null || request.pasos().isEmpty()) {
            throw bad("La ruta debe tener al menos un paso");
        }
        boolean enCurso = !solicitudRepository.findByTramiteIdAndEstadoIn(tramiteId,
                List.of("REGISTRADO", "EN_REVISION", "CORREGIDO", "DERIVADO")).isEmpty();
        if (enCurso) {
            throw conflicto("No se puede cambiar la ruta de un trámite con expedientes en curso");
        }
        for (RutaPasoRequest paso : request.pasos()) {
            KipuDependencia dependencia = dependenciaRepository.findById(paso.dependenciaId())
                    .orElseThrow(() -> bad("Una unidad de la ruta no existe"));
            if (!dependencia.getFacultadCodigo().equals(tramite.getFacultadCodigo())) {
                throw bad("Las unidades de la ruta deben pertenecer a la facultad del trámite");
            }
        }
        rutaRepository.deleteByTramiteId(tramiteId);
        int orden = 1;
        for (RutaPasoRequest paso : request.pasos()) {
            KipuTramiteRuta fila = new KipuTramiteRuta();
            fila.setTramiteId(tramiteId);
            fila.setDependenciaId(paso.dependenciaId());
            fila.setOrden(orden++);
            fila.setPlazoDias(paso.plazoDias() == null ? 3 : Math.max(1, paso.plazoDias()));
            rutaRepository.save(fila);
        }
        return ruta(actorId, tramiteId);
    }
}

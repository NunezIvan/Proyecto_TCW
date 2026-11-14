package pe.edu.unmsm.sayana.kipu.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.domain.Facultad;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.repository.FacultadRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.katu.domain.CategoriaKatu;
import pe.edu.unmsm.sayana.katu.dto.CategoriaResponse;
import pe.edu.unmsm.sayana.katu.repository.CategoriaKatuRepository;
import pe.edu.unmsm.sayana.katu.repository.ServicioKatuRepository;
import pe.edu.unmsm.sayana.katu.service.KatuCatalogoService;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramite;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramitePlantilla;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramiteRequisito;
import pe.edu.unmsm.sayana.kipu.dto.PlantillaPublicaResponse;
import pe.edu.unmsm.sayana.kipu.dto.PlantillaResponse;
import pe.edu.unmsm.sayana.kipu.dto.TramitePublicoResponse;
import pe.edu.unmsm.sayana.kipu.dto.RequisitoResponse;
import pe.edu.unmsm.sayana.kipu.dto.SolicitudResumenResponse;
import pe.edu.unmsm.sayana.kipu.dto.TramiteDetalleResponse;
import pe.edu.unmsm.sayana.kipu.dto.TramiteResponse;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramitePlantillaRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramiteRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramiteRequisitoRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;
import pe.edu.unmsm.sayana.shared.security.PermisoService;

@Service
@RequiredArgsConstructor
public class KipuCatalogoService {

    private final KipuTramiteRepository tramiteRepository;
    private final KipuTramiteRequisitoRepository requisitoRepository;
    private final KipuTramitePlantillaRepository plantillaRepository;
    private final KipuSolicitudRepository solicitudRepository;
    private final FacultadRepository facultadRepository;
    private final CategoriaKatuRepository categoriaRepository;
    private final ServicioKatuRepository servicioRepository;
    private final UsuarioRepository usuarioRepository;
    private final KatuCatalogoService katuCatalogoService;
    private final KipuDocumentoService documentoService;
    private final PermisoService permisoService;

    @Transactional(readOnly = true)
    public List<CategoriaResponse> categorias(Long usuarioId, String facultadSolicitada) {
        String facultad = permisoService.facultadEfectiva(usuarioId, facultadSolicitada);
        List<KipuTramite> visibles = tramitesVisibles(usuarioId, facultad);
        List<Long> ids = visibles.stream()
                .map(KipuTramite::getCategoriaId)
                .distinct()
                .toList();
        return categoriaRepository.findAllByOrderByOrdenAsc().stream()
                .filter(categoria -> ids.contains(categoria.getId()))
                .map(categoria -> new CategoriaResponse(categoria.getId(), categoria.getSlug(),
                        categoria.getNombre(), categoria.getIcono(), categoria.getOrden()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TramiteResponse> tramites(Long usuarioId, String q, String categoria, String tipo,
                                          String facultadSolicitada) {
        String facultad = permisoService.facultadEfectiva(usuarioId, facultadSolicitada);
        List<KipuTramite> visibles = tramitesVisibles(usuarioId, facultad);
        Usuario usuario = usuario(usuarioId);
        Map<Long, CategoriaKatu> categorias = categoriaRepository.findAll().stream()
                .collect(Collectors.toMap(CategoriaKatu::getId, Function.identity()));
        Map<String, Facultad> facultades = facultadRepository.findAll().stream()
                .collect(Collectors.toMap(Facultad::getCodigo, Function.identity()));
        String texto = q == null ? null : q.trim().toLowerCase(Locale.ROOT);
        return visibles.stream()
                .filter(tramite -> texto == null || texto.isBlank() || coincide(tramite, texto))
                .filter(tramite -> categoria == null || categoria.isBlank()
                        || categoria.equalsIgnoreCase(slug(categorias.get(tramite.getCategoriaId()))))
                .filter(tramite -> tipo == null || tipo.isBlank() || tipo.equalsIgnoreCase(tramite.getTipo()))
                .map(tramite -> aResumen(tramite, usuario, facultad, categorias, facultades))
                .toList();
    }

    @Transactional(readOnly = true)
    public TramiteDetalleResponse detalle(Long usuarioId, Long tramiteId, String facultadSolicitada) {
        KipuTramite tramite = tramiteRepository.findById(tramiteId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "TRAMITE_NO_ENCONTRADO",
                        "El trámite no existe"));
        String facultad = permisoService.facultadEfectiva(usuarioId, facultadSolicitada);
        Usuario usuario = usuario(usuarioId);
        CategoriaKatu categoria = categoriaRepository.findById(tramite.getCategoriaId()).orElse(null);
        Facultad facultadEntidad = facultadRepository.findByCodigo(tramite.getFacultadCodigo()).orElse(null);
        BigDecimal precio = precio(tramite, usuario, facultad);
        List<RequisitoResponse> requisitos = requisitoRepository
                .findByTramiteIdOrderByOrdenAsc(tramite.getId()).stream()
                .map(this::aRequisito)
                .toList();
        List<PlantillaResponse> plantillas = plantillaRepository
                .findByTramiteIdOrderByOrdenAsc(tramite.getId()).stream()
                .map(this::aPlantilla)
                .toList();
        List<SolicitudResumenResponse> misSolicitudes = solicitudRepository
                .findByUsuarioIdAndTramiteIdOrderByCreadoEnDesc(usuarioId, tramite.getId()).stream()
                .map(solicitud -> new SolicitudResumenResponse(solicitud.getId(), solicitud.getCodigo(),
                        solicitud.getAsunto(), tramite.getNombre(), solicitud.getFacultadCodigo(),
                        facultadEntidad == null ? solicitud.getFacultadCodigo() : facultadEntidad.getNombre(),
                        solicitud.getEstado(), solicitud.getPagoEstado(), solicitud.getCreadoEn(), 0, 0, 0, null, null, null, null, null, false))
                .toList();
        return new TramiteDetalleResponse(
                tramite.getId(), tramite.getCodigo(), tramite.getNombre(), tramite.getDescripcion(),
                categoria == null ? null : categoria.getSlug(),
                categoria == null ? null : categoria.getNombre(),
                tramite.getFacultadCodigo(),
                facultadEntidad == null ? tramite.getFacultadCodigo() : facultadEntidad.getNombre(),
                tramite.getTipo(), tramite.getKatuServicioId() != null, tramite.getKatuServicioId(), precio,
                disponible(tramite), tramite.getCronogramaInicio(), tramite.getCronogramaFin(),
                requisitos, plantillas, misSolicitudes);
    }

    @Transactional(readOnly = true)
    public ArchivoPlantilla plantillaArchivo(Long tramiteId, Long plantillaId) {
        KipuTramitePlantilla plantilla = plantillaRepository.findByIdAndTramiteId(plantillaId, tramiteId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PLANTILLA_NO_ENCONTRADA",
                        "La plantilla no existe"));
        return new ArchivoPlantilla(documentoService.leer(plantilla.getArchivo()), plantilla.getArchivoNombre());
    }

    public record ArchivoPlantilla(byte[] contenido, String nombre) {
    }

    private TramiteResponse aResumen(KipuTramite tramite, Usuario usuario, String facultad,
                                     Map<Long, CategoriaKatu> categorias, Map<String, Facultad> facultades) {
        CategoriaKatu categoria = categorias.get(tramite.getCategoriaId());
        Facultad facultadEntidad = facultades.get(tramite.getFacultadCodigo());
        return new TramiteResponse(
                tramite.getId(), tramite.getCodigo(), tramite.getNombre(), tramite.getDescripcion(),
                categoria == null ? null : categoria.getSlug(),
                categoria == null ? null : categoria.getNombre(),
                tramite.getFacultadCodigo(),
                facultadEntidad == null ? tramite.getFacultadCodigo() : facultadEntidad.getNombre(),
                tramite.getTipo(), tramite.getKatuServicioId() != null, tramite.getKatuServicioId(),
                precio(tramite, usuario, facultad), disponible(tramite),
                tramite.getCronogramaInicio(), tramite.getCronogramaFin());
    }

    public BigDecimal precio(KipuTramite tramite, Usuario usuario, String facultad) {
        if (tramite.getKatuServicioId() == null) {
            return null;
        }
        return servicioRepository.findById(tramite.getKatuServicioId())
                .map(servicio -> katuCatalogoService.precio(servicio, usuario, facultad))
                .orElse(null);
    }

    public boolean disponible(KipuTramite tramite) {
        if (!tramite.isDisponible()) {
            return false;
        }
        LocalDate hoy = LocalDate.now();
        if (tramite.getCronogramaInicio() != null && hoy.isBefore(tramite.getCronogramaInicio())) {
            return false;
        }
        return tramite.getCronogramaFin() == null || !hoy.isAfter(tramite.getCronogramaFin());
    }

    private boolean coincide(KipuTramite tramite, String texto) {
        return contiene(tramite.getNombre(), texto) || contiene(tramite.getCodigo(), texto)
                || contiene(tramite.getDescripcion(), texto);
    }

    private boolean contiene(String valor, String texto) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(texto);
    }

    private String slug(CategoriaKatu categoria) {
        return categoria == null ? null : categoria.getSlug();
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

    private List<KipuTramite> tramitesVisibles(Long usuarioId, String facultad) {
        if (facultad != null) {
            return tramiteRepository.findByFacultadCodigoOrderByOrdenAsc(facultad);
        }
        // "Todas": el ADMIN global ve el catálogo completo; el resto, vacío.
        return permisoService.esAdminGlobal(usuarioId)
                ? tramiteRepository.findAllByOrderByOrdenAsc()
                : List.of();
    }

    private Usuario usuario(Long usuarioId) {
        return usuarioId == null ? null : usuarioRepository.findById(usuarioId).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<TramitePublicoResponse> publicos(String facultad, String q) {
        Map<Long, CategoriaKatu> categorias = categoriaRepository.findAll().stream()
                .collect(Collectors.toMap(CategoriaKatu::getId, Function.identity()));
        Map<String, Facultad> facultades = facultadRepository.findAll().stream()
                .collect(Collectors.toMap(Facultad::getCodigo, Function.identity()));
        String texto = q == null ? null : q.trim().toLowerCase(Locale.ROOT);
        return tramiteRepository.findAllByOrderByOrdenAsc().stream()
                .filter(this::disponible)
                .filter(tramite -> facultad == null || facultad.isBlank()
                        || facultad.equalsIgnoreCase(tramite.getFacultadCodigo()))
                .filter(tramite -> texto == null || texto.isBlank()
                        || coincide(tramite, texto))
                .map(tramite -> aPublico(tramite, categorias, facultades))
                .toList();
    }

    @Transactional(readOnly = true)
    public TramitePublicoResponse publico(Long id) {
        KipuTramite tramite = tramiteRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "TRAMITE_NO_ENCONTRADO",
                        "El trámite no existe"));
        if (!disponible(tramite)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "TRAMITE_NO_DISPONIBLE",
                    "El trámite no está disponible");
        }
        Map<Long, CategoriaKatu> categorias = categoriaRepository.findAll().stream()
                .collect(Collectors.toMap(CategoriaKatu::getId, Function.identity()));
        Map<String, Facultad> facultades = facultadRepository.findAll().stream()
                .collect(Collectors.toMap(Facultad::getCodigo, Function.identity()));
        return aPublico(tramite, categorias, facultades);
    }

    @Transactional(readOnly = true)
    public ArchivoPlantilla plantillaPublica(Long tramiteId, Long plantillaId) {
        KipuTramitePlantilla plantilla = plantillaRepository.findById(plantillaId)
                .filter(item -> item.getTramiteId().equals(tramiteId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PLANTILLA_NO_ENCONTRADA",
                        "La plantilla no existe"));
        return new ArchivoPlantilla(documentoService.leer(plantilla.getArchivo()),
                plantilla.getArchivoNombre());
    }

    private TramitePublicoResponse aPublico(KipuTramite tramite, Map<Long, CategoriaKatu> categorias,
                                            Map<String, Facultad> facultades) {
        CategoriaKatu categoria = categorias.get(tramite.getCategoriaId());
        Facultad facultad = facultades.get(tramite.getFacultadCodigo());
        List<RequisitoResponse> requisitos = requisitoRepository
                .findByTramiteIdOrderByOrdenAsc(tramite.getId()).stream()
                .map(this::aRequisito)
                .toList();
        List<PlantillaPublicaResponse> plantillas = plantillaRepository
                .findByTramiteIdOrderByOrdenAsc(tramite.getId()).stream()
                .map(plantilla -> new PlantillaPublicaResponse(plantilla.getId(), plantilla.getNombre(),
                        plantilla.getDescripcion(), plantilla.getArchivoNombre(),
                        "/api/kipu/publico/tramites/" + tramite.getId() + "/plantillas/" + plantilla.getId()
                                + "/archivo"))
                .toList();
        return new TramitePublicoResponse(tramite.getId(), tramite.getCodigo(), tramite.getNombre(),
                tramite.getDescripcion(),
                categoria == null ? null : categoria.getNombre(),
                tramite.getFacultadCodigo(),
                facultad == null ? tramite.getFacultadCodigo() : facultad.getNombre(),
                tramite.getTipo(), tramite.getCronogramaInicio(), tramite.getCronogramaFin(),
                requisitos, plantillas);
    }
}

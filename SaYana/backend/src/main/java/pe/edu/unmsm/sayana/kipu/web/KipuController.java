package pe.edu.unmsm.sayana.kipu.web;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.unmsm.sayana.katu.dto.CategoriaResponse;
import pe.edu.unmsm.sayana.kipu.dto.CorreccionRequest;
import pe.edu.unmsm.sayana.kipu.dto.CrearSolicitudRequest;
import pe.edu.unmsm.sayana.kipu.dto.AsignarRequest;
import pe.edu.unmsm.sayana.kipu.dto.DependenciaResponse;
import pe.edu.unmsm.sayana.kipu.dto.DerivarRequest;
import pe.edu.unmsm.sayana.kipu.dto.DevolverRequest;
import pe.edu.unmsm.sayana.kipu.dto.DocumentoVerificacionResponse;
import pe.edu.unmsm.sayana.kipu.dto.MovimientoResponse;
import pe.edu.unmsm.sayana.kipu.dto.NotaRequest;
import pe.edu.unmsm.sayana.kipu.dto.NotaResponse;
import pe.edu.unmsm.sayana.kipu.dto.PagoSolicitudResponse;
import pe.edu.unmsm.sayana.kipu.dto.RevisionRequisitoRequest;
import pe.edu.unmsm.sayana.kipu.dto.RevisionRequest;
import pe.edu.unmsm.sayana.kipu.dto.SolicitudDetalleResponse;
import pe.edu.unmsm.sayana.kipu.dto.SolicitudResumenResponse;
import pe.edu.unmsm.sayana.kipu.dto.TramiteDetalleResponse;
import pe.edu.unmsm.sayana.kipu.dto.TramiteResponse;
import pe.edu.unmsm.sayana.kipu.service.KipuCatalogoService;
import pe.edu.unmsm.sayana.kipu.service.KipuDocumentoEmitidoService;
import pe.edu.unmsm.sayana.kipu.service.SolicitudKipuService;

@RestController
@RequestMapping("/api/kipu")
@RequiredArgsConstructor
public class KipuController {

    private final KipuCatalogoService catalogoService;
    private final SolicitudKipuService solicitudService;

    @GetMapping("/categorias")
    public List<CategoriaResponse> categorias(@RequestParam(required = false) String facultad,
                                              Authentication authentication) {
        return catalogoService.categorias(usuarioId(authentication), facultad);
    }

    @GetMapping("/tramites")
    public List<TramiteResponse> tramites(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String facultad,
            Authentication authentication) {
        return catalogoService.tramites(usuarioId(authentication), q, categoria, tipo, facultad);
    }

    @GetMapping("/tramites/{id}")
    public TramiteDetalleResponse tramite(@PathVariable Long id,
                                          @RequestParam(required = false) String facultad,
                                          Authentication authentication) {
        return catalogoService.detalle(usuarioId(authentication), id, facultad);
    }

    @GetMapping("/tramites/{id}/plantillas/{plantillaId}/archivo")
    public ResponseEntity<byte[]> plantilla(@PathVariable Long id, @PathVariable Long plantillaId) {
        KipuCatalogoService.ArchivoPlantilla archivo = catalogoService.plantillaArchivo(id, plantillaId);
        return descarga(archivo.contenido(), archivo.nombre());
    }

    @PostMapping("/solicitudes")
    @PreAuthorize("@permisos.puedeSolicitarKipu(authentication)")
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudDetalleResponse crear(@Valid @RequestBody CrearSolicitudRequest request,
                                          Authentication authentication) {
        return solicitudService.crear(usuarioId(authentication), request);
    }

    @GetMapping("/solicitudes")
    public List<SolicitudResumenResponse> listar(Authentication authentication) {
        return solicitudService.listar(usuarioId(authentication));
    }

    @GetMapping("/solicitudes/{id}")
    public SolicitudDetalleResponse solicitud(@PathVariable Long id, Authentication authentication) {
        return solicitudService.detalle(usuarioId(authentication), id);
    }

    @PostMapping(value = "/solicitudes/{id}/requisitos/{requisitoId}/archivo",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public SolicitudDetalleResponse subir(@PathVariable Long id, @PathVariable Long requisitoId,
                                          @RequestParam("archivo") MultipartFile archivo,
                                          Authentication authentication) {
        return solicitudService.subirRequisito(usuarioId(authentication), id, requisitoId, archivo);
    }

    @PostMapping("/solicitudes/{id}/corregir")
    public SolicitudDetalleResponse corregir(@PathVariable Long id,
                                             @RequestBody(required = false) CorreccionRequest request,
                                             Authentication authentication) {
        return solicitudService.corregir(usuarioId(authentication), id, request);
    }

    @PatchMapping("/solicitudes/{id}/estado")
    @PreAuthorize("@permisos.puedeAtenderKipu(authentication)")
    public SolicitudDetalleResponse revisar(@PathVariable Long id,
                                            @Valid @RequestBody RevisionRequest request,
                                            Authentication authentication) {
        return solicitudService.revisar(usuarioId(authentication), id, request);
    }

    @GetMapping("/verificar/{codigo}")
    public DocumentoVerificacionResponse verificar(@PathVariable String codigo) {
        return solicitudService.verificarDocumento(codigo);
    }

    @GetMapping("/solicitudes/{id}/documentos/{documentoId}/archivo")
    public ResponseEntity<byte[]> documentoEmitido(@PathVariable Long id, @PathVariable Long documentoId,
                                                   Authentication authentication) {
        KipuDocumentoEmitidoService.ArchivoDocumento archivo = solicitudService.documentoArchivo(
                usuarioId(authentication), id, documentoId);
        return descarga(archivo.contenido(), archivo.nombre());
    }

    @PostMapping("/solicitudes/{id}/pago")
    public PagoSolicitudResponse pago(@PathVariable Long id, Authentication authentication) {
        return solicitudService.crearPago(usuarioId(authentication), id);
    }

    @PatchMapping("/solicitudes/{id}/requisitos/{requisitoId}/revision")
    @PreAuthorize("@permisos.puedeAtenderKipu(authentication)")
    public SolicitudDetalleResponse revisarRequisito(@PathVariable Long id, @PathVariable Long requisitoId,
                                                     @Valid @RequestBody RevisionRequisitoRequest request,
                                                     Authentication authentication) {
        return solicitudService.revisarRequisito(usuarioId(authentication), id, requisitoId, request);
    }

    @GetMapping("/solicitudes/{id}/requisitos/{requisitoId}/versiones/{versionId}/archivo")
    public ResponseEntity<byte[]> versionRequisito(@PathVariable Long id, @PathVariable Long requisitoId,
                                                   @PathVariable Long versionId,
                                                   Authentication authentication) {
        var archivo = solicitudService.versionArchivo(usuarioId(authentication), id, requisitoId, versionId);
        return descarga(archivo.contenido(), archivo.nombre());
    }

    @GetMapping("/solicitudes/{id}/requisitos/{requisitoId}/archivo")
    public ResponseEntity<byte[]> requisitoArchivo(@PathVariable Long id, @PathVariable Long requisitoId,
                                                   Authentication authentication) {
        SolicitudKipuService.ArchivoSolicitud archivo = solicitudService.archivo(usuarioId(authentication), id,
                requisitoId);
        return descarga(archivo.contenido(), archivo.nombre());
    }

    @GetMapping("/reportes/solicitudes.csv")
    @PreAuthorize("@permisos.puedeAtenderKipu(authentication)")
    public ResponseEntity<byte[]> reporte(@RequestParam(required = false) String facultad,
                                          Authentication authentication) {
        byte[] contenido = solicitudService.reporteCsv(usuarioId(authentication), facultad)
                .getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"solicitudes-kippu.csv\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(contenido);
    }

    @GetMapping("/dependencias")
    public List<DependenciaResponse> dependencias(@RequestParam(required = false) String facultad,
                                                  Authentication authentication) {
        return solicitudService.dependencias(usuarioId(authentication), facultad);
    }

    @PostMapping("/solicitudes/{id}/tomar")
    @PreAuthorize("@permisos.puedeAtenderKipu(authentication)")
    public SolicitudDetalleResponse tomar(@PathVariable Long id, Authentication authentication) {
        return solicitudService.tomar(usuarioId(authentication), id);
    }

    @PatchMapping("/solicitudes/{id}/asignar")
    @PreAuthorize("@permisos.puedeAtenderKipu(authentication)")
    public SolicitudDetalleResponse asignar(@PathVariable Long id, @Valid @RequestBody AsignarRequest request,
                                            Authentication authentication) {
        return solicitudService.asignar(usuarioId(authentication), id, request);
    }

    @PostMapping("/solicitudes/{id}/derivar")
    @PreAuthorize("@permisos.puedeAtenderKipu(authentication)")
    public SolicitudDetalleResponse derivar(@PathVariable Long id, @Valid @RequestBody DerivarRequest request,
                                            Authentication authentication) {
        return solicitudService.derivar(usuarioId(authentication), id, request);
    }

    @PostMapping("/solicitudes/{id}/devolver")
    @PreAuthorize("@permisos.puedeAtenderKipu(authentication)")
    public SolicitudDetalleResponse devolver(@PathVariable Long id, @Valid @RequestBody DevolverRequest request,
                                             Authentication authentication) {
        return solicitudService.devolver(usuarioId(authentication), id, request);
    }

    @GetMapping("/solicitudes/{id}/movimientos")
    public List<MovimientoResponse> movimientos(@PathVariable Long id, Authentication authentication) {
        return solicitudService.movimientos(usuarioId(authentication), id);
    }

    @PostMapping("/solicitudes/{id}/notas")
    @PreAuthorize("@permisos.puedeAtenderKipu(authentication)")
    public NotaResponse nota(@PathVariable Long id, @Valid @RequestBody NotaRequest request,
                             Authentication authentication) {
        return solicitudService.agregarNota(usuarioId(authentication), id, request);
    }

    @GetMapping("/bandeja")
    @PreAuthorize("@permisos.puedeAtenderKipu(authentication)")
    public List<SolicitudResumenResponse> bandeja(@RequestParam(required = false) String facultad,
                                                  @RequestParam(required = false) Long unidad,
                                                  Authentication authentication) {
        return solicitudService.bandeja(usuarioId(authentication), facultad, unidad);
    }

    @PostMapping(value = "/solicitudes/{id}/documentos-resultado",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("@permisos.puedeAtenderKipu(authentication)")
    public SolicitudDetalleResponse subirDocumentoResultado(@PathVariable Long id,
                                                             @RequestParam("archivo") MultipartFile archivo,
                                                             @RequestParam(required = false) String nombre,
                                                             @RequestParam(required = false) String descripcion,
                                                             Authentication authentication) {
        return solicitudService.subirDocumentoResultado(usuarioId(authentication), id, archivo,
                nombre, descripcion);
    }

    @GetMapping("/solicitudes/{id}/documentos-resultado/{documentoId}/archivo")
    public ResponseEntity<byte[]> documentoResultado(@PathVariable Long id, @PathVariable Long documentoId,
                                                      Authentication authentication) {
        SolicitudKipuService.ArchivoResultado archivo = solicitudService.leerDocumentoResultado(
                usuarioId(authentication), id, documentoId);
        return descarga(archivo.contenido(), archivo.nombre());
    }

    @DeleteMapping("/solicitudes/{id}/documentos-resultado/{documentoId}")
    @PreAuthorize("@permisos.puedeAtenderKipu(authentication)")
    public SolicitudDetalleResponse eliminarDocumentoResultado(@PathVariable Long id,
                                                                @PathVariable Long documentoId,
                                                                Authentication authentication) {
        return solicitudService.eliminarDocumentoResultado(usuarioId(authentication), id, documentoId);
    }

    private Long usuarioId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }

    private ResponseEntity<byte[]> descarga(byte[] contenido, String nombre) {
        String limpio = nombre == null ? "archivo" : nombre.replaceAll("[^A-Za-z0-9._ -]", "_");
        String tipo = limpio.toLowerCase(Locale.ROOT);
        MediaType media = tipo.endsWith(".pdf")
                ? MediaType.APPLICATION_PDF
                : tipo.endsWith(".jpg") || tipo.endsWith(".jpeg")
                        ? MediaType.IMAGE_JPEG
                        : tipo.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.APPLICATION_OCTET_STREAM;
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + limpio + "\"")
                .contentType(media)
                .body(contenido);
    }
}

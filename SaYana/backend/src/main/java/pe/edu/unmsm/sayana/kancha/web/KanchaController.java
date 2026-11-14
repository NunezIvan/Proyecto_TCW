package pe.edu.unmsm.sayana.kancha.web;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.unmsm.sayana.kancha.dto.*;
import pe.edu.unmsm.sayana.kancha.service.KanchaService;

@RestController
@RequestMapping("/api/kancha")
@RequiredArgsConstructor
public class KanchaController {

    private final KanchaService kanchaService;

    @GetMapping("/espacios")
    public List<KanchaEspacioResponse> espacios(@RequestParam(required = false) String facultad,
                                                @RequestParam(required = false) String tipo,
                                                @RequestParam(required = false) String q,
                                                Authentication authentication) {
        return kanchaService.espacios(usuarioId(authentication), facultad, tipo, q);
    }

    @GetMapping("/espacios/{id}")
    public KanchaEspacioResponse espacio(@PathVariable Long id) {
        return kanchaService.espacio(id);
    }

    @GetMapping("/espacios/{id}/disponibilidad")
    public List<KanchaIntervaloResponse> disponibilidad(@PathVariable Long id,
                                                        @RequestParam(required = false) LocalDate fecha) {
        return kanchaService.disponibilidad(id, fecha);
    }

    @GetMapping("/categorias")
    public List<KanchaCategoriaResponse> categorias() {
        return kanchaService.categorias();
    }

    @GetMapping("/resumen")
    public KanchaResumenResponse resumen(Authentication authentication) {
        return kanchaService.resumen(usuarioId(authentication));
    }

    @PostMapping("/reservas")
    public KanchaReservaResponse crearReserva(@Valid @RequestBody KanchaReservaRequest request,
                                              Authentication authentication) {
        return kanchaService.crearReserva(usuarioId(authentication), request);
    }

    @GetMapping("/reservas")
    public List<KanchaReservaResponse> misReservas(Authentication authentication) {
        return kanchaService.misReservas(usuarioId(authentication));
    }

    @GetMapping("/reservas/{id}")
    public KanchaReservaResponse reserva(@PathVariable Long id, Authentication authentication) {
        return kanchaService.reserva(usuarioId(authentication), id);
    }

    @PostMapping("/reservas/{id}/cancelar")
    public KanchaReservaResponse cancelar(@PathVariable Long id, Authentication authentication) {
        return kanchaService.cancelarReserva(usuarioId(authentication), id);
    }

    @GetMapping("/bandeja/reservas")
    @PreAuthorize("@permisos.puedeAtenderKancha(authentication)")
    public List<KanchaReservaResponse> bandejaReservas(@RequestParam(required = false) String facultad,
                                                       Authentication authentication) {
        return kanchaService.bandejaReservas(usuarioId(authentication), facultad);
    }

    @PatchMapping("/reservas/{id}/estado")
    @PreAuthorize("@permisos.puedeAtenderKancha(authentication)")
    public KanchaReservaResponse revisarReserva(@PathVariable Long id,
                                                @Valid @RequestBody KanchaRevisionRequest request,
                                                Authentication authentication) {
        return kanchaService.revisarReserva(usuarioId(authentication), id, request);
    }

    @PostMapping("/incidencias")
    public KanchaIncidenciaResponse crearIncidencia(@Valid @RequestBody KanchaIncidenciaRequest request,
                                                    Authentication authentication) {
        return kanchaService.crearIncidencia(usuarioId(authentication), request);
    }

    @PostMapping(value = "/incidencias/{id}/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public KanchaIncidenciaResponse subirFoto(@PathVariable Long id,
                                              @RequestParam("archivo") MultipartFile archivo,
                                              Authentication authentication) {
        return kanchaService.subirFoto(usuarioId(authentication), id, archivo);
    }

    @GetMapping("/incidencias")
    public List<KanchaIncidenciaResponse> misIncidencias(Authentication authentication) {
        return kanchaService.misIncidencias(usuarioId(authentication));
    }

    @GetMapping("/incidencias/{id}")
    public KanchaIncidenciaResponse incidencia(@PathVariable Long id, Authentication authentication) {
        return kanchaService.incidencia(usuarioId(authentication), id);
    }

    @GetMapping("/incidencias/{id}/foto")
    public ResponseEntity<byte[]> foto(@PathVariable Long id, Authentication authentication) {
        KanchaService.ArchivoFoto archivo = kanchaService.foto(usuarioId(authentication), id);
        String nombre = archivo.nombre() == null ? "" : archivo.nombre().toLowerCase();
        MediaType tipo = nombre.endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(tipo)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + archivo.nombre() + "\"")
                .body(archivo.contenido());
    }

    @GetMapping("/bandeja/incidencias")
    @PreAuthorize("@permisos.puedeAtenderKancha(authentication)")
    public List<KanchaIncidenciaResponse> bandejaIncidencias(@RequestParam(required = false) String facultad,
                                                             Authentication authentication) {
        return kanchaService.bandejaIncidencias(usuarioId(authentication), facultad);
    }

    @PatchMapping("/incidencias/{id}/asignar")
    @PreAuthorize("@permisos.puedeAtenderKancha(authentication)")
    public KanchaIncidenciaResponse asignar(@PathVariable Long id,
                                            @Valid @RequestBody KanchaAsignarRequest request,
                                            Authentication authentication) {
        return kanchaService.asignarIncidencia(usuarioId(authentication), id, request.usuarioId());
    }

    @PatchMapping("/incidencias/{id}/estado")
    @PreAuthorize("@permisos.puedeAtenderKancha(authentication)")
    public KanchaIncidenciaResponse revisarIncidencia(@PathVariable Long id,
                                                      @Valid @RequestBody KanchaRevisionRequest request,
                                                      Authentication authentication) {
        return kanchaService.revisarIncidencia(usuarioId(authentication), id, request);
    }

    private Long usuarioId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }
}

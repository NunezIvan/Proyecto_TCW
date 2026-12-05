package pe.edu.unmsm.sayana.shared.resenas.web;

import jakarta.validation.Valid;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.edu.unmsm.sayana.shared.resenas.dto.*;
import pe.edu.unmsm.sayana.shared.resenas.service.ResenaService;

@RestController
@RequestMapping("/api/resenas")
public class ResenaController {
    private final ResenaService servicio;

    public ResenaController(ResenaService servicio) {
        this.servicio = servicio;
    }

    @GetMapping
    public ResenaResumenResponse listar(@RequestParam String modulo, @RequestParam String tipo,
            @RequestParam Long referenciaId, Authentication authentication) {
        return servicio.resumen(modulo, tipo, referenciaId, (Long) authentication.getPrincipal());
    }

    @GetMapping("/bandeja")
    @PreAuthorize("@permisos.puedeAtenderKipu(authentication) or @permisos.puedeAtenderKancha(authentication)")
    public ResenaBandejaResponse bandeja(
            @RequestParam String modulo,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String facultad,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String q,
            Authentication authentication) {
        return servicio.bandeja((Long) authentication.getPrincipal(), modulo, tipo, facultad,
                desde, hasta, q);
    }

    @PostMapping
    public ResenaResponse guardar(@Valid @RequestBody ResenaRequest cuerpo, Authentication authentication) {
        return servicio.guardar((Long) authentication.getPrincipal(), cuerpo);
    }
}

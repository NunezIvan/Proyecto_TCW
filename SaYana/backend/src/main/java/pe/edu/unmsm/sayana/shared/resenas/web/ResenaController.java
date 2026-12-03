package pe.edu.unmsm.sayana.shared.resenas.web;

import jakarta.validation.Valid;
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

    @PostMapping
    public ResenaResponse guardar(@Valid @RequestBody ResenaRequest cuerpo, Authentication authentication) {
        return servicio.guardar((Long) authentication.getPrincipal(), cuerpo);
    }
}

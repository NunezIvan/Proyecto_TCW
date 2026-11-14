package pe.edu.unmsm.sayana.kancha.web;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.edu.unmsm.sayana.kancha.dto.*;
import pe.edu.unmsm.sayana.kancha.service.KanchaService;

@RestController
@RequestMapping("/api/kancha/admin")
@PreAuthorize("@permisos.puedeMantenerKancha(authentication)")
@RequiredArgsConstructor
public class KanchaAdminController {

    private final KanchaService kanchaService;

    @GetMapping("/espacios")
    public List<KanchaEspacioResponse> espacios(Authentication authentication) {
        return kanchaService.espaciosAdmin(usuarioId(authentication));
    }

    @PostMapping("/espacios")
    @ResponseStatus(HttpStatus.CREATED)
    public KanchaEspacioResponse crearEspacio(@Valid @RequestBody KanchaEspacioAdminRequest request,
                                              Authentication authentication) {
        return kanchaService.crearEspacio(usuarioId(authentication), request);
    }

    @PutMapping("/espacios/{id}")
    public KanchaEspacioResponse editarEspacio(@PathVariable Long id,
                                               @Valid @RequestBody KanchaEspacioAdminRequest request,
                                               Authentication authentication) {
        return kanchaService.editarEspacio(usuarioId(authentication), id, request);
    }

    @GetMapping("/categorias")
    public List<KanchaCategoriaResponse> categorias() {
        return kanchaService.categorias();
    }

    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    public KanchaCategoriaResponse crearCategoria(@Valid @RequestBody KanchaCategoriaAdminRequest request,
                                                  Authentication authentication) {
        return kanchaService.guardarCategoria(usuarioId(authentication), null, request);
    }

    @PutMapping("/categorias/{id}")
    public KanchaCategoriaResponse editarCategoria(@PathVariable Long id,
                                                   @Valid @RequestBody KanchaCategoriaAdminRequest request,
                                                   Authentication authentication) {
        return kanchaService.guardarCategoria(usuarioId(authentication), id, request);
    }

    private Long usuarioId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }
}

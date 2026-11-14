package pe.edu.unmsm.sayana.hubidentity.web;

import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.hubidentity.dto.CambioPasswordRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.PerfilEdicionRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.PerfilResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.SesionResponse;
import pe.edu.unmsm.sayana.hubidentity.service.PerfilService;

@RestController
@RequestMapping("/api/hub/profile")
@RequiredArgsConstructor
public class PerfilController {

    private final PerfilService perfilService;

    @GetMapping
    public PerfilResponse obtener(Authentication authentication) {
        return perfilService.obtener(usuarioId(authentication));
    }

    @PutMapping
    public PerfilResponse actualizar(Authentication authentication,
                                     @Valid @RequestBody PerfilEdicionRequest request) {
        return perfilService.actualizar(usuarioId(authentication), request);
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarPassword(Authentication authentication,
                                @Valid @RequestBody CambioPasswordRequest request) {
        perfilService.cambiarPassword(usuarioId(authentication), request);
    }

    @GetMapping("/sessions")
    public List<SesionResponse> sesiones(Authentication authentication) {
        return perfilService.sesiones(usuarioId(authentication), jti(authentication));
    }

    @DeleteMapping("/sessions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revocar(Authentication authentication, @PathVariable Long id) {
        perfilService.revocar(usuarioId(authentication), id);
    }

    @DeleteMapping("/sessions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void revocarOtras(Authentication authentication) {
        perfilService.revocarOtras(usuarioId(authentication), jti(authentication));
    }

    private Long usuarioId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }

    private String jti(Authentication authentication) {
        if (authentication.getDetails() instanceof Claims claims) {
            return claims.getId();
        }
        return null;
    }
}

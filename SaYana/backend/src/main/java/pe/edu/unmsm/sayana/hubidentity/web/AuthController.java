package pe.edu.unmsm.sayana.hubidentity.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.hubidentity.dto.AuthResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.LoginRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.RegistroLegalRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.RegistroNaturalRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.UsuarioResumen;
import pe.edu.unmsm.sayana.hubidentity.service.AuthService;

@RestController
@RequestMapping("/api/hub/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/natural")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrarNatural(@Valid @RequestBody RegistroNaturalRequest request) {
        return authService.registrarNatural(request);
    }

    @PostMapping("/register/legal")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrarLegal(@Valid @RequestBody RegistroLegalRequest request) {
        return authService.registrarLegal(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UsuarioResumen yo(Authentication authentication) {
        return authService.usuarioActual((Long) authentication.getPrincipal());
    }
}

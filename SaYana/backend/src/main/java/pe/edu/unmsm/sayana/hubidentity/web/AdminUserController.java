package pe.edu.unmsm.sayana.hubidentity.web;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.hubidentity.dto.EstadoUsuarioRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.UsuarioAdminResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.UsuarioAltaRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.UsuarioEdicionRequest;
import pe.edu.unmsm.sayana.hubidentity.service.AdminUserService;

@RestController
@RequestMapping("/api/hub/admin/users")
@PreAuthorize("@permisos.puedeGestionarUsuarios(authentication)")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    @GetMapping
    public List<UsuarioAdminResponse> listar(Authentication authentication) {
        return adminUserService.listar(actorId(authentication));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioAdminResponse alta(@Valid @RequestBody UsuarioAltaRequest request,
                                     Authentication authentication) {
        return adminUserService.alta(actorId(authentication), request);
    }

    @PutMapping("/{id}")
    public UsuarioAdminResponse editar(@PathVariable Long id, @Valid @RequestBody UsuarioEdicionRequest request,
                                       Authentication authentication) {
        return adminUserService.editar(actorId(authentication), id, request);
    }

    @PatchMapping("/{id}/estado")
    public UsuarioAdminResponse cambiarEstado(@PathVariable Long id,
                                              @Valid @RequestBody EstadoUsuarioRequest request,
                                              Authentication authentication) {
        return adminUserService.cambiarEstado(actorId(authentication), id, request.activo());
    }

    private Long actorId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }
}

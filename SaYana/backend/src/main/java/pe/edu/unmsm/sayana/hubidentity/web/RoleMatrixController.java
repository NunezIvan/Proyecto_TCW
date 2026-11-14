package pe.edu.unmsm.sayana.hubidentity.web;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.hubidentity.dto.RoleMatrixResponse;
import pe.edu.unmsm.sayana.hubidentity.service.RoleMatrixService;

@RestController
@RequestMapping("/api/hub/admin/roles")
@RequiredArgsConstructor
public class RoleMatrixController {

    private final RoleMatrixService roleMatrixService;

    @GetMapping("/matriz")
    @PreAuthorize("@permisos.esAdminGlobal(authentication)")
    public RoleMatrixResponse matriz() {
        return roleMatrixService.matriz();
    }
}

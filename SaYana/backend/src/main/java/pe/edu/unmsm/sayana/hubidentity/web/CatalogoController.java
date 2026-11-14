package pe.edu.unmsm.sayana.hubidentity.web;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.hubidentity.dto.CatalogoItemResponse;
import pe.edu.unmsm.sayana.hubidentity.service.CatalogoService;

@RestController
@RequestMapping("/api/hub/admin/catalogs")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@RequiredArgsConstructor
public class CatalogoController {

    private final CatalogoService catalogoService;

    @GetMapping("/{catalogo}")
    public List<CatalogoItemResponse> listar(@PathVariable String catalogo) {
        return catalogoService.listar(catalogo);
    }
}

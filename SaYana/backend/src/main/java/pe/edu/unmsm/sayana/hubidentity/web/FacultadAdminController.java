package pe.edu.unmsm.sayana.hubidentity.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.hubidentity.dto.FacultadRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.FacultadResponse;
import pe.edu.unmsm.sayana.hubidentity.service.FacultadService;

@RestController
@RequestMapping("/api/hub/admin/facultades")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@RequiredArgsConstructor
public class FacultadAdminController {

    private final FacultadService facultadService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FacultadResponse crear(@Valid @RequestBody FacultadRequest request) {
        return facultadService.crear(request);
    }

    @PutMapping("/{id}")
    public FacultadResponse editar(@PathVariable Long id, @Valid @RequestBody FacultadRequest request) {
        return facultadService.editar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        facultadService.eliminar(id);
    }
}

package pe.edu.unmsm.sayana.hubidentity.web;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.hubidentity.dto.FacultadResponse;
import pe.edu.unmsm.sayana.hubidentity.service.FacultadService;

@RestController
@RequestMapping("/api/hub/facultades")
@RequiredArgsConstructor
public class FacultadController {

    private final FacultadService facultadService;

    @GetMapping
    public List<FacultadResponse> listar() {
        return facultadService.listar();
    }
}

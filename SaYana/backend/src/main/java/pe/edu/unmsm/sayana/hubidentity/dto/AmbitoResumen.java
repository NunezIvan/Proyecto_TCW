package pe.edu.unmsm.sayana.hubidentity.dto;

import java.util.List;

public record AmbitoResumen(
        String facultadCodigo,
        String facultadNombre,
        List<String> roles) {
}

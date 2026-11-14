package pe.edu.unmsm.sayana.kipu.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record RutaRequest(@NotEmpty List<RutaPasoRequest> pasos) {
}

package pe.edu.unmsm.sayana.kipu.dto;

import jakarta.validation.constraints.Size;

public record ReembolsoRequest(
        @Size(max = 300, message = "La nota no debe superar 300 caracteres")
        String nota) {
}

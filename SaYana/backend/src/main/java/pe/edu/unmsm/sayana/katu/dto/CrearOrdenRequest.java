package pe.edu.unmsm.sayana.katu.dto;

import jakarta.validation.constraints.NotBlank;

public record CrearOrdenRequest(
        @NotBlank String tipoComprobante,
        String docTipo,
        String docNumero,
        String razonSocial) {
}

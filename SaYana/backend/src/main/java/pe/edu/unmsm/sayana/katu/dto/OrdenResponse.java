package pe.edu.unmsm.sayana.katu.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrdenResponse(
        Long id,
        String codigo,
        String estado,
        String tipoComprobante,
        String docTipo,
        String docNumero,
        String clienteNombre,
        String razonSocial,
        BigDecimal subtotal,
        BigDecimal igv,
        BigDecimal total,
        String moneda,
        String observacion,
        LocalDateTime creadoEn,
        LocalDateTime expiraEn,
        LocalDateTime pagadoEn,
        LocalDateTime vigenteHasta,
        LocalDateTime usadoEn,
        LocalDateTime reembolsadoEn,
        Long comprobanteId,
        String referenciaTipo,
        Long referenciaId,
        List<ItemOrdenResponse> items) {

    public record ItemOrdenResponse(
            String descripcion,
            String medida,
            Integer cantidad,
            BigDecimal precioUnitario,
            BigDecimal importe) {
    }
}

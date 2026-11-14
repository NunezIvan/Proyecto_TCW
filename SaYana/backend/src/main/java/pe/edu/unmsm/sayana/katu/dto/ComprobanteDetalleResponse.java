package pe.edu.unmsm.sayana.katu.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ComprobanteDetalleResponse(
        Long id,
        String tipo,
        String serie,
        String numero,
        String clienteNombre,
        String docTipo,
        String docNumero,
        String razonSocial,
        String observacion,
        String unidad,
        BigDecimal subtotal,
        BigDecimal igv,
        BigDecimal total,
        String moneda,
        String estado,
        LocalDateTime emitidoEn,
        List<ItemComprobanteResponse> items) {

    public record ItemComprobanteResponse(
            String medida,
            Integer cantidad,
            String descripcion,
            BigDecimal precioUnitario,
            BigDecimal importe) {
    }
}

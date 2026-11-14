package pe.edu.unmsm.sayana.hubidentity.service;

import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import pe.edu.unmsm.sayana.hubidentity.domain.Comprobante;
import pe.edu.unmsm.sayana.hubidentity.repository.ComprobanteRepository;
import pe.edu.unmsm.sayana.shared.notificaciones.DetalleNotificacion;
import pe.edu.unmsm.sayana.shared.notificaciones.NotificacionDetalleProvider;

@Component
@RequiredArgsConstructor
public class ComprobanteNotificacionProvider implements NotificacionDetalleProvider {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ComprobanteRepository comprobanteRepository;

    @Override
    public String tipo() {
        return "COMPROBANTE";
    }

    @Override
    public List<DetalleNotificacion> detalle(Long referenciaId, Long usuarioId) {
        return comprobanteRepository.findByIdAndUsuarioId(referenciaId, usuarioId)
                .map(this::filas)
                .orElseGet(List::of);
    }

    private List<DetalleNotificacion> filas(Comprobante comprobante) {
        return List.of(
                new DetalleNotificacion("Comprobante",
                        comprobante.getTipo() + " " + comprobante.getSerie() + "-" + comprobante.getNumero()),
                new DetalleNotificacion("Concepto", comprobante.getConcepto()),
                new DetalleNotificacion("Monto",
                        "S/ " + comprobante.getMonto().setScale(2, RoundingMode.HALF_UP).toPlainString()),
                new DetalleNotificacion("Estado", comprobante.getEstado()),
                new DetalleNotificacion("Emitido", comprobante.getEmitidoEn().format(FECHA)));
    }
}

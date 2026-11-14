package pe.edu.unmsm.sayana.hubidentity.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.domain.Comprobante;
import pe.edu.unmsm.sayana.hubidentity.domain.ComprobanteItem;
import pe.edu.unmsm.sayana.hubidentity.dto.ComprobanteResponse;
import pe.edu.unmsm.sayana.hubidentity.repository.ComprobanteItemRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.ComprobanteRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final ComprobanteRepository comprobanteRepository;
    private final ComprobanteItemRepository comprobanteItemRepository;
    private final ComprobantePdfService comprobantePdfService;

    @Transactional(readOnly = true)
    public List<ComprobanteResponse> listar(Long usuarioId) {
        return comprobanteRepository.findByUsuarioIdAndSubsistemaOrderByEmitidoEnDesc(usuarioId, "KATU")
                .stream()
                .map(this::aRespuesta)
                .toList();
    }

    @Transactional(readOnly = true)
    public DescargaComprobante descargar(Long usuarioId, Long comprobanteId) {
        Comprobante comprobante = comprobanteRepository.findByIdAndUsuarioId(comprobanteId, usuarioId)
                .filter(item -> "KATU".equalsIgnoreCase(item.getSubsistema()))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO",
                        "El comprobante no existe"));
        List<ComprobanteItem> items = comprobanteItemRepository.findByComprobanteIdOrderByIdAsc(comprobanteId);
        byte[] contenido = comprobantePdfService.generar(comprobante, items);
        String archivo = "comprobante-%s-%s.pdf".formatted(comprobante.getTipo().toLowerCase(), comprobante.getNumero());
        return new DescargaComprobante(archivo, contenido);
    }

    private ComprobanteResponse aRespuesta(Comprobante comprobante) {
        return new ComprobanteResponse(
                comprobante.getId(),
                comprobante.getTipo(),
                comprobante.getSerie(),
                comprobante.getNumero(),
                comprobante.getConcepto(),
                comprobante.getSubsistema(),
                comprobante.getMonto(),
                comprobante.getMoneda(),
                comprobante.getEstado(),
                comprobante.getEmitidoEn());
    }

    public record DescargaComprobante(String archivo, byte[] contenido) {
    }
}

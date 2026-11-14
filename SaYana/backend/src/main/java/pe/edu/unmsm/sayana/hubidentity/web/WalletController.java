package pe.edu.unmsm.sayana.hubidentity.web;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.hubidentity.dto.ComprobanteResponse;
import pe.edu.unmsm.sayana.hubidentity.service.WalletService;

@RestController
@RequestMapping("/api/hub/wallet")
@RequiredArgsConstructor
public class WalletController {

    private final WalletService walletService;

    @GetMapping
    public List<ComprobanteResponse> listar(Authentication authentication) {
        return walletService.listar(usuarioId(authentication));
    }

    @GetMapping("/{id}/descargar")
    public ResponseEntity<byte[]> descargar(@PathVariable Long id, Authentication authentication) {
        WalletService.DescargaComprobante descarga = walletService.descargar(usuarioId(authentication), id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + descarga.archivo() + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(descarga.contenido());
    }

    private Long usuarioId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }
}

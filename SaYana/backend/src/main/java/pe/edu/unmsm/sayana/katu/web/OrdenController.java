package pe.edu.unmsm.sayana.katu.web;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.katu.dto.ComprobanteDetalleResponse;
import pe.edu.unmsm.sayana.katu.dto.CrearOrdenRequest;
import pe.edu.unmsm.sayana.katu.dto.OrdenResponse;
import pe.edu.unmsm.sayana.katu.dto.PagarRequest;
import pe.edu.unmsm.sayana.katu.service.OrdenService;

@RestController
@RequestMapping("/api/katu")
@RequiredArgsConstructor
public class OrdenController {

    private final OrdenService ordenService;

    @PostMapping("/ordenes")
    @PreAuthorize("@permisos.puedeComprar(authentication)")
    public OrdenResponse crear(@Valid @RequestBody CrearOrdenRequest request, Authentication authentication) {
        return ordenService.crear(usuarioId(authentication), request);
    }

    @GetMapping("/ordenes")
    public List<OrdenResponse> listar(Authentication authentication) {
        return ordenService.listar(usuarioId(authentication));
    }

    @GetMapping("/ordenes/{codigo}")
    public OrdenResponse obtener(@PathVariable String codigo, Authentication authentication) {
        return ordenService.obtener(usuarioId(authentication), codigo);
    }

    @PostMapping("/ordenes/{codigo}/pagar")
    @PreAuthorize("@permisos.puedeComprar(authentication)")
    public OrdenResponse pagar(@PathVariable String codigo, @Valid @RequestBody PagarRequest request,
            Authentication authentication) {
        return ordenService.pagar(usuarioId(authentication), codigo, request.metodo());
    }

    @GetMapping("/comprobantes/{id}")
    public ComprobanteDetalleResponse comprobante(@PathVariable Long id, Authentication authentication) {
        return ordenService.comprobanteDetalle(usuarioId(authentication), id);
    }

    @GetMapping("/comprobantes/{id}/pdf")
    public ResponseEntity<byte[]> comprobantePdf(@PathVariable Long id, Authentication authentication) {
        byte[] contenido = ordenService.comprobantePdf(usuarioId(authentication), id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"comprobante-" + id + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(contenido);
    }

    private Long usuarioId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }
}

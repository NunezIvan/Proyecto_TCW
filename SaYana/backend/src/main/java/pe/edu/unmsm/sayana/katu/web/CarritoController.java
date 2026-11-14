package pe.edu.unmsm.sayana.katu.web;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.katu.dto.ActualizarCantidadRequest;
import pe.edu.unmsm.sayana.katu.dto.AgregarItemRequest;
import pe.edu.unmsm.sayana.katu.dto.CarritoResponse;
import pe.edu.unmsm.sayana.katu.service.CarritoService;

@RestController
@RequestMapping("/api/katu/carrito")
@RequiredArgsConstructor
public class CarritoController {

    private final CarritoService carritoService;

    @GetMapping
    public CarritoResponse obtener(Authentication authentication) {
        return carritoService.obtener(usuarioId(authentication));
    }

    @PostMapping("/items")
    @PreAuthorize("@permisos.puedeComprar(authentication)")
    public CarritoResponse agregar(@Valid @RequestBody AgregarItemRequest request, Authentication authentication) {
        return carritoService.agregar(usuarioId(authentication), request);
    }

    @PatchMapping("/items/{id}")
    @PreAuthorize("@permisos.puedeComprar(authentication)")
    public CarritoResponse actualizar(@PathVariable Long id, @Valid @RequestBody ActualizarCantidadRequest request,
            Authentication authentication) {
        return carritoService.actualizar(usuarioId(authentication), id, request.cantidad());
    }

    @DeleteMapping("/items/{id}")
    @PreAuthorize("@permisos.puedeComprar(authentication)")
    public CarritoResponse quitar(@PathVariable Long id, Authentication authentication) {
        return carritoService.quitar(usuarioId(authentication), id);
    }

    @DeleteMapping
    @PreAuthorize("@permisos.puedeComprar(authentication)")
    public CarritoResponse vaciar(Authentication authentication) {
        return carritoService.vaciar(usuarioId(authentication));
    }

    private Long usuarioId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }
}

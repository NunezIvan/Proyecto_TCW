package pe.edu.unmsm.sayana.katu.web;

import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.unmsm.sayana.katu.dto.CategoriaAdminRequest;
import pe.edu.unmsm.sayana.katu.dto.CategoriaResponse;
import pe.edu.unmsm.sayana.katu.dto.EstadoKatuRequest;
import pe.edu.unmsm.sayana.katu.dto.ImagenResponse;
import pe.edu.unmsm.sayana.katu.dto.PackAdminRequest;
import pe.edu.unmsm.sayana.katu.dto.PackAdminResponse;
import pe.edu.unmsm.sayana.katu.dto.PrecioAdminRequest;
import pe.edu.unmsm.sayana.katu.dto.PrecioAdminResponse;
import pe.edu.unmsm.sayana.katu.dto.ServicioAdminRequest;
import pe.edu.unmsm.sayana.katu.dto.ServicioAdminResponse;
import pe.edu.unmsm.sayana.katu.service.KatuAdminService;
import pe.edu.unmsm.sayana.katu.service.KatuImagenService;

@RestController
@RequestMapping("/api/katu/admin")
@PreAuthorize("@permisos.puedeMantenerKatu(authentication)")
@RequiredArgsConstructor
public class KatuAdminController {

    private final KatuAdminService adminService;
    private final KatuImagenService imagenService;

    // ================= Servicios =================
    @GetMapping("/servicios")
    public List<ServicioAdminResponse> servicios() {
        return adminService.servicios();
    }

    @PostMapping("/servicios")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ServicioAdminResponse crearServicio(@Valid @RequestBody ServicioAdminRequest request) {
        return adminService.crearServicio(request);
    }

    @PutMapping("/servicios/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ServicioAdminResponse editarServicio(@PathVariable Long id,
                                                @Valid @RequestBody ServicioAdminRequest request) {
        return adminService.editarServicio(id, request);
    }

    @PatchMapping("/servicios/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ServicioAdminResponse estadoServicio(@PathVariable Long id,
                                                @Valid @RequestBody EstadoKatuRequest request) {
        return adminService.estadoServicio(id, Boolean.TRUE.equals(request.activo()));
    }

    @DeleteMapping("/servicios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminarServicio(@PathVariable Long id) {
        adminService.eliminarServicio(id);
    }

    // ================= Packs =================
    @GetMapping("/packs")
    public List<PackAdminResponse> packs() {
        return adminService.packs();
    }

    @PostMapping("/packs")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public PackAdminResponse crearPack(@Valid @RequestBody PackAdminRequest request) {
        return adminService.crearPack(request);
    }

    @PutMapping("/packs/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public PackAdminResponse editarPack(@PathVariable Long id, @Valid @RequestBody PackAdminRequest request) {
        return adminService.editarPack(id, request);
    }

    @PatchMapping("/packs/{id}/estado")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public PackAdminResponse estadoPack(@PathVariable Long id, @Valid @RequestBody EstadoKatuRequest request) {
        return adminService.estadoPack(id, Boolean.TRUE.equals(request.activo()));
    }

    @DeleteMapping("/packs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminarPack(@PathVariable Long id) {
        adminService.eliminarPack(id);
    }

    // ================= Categorías =================
    @GetMapping("/categorias")
    public List<CategoriaResponse> categorias() {
        return adminService.categorias();
    }

    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public CategoriaResponse crearCategoria(@Valid @RequestBody CategoriaAdminRequest request) {
        return adminService.crearCategoria(request);
    }

    @PutMapping("/categorias/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public CategoriaResponse editarCategoria(@PathVariable Long id,
                                             @Valid @RequestBody CategoriaAdminRequest request) {
        return adminService.editarCategoria(id, request);
    }

    @DeleteMapping("/categorias/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void eliminarCategoria(@PathVariable Long id) {
        adminService.eliminarCategoria(id);
    }

    // ================= Precios por facultad =================
    @GetMapping("/precios")
    public List<PrecioAdminResponse> precios(Authentication authentication) {
        return adminService.precios(actorId(authentication));
    }

    @PostMapping("/precios")
    @ResponseStatus(HttpStatus.CREATED)
    public PrecioAdminResponse crearPrecio(@Valid @RequestBody PrecioAdminRequest request,
                                           Authentication authentication) {
        return adminService.crearPrecio(actorId(authentication), request);
    }

    @PutMapping("/precios/{id}")
    public PrecioAdminResponse editarPrecio(@PathVariable Long id,
                                            @Valid @RequestBody PrecioAdminRequest request,
                                            Authentication authentication) {
        return adminService.editarPrecio(actorId(authentication), id, request);
    }

    @DeleteMapping("/precios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarPrecio(@PathVariable Long id, Authentication authentication) {
        adminService.eliminarPrecio(actorId(authentication), id);
    }

    private Long actorId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }

    // ================= Imágenes =================
    @PostMapping(value = "/imagenes", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ImagenResponse subirImagen(@RequestParam("archivo") MultipartFile archivo) {
        return new ImagenResponse(imagenService.guardar(archivo));
    }
}

package pe.edu.unmsm.sayana.kipu.web;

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
import pe.edu.unmsm.sayana.kipu.dto.DependenciaAdminRequest;
import pe.edu.unmsm.sayana.kipu.dto.DisponibleRequest;
import pe.edu.unmsm.sayana.kipu.dto.PersonalRequest;
import pe.edu.unmsm.sayana.kipu.dto.PersonalResponse;
import pe.edu.unmsm.sayana.kipu.dto.RutaPasoResponse;
import pe.edu.unmsm.sayana.kipu.dto.RutaRequest;
import pe.edu.unmsm.sayana.kipu.dto.PlantillaResponse;
import pe.edu.unmsm.sayana.kipu.dto.PagoAdminResponse;
import pe.edu.unmsm.sayana.kipu.dto.ReembolsoRequest;
import pe.edu.unmsm.sayana.kipu.dto.RequisitoAdminRequest;
import pe.edu.unmsm.sayana.kipu.dto.RequisitoResponse;
import pe.edu.unmsm.sayana.kipu.dto.TramiteAdminRequest;
import pe.edu.unmsm.sayana.kipu.dto.TramiteAdminResponse;
import pe.edu.unmsm.sayana.kipu.service.KipuAdminService;

@RestController
@RequestMapping("/api/kipu/admin")
@PreAuthorize("@permisos.puedeMantenerKipu(authentication)")
@RequiredArgsConstructor
public class KipuAdminController {

    private final KipuAdminService adminService;

    @GetMapping("/dependencias")
    public List<DependenciaAdminRequest> dependencias(Authentication authentication) {
        return adminService.dependenciasAdmin(actorId(authentication));
    }

    @PostMapping("/dependencias")
    @ResponseStatus(HttpStatus.CREATED)
    public DependenciaAdminRequest crearDependencia(@Valid @RequestBody DependenciaAdminRequest request,
                                                    Authentication authentication) {
        return adminService.crearDependencia(actorId(authentication), request);
    }

    @PutMapping("/dependencias/{id}")
    public DependenciaAdminRequest editarDependencia(@PathVariable Long id,
                                                     @Valid @RequestBody DependenciaAdminRequest request,
                                                     Authentication authentication) {
        return adminService.editarDependencia(actorId(authentication), id, request);
    }

    @GetMapping("/dependencias/{id}/personal")
    public List<PersonalResponse> personal(@PathVariable Long id, Authentication authentication) {
        return adminService.personal(actorId(authentication), id);
    }

    @PutMapping("/dependencias/{id}/personal")
    public void guardarPersonal(@PathVariable Long id, @RequestBody PersonalRequest request,
                                Authentication authentication) {
        adminService.guardarPersonal(actorId(authentication), id, request.usuarios());
    }

    @GetMapping("/tramites/{id}/ruta")
    public List<RutaPasoResponse> ruta(@PathVariable Long id, Authentication authentication) {
        return adminService.ruta(actorId(authentication), id);
    }

    @PutMapping("/tramites/{id}/ruta")
    public List<RutaPasoResponse> guardarRuta(@PathVariable Long id, @RequestBody RutaRequest request,
                                              Authentication authentication) {
        return adminService.guardarRuta(actorId(authentication), id, request);
    }

    @GetMapping("/pagos")
    public List<PagoAdminResponse> pagos(Authentication authentication) {
        return adminService.pagos(actorId(authentication));
    }

    @PatchMapping("/pagos/{solicitudId}/reembolso")
    public PagoAdminResponse reembolsar(@PathVariable Long solicitudId,
                                        @Valid @RequestBody ReembolsoRequest request,
                                        Authentication authentication) {
        return adminService.reembolsar(actorId(authentication), solicitudId, request.nota());
    }

    @GetMapping("/tramites")
    public List<TramiteAdminResponse> tramites(Authentication authentication) {
        return adminService.tramites(actorId(authentication));
    }

    @PostMapping("/tramites")
    @ResponseStatus(HttpStatus.CREATED)
    public TramiteAdminResponse crear(@Valid @RequestBody TramiteAdminRequest request,
                                      Authentication authentication) {
        return adminService.crear(actorId(authentication), request);
    }

    @PutMapping("/tramites/{id}")
    public TramiteAdminResponse editar(@PathVariable Long id, @Valid @RequestBody TramiteAdminRequest request,
                                       Authentication authentication) {
        return adminService.editar(actorId(authentication), id, request);
    }

    @PatchMapping("/tramites/{id}/disponible")
    public TramiteAdminResponse disponible(@PathVariable Long id, @RequestBody DisponibleRequest request,
                                           Authentication authentication) {
        return adminService.disponible(actorId(authentication), id,
                request.disponible() == null || request.disponible());
    }

    @DeleteMapping("/tramites/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, Authentication authentication) {
        adminService.eliminar(actorId(authentication), id);
    }

    @GetMapping("/tramites/{id}/requisitos")
    public List<RequisitoResponse> requisitos(@PathVariable Long id, Authentication authentication) {
        return adminService.requisitos(actorId(authentication), id);
    }

    @PostMapping("/tramites/{id}/requisitos")
    @ResponseStatus(HttpStatus.CREATED)
    public RequisitoResponse crearRequisito(@PathVariable Long id,
                                            @Valid @RequestBody RequisitoAdminRequest request,
                                            Authentication authentication) {
        return adminService.crearRequisito(actorId(authentication), id, request);
    }

    @PutMapping("/tramites/{id}/requisitos/{requisitoId}")
    public RequisitoResponse editarRequisito(@PathVariable Long id, @PathVariable Long requisitoId,
                                             @Valid @RequestBody RequisitoAdminRequest request,
                                             Authentication authentication) {
        return adminService.editarRequisito(actorId(authentication), id, requisitoId, request);
    }

    @DeleteMapping("/tramites/{id}/requisitos/{requisitoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarRequisito(@PathVariable Long id, @PathVariable Long requisitoId,
                                  Authentication authentication) {
        adminService.eliminarRequisito(actorId(authentication), id, requisitoId);
    }

    @GetMapping("/tramites/{id}/plantillas")
    public List<PlantillaResponse> plantillas(@PathVariable Long id, Authentication authentication) {
        return adminService.plantillas(actorId(authentication), id);
    }

    @PostMapping(value = "/tramites/{id}/plantillas", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public PlantillaResponse subirPlantilla(@PathVariable Long id,
                                            @RequestParam("archivo") MultipartFile archivo,
                                            @RequestParam(required = false) String nombre,
                                            @RequestParam(required = false) String descripcion,
                                            Authentication authentication) {
        return adminService.subirPlantilla(actorId(authentication), id, archivo, nombre, descripcion);
    }

    @DeleteMapping("/tramites/{id}/plantillas/{plantillaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarPlantilla(@PathVariable Long id, @PathVariable Long plantillaId,
                                  Authentication authentication) {
        adminService.eliminarPlantilla(actorId(authentication), id, plantillaId);
    }

    private Long actorId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }
}

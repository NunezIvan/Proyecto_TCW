package pe.edu.unmsm.sayana.hubidentity.web;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.hubidentity.dto.NotificacionDetalleResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.NotificacionResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.NotificacionesResponse;
import pe.edu.unmsm.sayana.hubidentity.service.NotificacionService;

@RestController
@RequestMapping("/api/hub/notifications")
@RequiredArgsConstructor
public class NotificacionController {

    private final NotificacionService notificacionService;

    @GetMapping
    public NotificacionesResponse listar(Authentication authentication) {
        return notificacionService.listar(usuarioId(authentication));
    }

    @GetMapping("/{id}")
    public NotificacionDetalleResponse detalle(@PathVariable Long id, Authentication authentication) {
        return notificacionService.detalle(usuarioId(authentication), id);
    }

    @PostMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void marcarLeida(@PathVariable Long id, Authentication authentication) {
        notificacionService.marcarLeida(usuarioId(authentication), id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id, Authentication authentication) {
        notificacionService.eliminar(usuarioId(authentication), id);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarTodas(Authentication authentication) {
        notificacionService.eliminarTodas(usuarioId(authentication));
    }

    @PostMapping("/simular-evento")
    @ResponseStatus(HttpStatus.CREATED)
    public NotificacionResponse simularEvento(Authentication authentication) {
        return notificacionService.registrarEvento(usuarioId(authentication), "SOLICITUD",
                "Evento simulado: tu solicitud cambió al estado EN ATENCIÓN.");
    }

    private Long usuarioId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }
}

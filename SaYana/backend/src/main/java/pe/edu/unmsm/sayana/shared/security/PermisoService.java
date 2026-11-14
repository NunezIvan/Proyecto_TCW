package pe.edu.unmsm.sayana.shared.security;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import pe.edu.unmsm.sayana.hubidentity.domain.Facultad;
import pe.edu.unmsm.sayana.hubidentity.domain.Rol;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.domain.UsuarioFacultadRol;
import pe.edu.unmsm.sayana.hubidentity.repository.FacultadRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioFacultadRolRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;

/**
 * Resuelve los permisos por rol y por facultad (ámbito de función).
 *
 * <p>La adscripción del usuario ({@code usuario.unidepCodigo}) es un dato personal y no
 * otorga permisos por sí sola: los roles de gestión/atención se ejercen en la facultad
 * donde fueron otorgados ({@code usuario_facultad_rol}) y puede ser distinta de la propia.</p>
 */
@Component("permisos")
@RequiredArgsConstructor
public class PermisoService {

    public static final String ADMINISTRADOR = "ADMINISTRADOR";
    public static final String SUPERVISOR = "SUPERVISOR";
    public static final String TECNICO = "TECNICO";
    public static final String SOLICITANTE = "SOLICITANTE";

    private final UsuarioRepository usuarioRepository;
    private final UsuarioFacultadRolRepository ambitoRepository;
    private final FacultadRepository facultadRepository;

    public record Ambito(String facultadCodigo, String facultadNombre, List<String> roles) {
    }

    public Usuario usuario(Long usuarioId) {
        return usuarioId == null ? null : usuarioRepository.findById(usuarioId).orElse(null);
    }

    public List<String> rolesGlobales(Long usuarioId) {
        Usuario usuario = usuario(usuarioId);
        if (usuario == null) {
            return List.of();
        }
        return usuario.getRoles().stream().map(Rol::getCodigo).sorted().toList();
    }

    public boolean esAdminGlobal(Long usuarioId) {
        return rolesGlobales(usuarioId).contains(ADMINISTRADOR);
    }

    public boolean esAdminGlobal(Authentication authentication) {
        return esAdminGlobal(id(authentication));
    }

    public List<Ambito> ambitos(Long usuarioId) {
        if (usuarioId == null) {
            return List.of();
        }
        Map<String, List<String>> rolesPorFacultad = new LinkedHashMap<>();
        Map<String, String> nombres = new LinkedHashMap<>();
        for (UsuarioFacultadRol fila : ambitoRepository.ambitosDe(usuarioId)) {
            String codigo = fila.getFacultad().getCodigo();
            rolesPorFacultad.computeIfAbsent(codigo, clave -> new ArrayList<>()).add(fila.getRol().getCodigo());
            nombres.put(codigo, fila.getFacultad().getNombre());
        }
        List<Ambito> resultado = new ArrayList<>();
        for (Map.Entry<String, List<String>> entrada : rolesPorFacultad.entrySet()) {
            resultado.add(new Ambito(entrada.getKey(), nombres.get(entrada.getKey()),
                    entrada.getValue().stream().distinct().sorted().toList()));
        }
        return resultado;
    }

    public List<String> facultadesVisibles(Long usuarioId) {
        if (esAdminGlobal(usuarioId)) {
            return facultadRepository.findAllByOrderByOrdenAsc().stream()
                    .map(Facultad::getCodigo).toList();
        }
        return ambitos(usuarioId).stream().map(Ambito::facultadCodigo).toList();
    }

    /**
     * Facultad efectiva para la vista/consulta: la solicitada si está permitida; si no,
     * la adscripción cuando tiene un rol allí; si no, el primer ámbito. Nunca otra facultad.
     */
    public String facultadEfectiva(Long usuarioId, String solicitada) {
        if (usuarioId == null) {
            return null;
        }
        List<String> visibles = facultadesVisibles(usuarioId);
        if (solicitada != null && !solicitada.isBlank() && visibles.contains(solicitada)) {
            return solicitada;
        }
        if (esAdminGlobal(usuarioId)) {
            return null;
        }
        Usuario usuario = usuario(usuarioId);
        String propia = usuario == null ? null : usuario.getUnidepCodigo();
        if (propia != null && visibles.contains(propia)) {
            return propia;
        }
        return visibles.isEmpty() ? null : visibles.get(0);
    }

    public List<String> rolesEfectivos(Long usuarioId, String facultadCodigo) {
        Set<String> roles = new LinkedHashSet<>(rolesGlobales(usuarioId));
        if (facultadCodigo != null) {
            for (Ambito ambito : ambitos(usuarioId)) {
                if (ambito.facultadCodigo().equals(facultadCodigo)) {
                    roles.addAll(ambito.roles());
                }
            }
        }
        return List.copyOf(roles);
    }

    public boolean tieneRolEn(Long usuarioId, String facultadCodigo, String rolCodigo) {
        return rolesEfectivos(usuarioId, facultadCodigo).contains(rolCodigo);
    }

    public boolean puedeComprar(Long usuarioId) {
        // Todos los roles pueden comprar/probar el flujo de pagos.
        return usuarioId != null;
    }

    public boolean puedeMantenerKatu(Long usuarioId) {
        if (usuarioId == null) {
            return false;
        }
        return esAdminGlobal(usuarioId) || ambitos(usuarioId).stream()
                .anyMatch(ambito -> ambito.roles().contains(SUPERVISOR) || ambito.roles().contains(ADMINISTRADOR));
    }

    public boolean esAdminDe(Long usuarioId, String facultadCodigo) {
        if (usuarioId == null) {
            return false;
        }
        if (esAdminGlobal(usuarioId)) {
            return true;
        }
        if (facultadCodigo == null) {
            return false;
        }
        return ambitos(usuarioId).stream().anyMatch(ambito ->
                ambito.facultadCodigo().equals(facultadCodigo) && ambito.roles().contains(ADMINISTRADOR));
    }

    public boolean puedeEditarPrecios(Long usuarioId, String facultadCodigo) {
        return esAdminDe(usuarioId, facultadCodigo);
    }

    public boolean puedeDashboard(Long usuarioId) {
        if (usuarioId == null) {
            return false;
        }
        return esAdminGlobal(usuarioId) || ambitos(usuarioId).stream()
                .anyMatch(ambito -> ambito.roles().contains(SUPERVISOR) || ambito.roles().contains(ADMINISTRADOR));
    }

    public boolean puedeGestionarUsuarios(Long usuarioId) {
        if (usuarioId == null) {
            return false;
        }
        return esAdminGlobal(usuarioId) || ambitos(usuarioId).stream()
                .anyMatch(ambito -> ambito.roles().contains(ADMINISTRADOR));
    }

    public boolean puedeSolicitarKipu(Long usuarioId) {
        // Todos los roles pueden solicitar trámites para probar el sistema.
        return usuarioId != null;
    }

    public boolean puedeAtenderKipu(Long usuarioId) {
        if (usuarioId == null) {
            return false;
        }
        return esAdminGlobal(usuarioId) || ambitos(usuarioId).stream().anyMatch(ambito ->
                ambito.roles().contains(TECNICO)
                        || ambito.roles().contains(SUPERVISOR)
                        || ambito.roles().contains(ADMINISTRADOR));
    }

    public boolean puedeAtenderKipu(Long usuarioId, String facultadCodigo) {
        List<String> roles = rolesEfectivos(usuarioId, facultadCodigo);
        return roles.contains(TECNICO) || roles.contains(SUPERVISOR) || roles.contains(ADMINISTRADOR);
    }

    public boolean puedeMantenerKipu(Long usuarioId) {
        if (usuarioId == null) {
            return false;
        }
        return esAdminGlobal(usuarioId) || ambitos(usuarioId).stream()
                .anyMatch(ambito -> ambito.roles().contains(SUPERVISOR) || ambito.roles().contains(ADMINISTRADOR));
    }

    public boolean puedeEditarKipu(Long usuarioId, String facultadCodigo) {
        return esAdminDe(usuarioId, facultadCodigo);
    }

    public boolean puedeMantener(Long usuarioId) {
        return puedeMantenerKatu(usuarioId) || puedeMantenerKipu(usuarioId) || puedeMantenerKancha(usuarioId);
    }

    public boolean puedeAtenderKancha(Long usuarioId, String facultadCodigo) {
        List<String> roles = rolesEfectivos(usuarioId, facultadCodigo);
        return roles.contains(TECNICO) || roles.contains(SUPERVISOR) || roles.contains(ADMINISTRADOR);
    }

    public boolean puedeAprobarReservasKancha(Long usuarioId, String facultadCodigo) {
        List<String> roles = rolesEfectivos(usuarioId, facultadCodigo);
        return roles.contains(SUPERVISOR) || roles.contains(ADMINISTRADOR);
    }

    public boolean puedeMantenerKancha(Long usuarioId, String facultadCodigo) {
        List<String> roles = rolesEfectivos(usuarioId, facultadCodigo);
        return roles.contains(SUPERVISOR) || roles.contains(ADMINISTRADOR);
    }

    public boolean puedeAtenderKancha(Long usuarioId) {
        if (usuarioId == null) {
            return false;
        }
        return esAdminGlobal(usuarioId) || ambitos(usuarioId).stream().anyMatch(ambito ->
                ambito.roles().contains(TECNICO) || ambito.roles().contains(SUPERVISOR)
                        || ambito.roles().contains(ADMINISTRADOR));
    }

    public boolean puedeMantenerKancha(Long usuarioId) {
        if (usuarioId == null) {
            return false;
        }
        return esAdminGlobal(usuarioId) || ambitos(usuarioId).stream()
                .anyMatch(ambito -> ambito.roles().contains(SUPERVISOR) || ambito.roles().contains(ADMINISTRADOR));
    }

    public boolean puedeEditarKancha(Long usuarioId, String facultadCodigo) {
        return esAdminDe(usuarioId, facultadCodigo);
    }

    public boolean puedeAtenderKancha(Authentication authentication) {
        return puedeAtenderKancha(id(authentication));
    }

    public boolean puedeMantenerKancha(Authentication authentication) {
        return puedeMantenerKancha(id(authentication));
    }

    public List<String> facultadesAdministradas(Long usuarioId) {
        if (esAdminGlobal(usuarioId)) {
            return facultadesVisibles(usuarioId);
        }
        return ambitos(usuarioId).stream()
                .filter(ambito -> ambito.roles().contains(ADMINISTRADOR))
                .map(Ambito::facultadCodigo)
                .toList();
    }

    public List<String> facultadesSupervisadas(Long usuarioId) {
        if (esAdminGlobal(usuarioId)) {
            return facultadesVisibles(usuarioId);
        }
        return ambitos(usuarioId).stream()
                .filter(ambito -> ambito.roles().contains(SUPERVISOR) || ambito.roles().contains(ADMINISTRADOR))
                .map(Ambito::facultadCodigo)
                .toList();
    }

    // ===== Variantes para @PreAuthorize =====

    public boolean puedeComprar(Authentication authentication) {
        return puedeComprar(id(authentication));
    }

    public boolean puedeMantenerKatu(Authentication authentication) {
        return puedeMantenerKatu(id(authentication));
    }

    public boolean puedeEditarPrecios(Authentication authentication, String facultadCodigo) {
        return puedeEditarPrecios(id(authentication), facultadCodigo);
    }

    public boolean puedeDashboard(Authentication authentication) {
        return puedeDashboard(id(authentication));
    }

    public boolean puedeGestionarUsuarios(Authentication authentication) {
        return puedeGestionarUsuarios(id(authentication));
    }

    public boolean puedeSolicitarKipu(Authentication authentication) {
        return puedeSolicitarKipu(id(authentication));
    }

    public boolean puedeAtenderKipu(Authentication authentication) {
        return puedeAtenderKipu(id(authentication));
    }

    public boolean puedeMantenerKipu(Authentication authentication) {
        return puedeMantenerKipu(id(authentication));
    }

    private Long id(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof Long usuarioId)) {
            return null;
        }
        return usuarioId;
    }
}

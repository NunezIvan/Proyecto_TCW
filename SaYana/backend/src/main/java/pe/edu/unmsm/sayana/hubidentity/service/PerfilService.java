package pe.edu.unmsm.sayana.hubidentity.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.domain.Persona;
import pe.edu.unmsm.sayana.hubidentity.domain.Rol;
import pe.edu.unmsm.sayana.hubidentity.domain.Sesion;
import pe.edu.unmsm.sayana.hubidentity.domain.TipoPersona;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.dto.CambioPasswordRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.PerfilEdicionRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.PerfilResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.SesionResponse;
import pe.edu.unmsm.sayana.hubidentity.repository.PersonaRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.SesionRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;
import pe.edu.unmsm.sayana.shared.security.PermisoService;

@Service
@RequiredArgsConstructor
public class PerfilService {

    private static final String UBICACION = "Lima, Perú";

    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final SesionRepository sesionRepository;
    private final PasswordEncoder passwordEncoder;
    private final PermisoService permisoService;

    @Transactional(readOnly = true)
    public PerfilResponse obtener(Long usuarioId) {
        return aRespuesta(buscar(usuarioId));
    }

    @Transactional
    public PerfilResponse actualizar(Long usuarioId, PerfilEdicionRequest request) {
        Usuario usuario = buscar(usuarioId);
        Persona persona = usuario.getPersona();
        if (persona.getTipo() == TipoPersona.JURIDICA) {
            if (request.razonSocial() != null && !request.razonSocial().isBlank()) {
                persona.setRazonSocial(request.razonSocial().trim());
                if (usuario.getOrganizacion() != null) {
                    usuario.getOrganizacion().setNombre(request.razonSocial().trim());
                }
            }
            persona.setRepresentanteLegal(request.representante());
        } else {
            persona.setNombres(limpiar(request.nombres()));
            persona.setApellidoPaterno(limpiar(request.apellidoPaterno()));
            persona.setApellidoMaterno(limpiar(request.apellidoMaterno()));
            persona.setSexo(limpiar(request.sexo()));
            persona.setEstadoCivil(limpiar(request.estadoCivil()));
            persona.setFechaNacimiento(request.fechaNacimiento());
            persona.setDireccion(limpiar(request.direccion()));
            persona.setDistrito(limpiar(request.distrito()));
            persona.setProvincia(limpiar(request.provincia()));
            persona.setDepartamento(limpiar(request.departamento()));
            persona.setReferencia(limpiar(request.referencia()));
        }
        persona.setCorreoPersonal(limpiar(request.correoPersonal()));
        persona.setCelular(limpiar(request.celular()));
        persona.setTelefonoFijo(limpiar(request.telefonoFijo()));
        personaRepository.save(persona);
        return aRespuesta(usuario);
    }

    @Transactional
    public void cambiarPassword(Long usuarioId, CambioPasswordRequest request) {
        Usuario usuario = buscar(usuarioId);
        if (!passwordEncoder.matches(request.passwordActual(), usuario.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PASSWORD_ACTUAL_INCORRECTA",
                    "La contraseña actual no es correcta");
        }
        if (request.passwordNueva() == null || request.passwordNueva().trim().length() < 8) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PASSWORD_CORTA",
                    "La contraseña nueva debe tener al menos 8 caracteres");
        }
        if (passwordEncoder.matches(request.passwordNueva(), usuario.getPasswordHash())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PASSWORD_SIN_CAMBIO",
                    "La contraseña nueva debe ser distinta a la actual");
        }
        usuario.setPasswordHash(passwordEncoder.encode(request.passwordNueva()));
        usuarioRepository.save(usuario);
    }

    @Transactional
    public List<SesionResponse> sesiones(Long usuarioId, String jtiActual) {
        LocalDateTime ahora = LocalDateTime.now();
        List<SesionResponse> salida = new ArrayList<>();
        for (Sesion sesion : sesionRepository.findByUsuarioIdOrderByEmitidoEnDesc(usuarioId)) {
            boolean actual = sesion.getTokenJti().equals(jtiActual);
            if (actual) {
                sesion.setUltimoUso(ahora);
                sesionRepository.save(sesion);
            }
            salida.add(aSesion(sesion, actual));
        }
        return salida;
    }

    @Transactional
    public void revocar(Long usuarioId, Long sesionId) {
        Sesion sesion = sesionRepository.findByIdAndUsuarioId(sesionId, usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SESION_NO_ENCONTRADA",
                        "La sesión no existe"));
        sesion.setRevocado(true);
        sesionRepository.save(sesion);
    }

    @Transactional
    public void revocarOtras(Long usuarioId, String jtiActual) {
        for (Sesion sesion : sesionRepository.findByUsuarioIdOrderByEmitidoEnDesc(usuarioId)) {
            if (!sesion.getTokenJti().equals(jtiActual) && !sesion.isRevocado()) {
                sesion.setRevocado(true);
                sesionRepository.save(sesion);
            }
        }
    }

    private Usuario buscar(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "NO_AUTENTICADO",
                        "La sesión no es válida"));
    }

    private List<String> rolesVisibles(Usuario usuario) {
        java.util.TreeSet<String> union = new java.util.TreeSet<>(
                usuario.getRoles().stream().map(Rol::getCodigo).toList());
        permisoService.ambitos(usuario.getId()).forEach(ambito -> union.addAll(ambito.roles()));
        return List.copyOf(union);
    }

    private PerfilResponse aRespuesta(Usuario usuario) {
        Persona persona = usuario.getPersona();
        return new PerfilResponse(
                usuario.getId(),
                usuario.getCorreo(),
                nombreCompleto(persona),
                persona.getTipoDocumento().getCodigo(),
                persona.getNumeroDocumento(),
                persona.getNombres(),
                persona.getApellidoPaterno(),
                persona.getApellidoMaterno(),
                persona.getRazonSocial(),
                persona.getRepresentanteLegal(),
                persona.getCorreoPersonal(),
                persona.getCelular(),
                persona.getTelefonoFijo(),
                persona.getSexo(),
                persona.getEstadoCivil(),
                persona.getFechaNacimiento(),
                persona.getDireccion(),
                persona.getDistrito(),
                persona.getProvincia(),
                persona.getDepartamento(),
                persona.getReferencia(),
                usuario.getPerfilInstitucional() == null ? null : usuario.getPerfilInstitucional().name(),
                usuario.getOrganizacion() == null ? null : usuario.getOrganizacion().getNombre(),
                rolesVisibles(usuario),
                usuario.getCreadoEn());
    }

    private SesionResponse aSesion(Sesion sesion, boolean actual) {
        String ua = sesion.getUserAgent();
        return new SesionResponse(
                sesion.getId(),
                dispositivo(ua),
                sistemaOperativo(ua),
                navegador(ua),
                sesion.getIp(),
                UBICACION,
                sesion.getUltimoUso() == null ? sesion.getEmitidoEn() : sesion.getUltimoUso(),
                sesion.getEmitidoEn(),
                sesion.getExpiraEn(),
                actual,
                sesion.isRevocado());
    }

    private String nombreCompleto(Persona persona) {
        if (persona.getTipo() == TipoPersona.JURIDICA) {
            return persona.getRazonSocial();
        }
        if (persona.getApellidoPaterno() != null || persona.getApellidoMaterno() != null) {
            return String.join(" ", nvl(persona.getNombres()), nvl(persona.getApellidoPaterno()),
                    nvl(persona.getApellidoMaterno())).trim().replaceAll("\\s+", " ");
        }
        return String.join(" ", nvl(persona.getNombres()), nvl(persona.getApellidos())).trim();
    }

    private String limpiar(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    private String nvl(String valor) {
        return valor == null ? "" : valor;
    }

    static String dispositivo(String ua) {
        if (ua == null) {
            return "Dispositivo";
        }
        String u = ua.toLowerCase(Locale.ROOT);
        if (u.contains("ipad") || u.contains("tablet")) {
            return "Tablet";
        }
        if (u.contains("mobile") || u.contains("android") || u.contains("iphone")) {
            return "Móvil";
        }
        return "Escritorio";
    }

    static String sistemaOperativo(String ua) {
        if (ua == null) {
            return "Desconocido";
        }
        String u = ua.toLowerCase(Locale.ROOT);
        if (u.contains("windows")) {
            return "Windows";
        }
        if (u.contains("mac os") || u.contains("macintosh")) {
            return "macOS";
        }
        if (u.contains("android")) {
            return "Android";
        }
        if (u.contains("iphone") || u.contains("ipad") || u.contains("ios")) {
            return "iOS";
        }
        if (u.contains("linux")) {
            return "Linux";
        }
        return "Desconocido";
    }

    static String navegador(String ua) {
        if (ua == null) {
            return "Navegador";
        }
        String u = ua.toLowerCase(Locale.ROOT);
        if (u.contains("edg")) {
            return "Edge";
        }
        if (u.contains("chrome") || u.contains("crios")) {
            return "Chrome";
        }
        if (u.contains("firefox") || u.contains("fxios")) {
            return "Firefox";
        }
        if (u.contains("safari")) {
            return "Safari";
        }
        return "Navegador";
    }
}

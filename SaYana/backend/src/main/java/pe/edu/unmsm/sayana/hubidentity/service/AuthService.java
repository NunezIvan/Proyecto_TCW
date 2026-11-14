package pe.edu.unmsm.sayana.hubidentity.service;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import pe.edu.unmsm.sayana.hubidentity.domain.Auditoria;
import pe.edu.unmsm.sayana.hubidentity.domain.Organizacion;
import pe.edu.unmsm.sayana.hubidentity.domain.Persona;
import pe.edu.unmsm.sayana.hubidentity.domain.Rol;
import pe.edu.unmsm.sayana.hubidentity.domain.Sesion;
import pe.edu.unmsm.sayana.hubidentity.domain.TipoDocumento;
import pe.edu.unmsm.sayana.hubidentity.domain.TipoPersona;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.dto.AmbitoResumen;
import pe.edu.unmsm.sayana.hubidentity.dto.AuthResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.LoginRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.RegistroLegalRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.RegistroNaturalRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.UsuarioResumen;
import pe.edu.unmsm.sayana.hubidentity.repository.AuditoriaRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.OrganizacionRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.PersonaRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.RolRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.SesionRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.TipoDocumentoRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.hubidentity.security.JwtService;
import pe.edu.unmsm.sayana.hubidentity.validation.DocumentoValidator;
import pe.edu.unmsm.sayana.shared.error.ApiException;
import pe.edu.unmsm.sayana.shared.security.PermisoService;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final RolRepository rolRepository;
    private final OrganizacionRepository organizacionRepository;
    private final SesionRepository sesionRepository;
    private final AuditoriaRepository auditoriaRepository;
    private final DocumentoValidator documentoValidator;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final PermisoService permisoService;

    @Transactional
    public AuthResponse registrarNatural(RegistroNaturalRequest request) {
        String errorDni = documentoValidator.validarDni(request.dni());
        if (errorDni != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "DNI_INVALIDO", errorDni);
        }
        String correo = normalizar(request.correo());
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ApiException(HttpStatus.CONFLICT, "CORREO_DUPLICADO", "El correo ya está registrado");
        }
        TipoDocumento tipoDni = tipoDocumento("DNI");
        if (personaRepository.existsByTipoDocumentoIdAndNumeroDocumento(tipoDni.getId(), request.dni())) {
            throw new ApiException(HttpStatus.CONFLICT, "DOCUMENTO_DUPLICADO", "El DNI ya está registrado");
        }

        Persona persona = new Persona();
        persona.setTipo(TipoPersona.NATURAL);
        persona.setTipoDocumento(tipoDni);
        persona.setNumeroDocumento(request.dni());
        persona.setNombres(request.nombres().trim());
        persona.setApellidos(request.apellidos().trim());
        persona.setCorreo(correo);
        persona.setTelefono(request.telefono());
        personaRepository.save(persona);

        Usuario usuario = crearUsuario(persona, correo, request.password(), null, null, "SOLICITANTE");
        auditar(usuario, "REGISTRO_NATURAL", "usuario", usuario.getId());
        return emitirSesion(usuario);
    }

    @Transactional
    public AuthResponse registrarLegal(RegistroLegalRequest request) {
        String errorRuc = documentoValidator.validarRuc(request.ruc());
        if (errorRuc != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "RUC_INVALIDO", errorRuc);
        }
        if (!request.ruc().startsWith("20")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "RUC_NO_JURIDICO",
                    "El registro de persona jurídica requiere un RUC que inicie con 20");
        }
        String correo = normalizar(request.correo());
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ApiException(HttpStatus.CONFLICT, "CORREO_DUPLICADO", "El correo ya está registrado");
        }
        TipoDocumento tipoRuc = tipoDocumento("RUC");
        if (personaRepository.existsByTipoDocumentoIdAndNumeroDocumento(tipoRuc.getId(), request.ruc())) {
            throw new ApiException(HttpStatus.CONFLICT, "DOCUMENTO_DUPLICADO", "El RUC ya está registrado");
        }

        Persona persona = new Persona();
        persona.setTipo(TipoPersona.JURIDICA);
        persona.setTipoDocumento(tipoRuc);
        persona.setNumeroDocumento(request.ruc());
        persona.setRazonSocial(request.razonSocial().trim());
        persona.setRepresentanteLegal(request.representante().trim());
        persona.setCorreo(correo);
        persona.setTelefono(request.telefono());
        personaRepository.save(persona);

        Organizacion organizacion = new Organizacion();
        organizacion.setPersonaJuridica(persona);
        organizacion.setNombre(request.razonSocial().trim());
        organizacion.setTipo("EMPRESA");
        organizacionRepository.save(organizacion);

        Usuario usuario = crearUsuario(persona, correo, request.password(), null, organizacion, "SOLICITANTE");
        auditar(usuario, "REGISTRO_LEGAL", "usuario", usuario.getId());
        return emitirSesion(usuario);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(normalizar(request.correo()))
                .orElseThrow(() -> credencialesInvalidas());
        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            throw credencialesInvalidas();
        }
        verificarActivo(usuario);
        auditar(usuario, "LOGIN", "usuario", usuario.getId());
        return emitirSesion(usuario);
    }

    @Transactional(readOnly = true)
    public UsuarioResumen usuarioActual(Long usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "NO_AUTENTICADO",
                        "La sesión no es válida"));
        return resumen(usuario);
    }

    private Usuario crearUsuario(Persona persona, String correo, String password,
                                 pe.edu.unmsm.sayana.hubidentity.domain.PerfilInstitucional perfil,
                                 Organizacion organizacion, String rolCodigo) {
        Rol rol = rolRepository.findByCodigo(rolCodigo)
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "CATALOGO_FALTANTE", "Falta el rol " + rolCodigo));
        Usuario usuario = new Usuario();
        usuario.setPersona(persona);
        usuario.setCorreo(correo);
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuario.setPerfilInstitucional(perfil);
        usuario.setOrganizacion(organizacion);
        usuario.setActivo(true);
        usuario.getRoles().add(rol);
        return usuarioRepository.save(usuario);
    }

    private AuthResponse emitirSesion(Usuario usuario) {
        String jti = UUID.randomUUID().toString();
        String token = jwtService.generarToken(usuario, jti);

        java.time.LocalDateTime ahora = java.time.LocalDateTime.now();
        Sesion sesion = new Sesion();
        sesion.setUsuario(usuario);
        sesion.setTokenJti(jti);
        sesion.setEmitidoEn(ahora);
        sesion.setExpiraEn(jwtService.fechaExpiracion());
        sesion.setUltimoUso(ahora);
        registrarDispositivo(sesion);
        sesionRepository.save(sesion);

        usuario.setUltimoAcceso(ahora);
        usuarioRepository.save(usuario);

        return new AuthResponse(token, "Bearer", jwtService.fechaExpiracion(), resumen(usuario));
    }

    private void registrarDispositivo(Sesion sesion) {
        try {
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes atributos) {
                HttpServletRequest peticion = atributos.getRequest();
                String agente = peticion.getHeader("User-Agent");
                sesion.setUserAgent(agente == null ? null : agente.substring(0, Math.min(agente.length(), 300)));
                String reenviado = peticion.getHeader("X-Forwarded-For");
                sesion.setIp(reenviado != null ? reenviado.split(",")[0].trim() : peticion.getRemoteAddr());
            }
        } catch (RuntimeException ignorado) {
            // sin contexto de petición (por ejemplo, en pruebas)
        }
    }

    private UsuarioResumen resumen(Usuario usuario) {
        Persona persona = usuario.getPersona();
        String nombre = persona.getTipo() == TipoPersona.JURIDICA
                ? persona.getRazonSocial()
                : String.join(" ", persona.getNombres(),
                        persona.getApellidos() == null ? "" : persona.getApellidos()).trim();
        List<String> rolesGlobales = usuario.getRoles().stream().map(Rol::getCodigo).sorted().toList();
        List<AmbitoResumen> ambitos = permisoService.ambitos(usuario.getId()).stream()
                .map(ambito -> new AmbitoResumen(ambito.facultadCodigo(), ambito.facultadNombre(), ambito.roles()))
                .toList();
        java.util.TreeSet<String> union = new java.util.TreeSet<>(rolesGlobales);
        ambitos.forEach(ambito -> union.addAll(ambito.roles()));
        List<String> roles = List.copyOf(union);
        return new UsuarioResumen(
                usuario.getId(),
                usuario.getCorreo(),
                nombre,
                roles,
                rolesGlobales,
                usuario.getPerfilInstitucional() == null ? null : usuario.getPerfilInstitucional().name(),
                usuario.getOrganizacion() == null ? null : usuario.getOrganizacion().getNombre(),
                usuario.getFacultad(),
                usuario.getUnidepCodigo(),
                ambitos);
    }

    private TipoDocumento tipoDocumento(String codigo) {
        return tipoDocumentoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "CATALOGO_FALTANTE", "Falta el tipo de documento " + codigo));
    }

    private void verificarActivo(Usuario usuario) {
        if (!usuario.isActivo()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "CUENTA_INACTIVA", "La cuenta está desactivada");
        }
    }

    private ApiException credencialesInvalidas() {
        return new ApiException(HttpStatus.UNAUTHORIZED, "CREDENCIALES_INVALIDAS", "Credenciales inválidas");
    }

    private void auditar(Usuario usuario, String accion, String entidad, Long entidadId) {
        Auditoria auditoria = new Auditoria();
        auditoria.setUsuarioId(usuario.getId());
        auditoria.setAccion(accion);
        auditoria.setEntidad(entidad);
        auditoria.setEntidadId(String.valueOf(entidadId));
        auditoriaRepository.save(auditoria);
    }

    private String normalizar(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}

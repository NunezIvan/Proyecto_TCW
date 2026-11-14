package pe.edu.unmsm.sayana.hubidentity.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.domain.Facultad;
import pe.edu.unmsm.sayana.hubidentity.domain.Organizacion;
import pe.edu.unmsm.sayana.hubidentity.domain.PerfilInstitucional;
import pe.edu.unmsm.sayana.hubidentity.domain.Persona;
import pe.edu.unmsm.sayana.hubidentity.domain.Rol;
import pe.edu.unmsm.sayana.hubidentity.domain.TipoDocumento;
import pe.edu.unmsm.sayana.hubidentity.domain.TipoPersona;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.domain.UsuarioFacultadRol;
import pe.edu.unmsm.sayana.hubidentity.dto.AmbitoRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.AmbitoResumen;
import pe.edu.unmsm.sayana.hubidentity.dto.UsuarioAdminResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.UsuarioAltaRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.UsuarioEdicionRequest;
import pe.edu.unmsm.sayana.hubidentity.repository.FacultadRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.OrganizacionRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.PersonaRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.RolRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.TipoDocumentoRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioFacultadRolRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;
import pe.edu.unmsm.sayana.shared.security.PermisoService;

@Service
@RequiredArgsConstructor
public class AdminUserService {

    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final RolRepository rolRepository;
    private final OrganizacionRepository organizacionRepository;
    private final UsuarioFacultadRolRepository ambitoRepository;
    private final FacultadRepository facultadRepository;
    private final PermisoService permisoService;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<UsuarioAdminResponse> listar(Long actorId) {
        List<Usuario> usuarios;
        if (permisoService.esAdminGlobal(actorId)) {
            usuarios = usuarioRepository.findAll(Sort.by(Sort.Direction.DESC, "id"));
        } else {
            List<String> facultades = facultadesAdministradas(actorId);
            Set<Long> ids = new HashSet<>();
            usuarioRepository.findByUnidepCodigoIn(facultades).forEach(usuario -> ids.add(usuario.getId()));
            ambitoRepository.findByFacultadCodigoIn(facultades)
                    .forEach(ambito -> ids.add(ambito.getUsuario().getId()));
            usuarios = ids.isEmpty()
                    ? List.of()
                    : usuarioRepository.findAllById(ids).stream()
                            .sorted(Comparator.comparing(Usuario::getId).reversed()).toList();
        }
        return usuarios.stream().map(this::aRespuesta).toList();
    }

    @Transactional
    public UsuarioAdminResponse alta(Long actorId, UsuarioAltaRequest request) {
        boolean global = permisoService.esAdminGlobal(actorId);
        List<String> administradas = facultadesAdministradas(actorId);

        String correo = request.correo().trim().toLowerCase(Locale.ROOT);
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new ApiException(HttpStatus.CONFLICT, "CORREO_DUPLICADO", "El correo ya está registrado");
        }
        TipoDocumento tipoDocumento = tipoDocumentoRepository
                .findByCodigo(request.tipoDocumento().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "TIPO_DOCUMENTO_INVALIDO",
                        "El tipo de documento no existe"));
        if (personaRepository.existsByTipoDocumentoIdAndNumeroDocumento(tipoDocumento.getId(),
                request.numeroDocumento().trim())) {
            throw new ApiException(HttpStatus.CONFLICT, "DOCUMENTO_DUPLICADO", "El documento ya está registrado");
        }

        boolean juridica = tipoDocumento.getCodigo().equals("RUC");
        if (juridica && (request.razonSocial() == null || request.razonSocial().isBlank())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "RAZON_SOCIAL_REQUERIDA",
                    "La razón social es obligatoria para personas jurídicas");
        }
        if (!juridica && (request.nombres() == null || request.nombres().isBlank())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "NOMBRES_REQUERIDOS",
                    "Los nombres son obligatorios para personas naturales");
        }

        Facultad home = resolverHome(actorId, global, administradas, request.facultadCodigo());
        String rolGlobal = request.rol() == null ? "" : request.rol().trim().toUpperCase(Locale.ROOT);
        if (!global && !rolGlobal.isBlank()) {
            throw sinPermiso();
        }
        List<AmbitoRequest> ambitos = request.ambitos();
        if (!global && ambitos == null && home != null) {
            ambitos = List.of(new AmbitoRequest(home.getCodigo(), PermisoService.SOLICITANTE));
        }

        Persona persona = new Persona();
        persona.setTipo(juridica ? TipoPersona.JURIDICA : TipoPersona.NATURAL);
        persona.setTipoDocumento(tipoDocumento);
        persona.setNumeroDocumento(request.numeroDocumento().trim());
        persona.setCorreo(correo);
        if (juridica) {
            persona.setRazonSocial(request.razonSocial().trim());
            persona.setRepresentanteLegal(request.representante());
        } else {
            persona.setNombres(request.nombres().trim());
            persona.setApellidos(request.apellidos());
        }
        personaRepository.save(persona);

        Organizacion organizacion = null;
        if (juridica) {
            organizacion = new Organizacion();
            organizacion.setPersonaJuridica(persona);
            organizacion.setNombre(request.razonSocial().trim());
            organizacion.setTipo("EMPRESA");
            organizacionRepository.save(organizacion);
        }

        Usuario usuario = new Usuario();
        usuario.setPersona(persona);
        usuario.setCorreo(correo);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setPerfilInstitucional(parsearPerfil(request.perfil()));
        usuario.setOrganizacion(organizacion);
        usuario.setActivo(true);
        aplicarHome(usuario, home);
        if (!rolGlobal.isBlank()) {
            usuario.getRoles().add(rol(rolGlobal));
        } else if ((ambitos == null || ambitos.isEmpty())) {
            usuario.getRoles().add(rol(PermisoService.SOLICITANTE));
        }
        usuarioRepository.save(usuario);

        aplicarAmbitos(usuario, ambitos, global, administradas, false);
        return aRespuesta(usuario);
    }

    @Transactional
    public UsuarioAdminResponse editar(Long actorId, Long id, UsuarioEdicionRequest request) {
        boolean global = permisoService.esAdminGlobal(actorId);
        List<String> administradas = facultadesAdministradas(actorId);
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USUARIO_NO_ENCONTRADO",
                        "El usuario no existe"));
        if (!global && !enAlcance(usuario, administradas)) {
            throw sinPermiso();
        }
        String correo = request.correo().trim().toLowerCase(Locale.ROOT);
        usuarioRepository.findByCorreoIgnoreCase(correo)
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new ApiException(HttpStatus.CONFLICT, "CORREO_DUPLICADO", "El correo ya está registrado");
                });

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
            persona.setNombres(request.nombres());
            persona.setApellidos(request.apellidos());
        }
        personaRepository.save(persona);

        usuario.setCorreo(correo);
        usuario.setPerfilInstitucional(parsearPerfil(request.perfil()));
        if (global) {
            if (request.rol() != null) {
                String rolGlobal = request.rol().trim().toUpperCase(Locale.ROOT);
                usuario.getRoles().clear();
                if (!rolGlobal.isBlank()) {
                    usuario.getRoles().add(rol(rolGlobal));
                }
            }
            if (request.facultadCodigo() != null) {
                aplicarHome(usuario, resolverHome(actorId, true, administradas, request.facultadCodigo()));
            }
        }
        usuarioRepository.save(usuario);
        aplicarAmbitos(usuario, request.ambitos(), global, administradas, true);
        return aRespuesta(usuario);
    }

    @Transactional
    public UsuarioAdminResponse cambiarEstado(Long actorId, Long id, boolean activo) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USUARIO_NO_ENCONTRADO",
                        "El usuario no existe"));
        boolean global = permisoService.esAdminGlobal(actorId);
        if (!global && !enAlcance(usuario, facultadesAdministradas(actorId))) {
            throw sinPermiso();
        }
        if (!activo && usuario.getId().equals(actorId)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "AUTO_DESACTIVACION",
                    "No puedes desactivar tu propia cuenta");
        }
        usuario.setActivo(activo);
        usuarioRepository.save(usuario);
        return aRespuesta(usuario);
    }

    /** Facultades que el actor puede administrar (global: todas; acotado: las suyas). */
    private List<String> facultadesAdministradas(Long actorId) {
        if (permisoService.esAdminGlobal(actorId)) {
            return facultadRepository.findAllByOrderByOrdenAsc().stream().map(Facultad::getCodigo).toList();
        }
        List<String> administradas = permisoService.facultadesAdministradas(actorId);
        if (administradas.isEmpty()) {
            throw sinPermiso();
        }
        return administradas;
    }

    private Facultad resolverHome(Long actorId, boolean global, List<String> administradas, String codigo) {
        if (codigo != null && !codigo.isBlank()) {
            Facultad facultad = facultad(codigo);
            if (!global && !administradas.contains(facultad.getCodigo())) {
                throw sinPermiso();
            }
            return facultad;
        }
        if (global) {
            return null;
        }
        return facultad(administradas.get(0));
    }

    private void aplicarHome(Usuario usuario, Facultad facultad) {
        usuario.setFacultad(facultad == null ? null : facultad.getNombre());
        usuario.setUnidepCodigo(facultad == null ? null : facultad.getCodigo());
    }

    private void aplicarAmbitos(Usuario usuario, List<AmbitoRequest> ambitos, boolean global,
            List<String> administradas, boolean reemplazar) {
        if (ambitos == null) {
            return;
        }
        List<UsuarioFacultadRol> nuevos = new ArrayList<>();
        Set<String> vistos = new HashSet<>();
        for (AmbitoRequest item : ambitos) {
            Facultad facultad = facultad(item.facultadCodigo());
            String rolCodigo = item.rol().trim().toUpperCase(Locale.ROOT);
            if (!global) {
                if (!administradas.contains(facultad.getCodigo())
                        || PermisoService.ADMINISTRADOR.equals(rolCodigo)) {
                    throw sinPermiso();
                }
            }
            Rol rol = rol(rolCodigo);
            if (!vistos.add(facultad.getCodigo() + "|" + rol.getCodigo())) {
                continue;
            }
            UsuarioFacultadRol nuevo = new UsuarioFacultadRol();
            nuevo.setUsuario(usuario);
            nuevo.setFacultad(facultad);
            nuevo.setRol(rol);
            nuevos.add(nuevo);
        }
        if (reemplazar) {
            if (global) {
                ambitoRepository.deleteByUsuarioId(usuario.getId());
            } else {
                for (UsuarioFacultadRol existente : ambitoRepository.ambitosDe(usuario.getId())) {
                    if (administradas.contains(existente.getFacultad().getCodigo())) {
                        ambitoRepository.delete(existente);
                    }
                }
            }
            ambitoRepository.flush();
        }
        ambitoRepository.saveAll(nuevos);
    }

    private boolean enAlcance(Usuario usuario, List<String> facultades) {
        if (usuario.getUnidepCodigo() != null && facultades.contains(usuario.getUnidepCodigo())) {
            return true;
        }
        return permisoService.ambitos(usuario.getId()).stream()
                .anyMatch(ambito -> facultades.contains(ambito.facultadCodigo()));
    }

    private Facultad facultad(String codigo) {
        return facultadRepository.findByCodigo(codigo.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "FACULTAD_INVALIDA",
                        "La facultad no existe"));
    }

    private Rol rol(String codigo) {
        return rolRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "ROL_INVALIDO", "El rol no existe"));
    }

    private PerfilInstitucional parsearPerfil(String perfil) {
        if (perfil == null || perfil.isBlank()) {
            return null;
        }
        try {
            return PerfilInstitucional.valueOf(perfil.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PERFIL_INVALIDO", "El perfil institucional no existe");
        }
    }

    private ApiException sinPermiso() {
        return new ApiException(HttpStatus.FORBIDDEN, "SIN_PERMISO",
                "No puedes gestionar usuarios fuera de tu facultad");
    }

    private UsuarioAdminResponse aRespuesta(Usuario usuario) {
        Persona persona = usuario.getPersona();
        String nombre = persona.getTipo() == TipoPersona.JURIDICA
                ? persona.getRazonSocial()
                : String.join(" ", persona.getNombres(),
                        persona.getApellidos() == null ? "" : persona.getApellidos()).trim();
        List<AmbitoResumen> ambitos = permisoService.ambitos(usuario.getId()).stream()
                .map(ambito -> new AmbitoResumen(ambito.facultadCodigo(), ambito.facultadNombre(), ambito.roles()))
                .toList();
        return new UsuarioAdminResponse(
                usuario.getId(),
                nombre,
                usuario.getCorreo(),
                persona.getTipoDocumento().getCodigo(),
                persona.getNumeroDocumento(),
                usuario.getRoles().stream().map(Rol::getCodigo).sorted().toList(),
                usuario.getPerfilInstitucional() == null ? null : usuario.getPerfilInstitucional().name(),
                usuario.getOrganizacion() == null ? null : usuario.getOrganizacion().getNombre(),
                usuario.getUnidepCodigo(),
                usuario.getFacultad(),
                ambitos,
                usuario.isActivo(),
                usuario.getCreadoEn());
    }
}

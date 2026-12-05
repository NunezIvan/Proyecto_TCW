package pe.edu.unmsm.sayana.shared.resenas.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.domain.Facultad;
import pe.edu.unmsm.sayana.hubidentity.domain.Persona;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.repository.FacultadRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.kancha.domain.KanchaIncidencia;
import pe.edu.unmsm.sayana.kancha.domain.KanchaReserva;
import pe.edu.unmsm.sayana.kancha.repository.KanchaIncidenciaRepository;
import pe.edu.unmsm.sayana.kancha.repository.KanchaReservaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitud;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;
import pe.edu.unmsm.sayana.shared.resenas.domain.Resena;
import pe.edu.unmsm.sayana.shared.resenas.dto.*;
import pe.edu.unmsm.sayana.shared.resenas.repository.ResenaRepository;
import pe.edu.unmsm.sayana.shared.security.PermisoService;

@Service
public class ResenaService {
    private static final Set<String> MODULOS = Set.of("KIPU", "KANCHA");
    private static final Set<String> TIPOS = Set.of("SOLICITUD", "RESERVA", "INCIDENCIA");

    private final ResenaRepository resenas;
    private final KipuSolicitudRepository solicitudes;
    private final KanchaReservaRepository reservas;
    private final KanchaIncidenciaRepository incidencias;
    private final UsuarioRepository usuarios;
    private final FacultadRepository facultades;
    private final PermisoService permisoService;

    public ResenaService(ResenaRepository resenas, KipuSolicitudRepository solicitudes,
            KanchaReservaRepository reservas, KanchaIncidenciaRepository incidencias,
            UsuarioRepository usuarios, FacultadRepository facultades, PermisoService permisoService) {
        this.resenas = resenas;
        this.solicitudes = solicitudes;
        this.reservas = reservas;
        this.incidencias = incidencias;
        this.usuarios = usuarios;
        this.facultades = facultades;
        this.permisoService = permisoService;
    }

    @Transactional(readOnly = true)
    public ResenaResumenResponse resumen(String modulo, String tipo, Long referenciaId, Long usuarioId) {
        validarDestino(modulo, tipo, referenciaId);
        if (!puedeVer(usuarioId, modulo, tipo, referenciaId)) {
            throw sinPermiso();
        }
        List<Resena> todas = resenas.findByModuloAndTipoAndReferenciaIdOrderByCreadoEnDesc(modulo, tipo, referenciaId);
        double promedio = todas.stream().mapToInt(Resena::getCalificacion).average().orElse(0.0);
        ResenaResponse mia = todas.stream().filter(r -> r.getUsuarioId().equals(usuarioId)).findFirst().map(this::aResponse).orElse(null);
        return new ResenaResumenResponse(Math.round(promedio * 10.0) / 10.0, todas.size(), mia,
            todas.stream().map(this::aResponse).toList());
    }

    /**
     * Lectura consolidada para el staff. El técnico ve todas las reseñas de su facultad;
     * supervisores y administradores mantienen el ámbito que ya usan en su bandeja.
     */
    @Transactional(readOnly = true)
    public ResenaBandejaResponse bandeja(Long actorId, String modulo, String tipo, String facultadSolicitada,
            LocalDate desde, LocalDate hasta, String q) {
        String mod = modulo == null ? "" : modulo.trim().toUpperCase(Locale.ROOT);
        if (!MODULOS.contains(mod)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "DESTINO_INVALIDO", "Módulo de reseña inválido");
        }
        String tipoFiltro = tipo == null || tipo.isBlank() || "TODOS".equalsIgnoreCase(tipo)
                ? null : tipo.trim().toUpperCase(Locale.ROOT);
        if (tipoFiltro != null && !TIPOS.contains(tipoFiltro)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "DESTINO_INVALIDO", "Tipo de reseña inválido");
        }
        String facultad = permisoService.facultadEfectiva(actorId, facultadSolicitada);
        if (facultad == null && !permisoService.esAdminGlobal(actorId)) {
            throw sinPermiso();
        }
        if (facultad != null && !puedeAtender(actorId, mod, facultad)) {
            throw sinPermiso();
        }
        Set<String> facultades = facultad == null
                ? Set.copyOf(permisoService.facultadesVisibles(actorId))
                : Set.of(facultad);

        List<Resena> todas = desde == null && hasta == null
                ? resenas.findByModuloOrderByCreadoEnDesc(mod)
                : resenas.findByModuloAndCreadoEnBetweenOrderByCreadoEnDesc(mod,
                        (desde == null ? LocalDate.now().minusDays(30) : desde).atStartOfDay(),
                        (hasta == null ? LocalDate.now() : hasta).plusDays(1).atStartOfDay());

        String texto = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
        List<ResenaBandejaResponse.Item> items = todas.stream()
                .filter(r -> tipoFiltro == null || tipoFiltro.equals(r.getTipo()))
                .map(this::aItem)
                .filter(Objects::nonNull)
                .filter(item -> facultades.isEmpty() || facultades.contains(item.facultadCodigo()))
                .filter(item -> texto.isEmpty() || coincide(item, texto))
                .toList();

        Map<Integer, Long> distribucion = new LinkedHashMap<>();
        for (int i = 1; i <= 5; i++) {
            distribucion.put(i, 0L);
        }
        for (ResenaBandejaResponse.Item item : items) {
            distribucion.merge(item.calificacion(), 1L, Long::sum);
        }
        double promedio = items.stream().mapToInt(ResenaBandejaResponse.Item::calificacion).average().orElse(0);
        return new ResenaBandejaResponse(mod, items.size(), Math.round(promedio * 10.0) / 10.0,
                distribucion, items);
    }

    @Transactional
    public ResenaResponse guardar(Long usuarioId, ResenaRequest req) {
        validarDestino(req.modulo(), req.tipo(), req.referenciaId());
        validarSolicitante(usuarioId, req.tipo(), req.referenciaId());
        validarTerminal(req.modulo(), req.tipo(), req.referenciaId());
        Resena r = resenas.findByModuloAndTipoAndReferenciaIdAndUsuarioId(
            req.modulo(), req.tipo(), req.referenciaId(), usuarioId).orElseGet(Resena::new);
        r.setModulo(req.modulo());
        r.setTipo(req.tipo());
        r.setReferenciaId(req.referenciaId());
        r.setUsuarioId(usuarioId);
        r.setCalificacion(req.calificacion());
        r.setComentario(req.comentario() == null ? null : req.comentario().trim());
        return aResponse(resenas.save(r));
    }

    private void validarDestino(String modulo, String tipo, Long referenciaId) {
        if (!MODULOS.contains(modulo) || !TIPOS.contains(tipo) || referenciaId == null || referenciaId <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "DESTINO_INVALIDO", "Destino de reseña inválido");
        }
        boolean parValido = (modulo.equals("KIPU") && tipo.equals("SOLICITUD"))
            || (modulo.equals("KANCHA") && (tipo.equals("RESERVA") || tipo.equals("INCIDENCIA")));
        if (!parValido) throw new ApiException(HttpStatus.BAD_REQUEST, "DESTINO_INVALIDO", "Combinación módulo/tipo inválida");
    }

    private void validarSolicitante(Long usuarioId, String tipo, Long referenciaId) {
        Long propietario = propietario(tipo, referenciaId);
        if (propietario == null || !propietario.equals(usuarioId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "SIN_PERMISO",
                "Solo quien registró el trámite puede dejar una reseña");
        }
    }

    private boolean puedeVer(Long usuarioId, String modulo, String tipo, Long referenciaId) {
        Long propietario = propietario(tipo, referenciaId);
        if (propietario != null && propietario.equals(usuarioId)) {
            return true;
        }
        String facultad = facultadReferencia(tipo, referenciaId);
        return facultad != null && puedeAtender(usuarioId, modulo, facultad);
    }

    private Long propietario(String tipo, Long referenciaId) {
        return switch (tipo) {
            case "SOLICITUD" -> solicitudes.findById(referenciaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", "Solicitud no encontrada")).getUsuarioId();
            case "RESERVA" -> reservas.findById(referenciaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", "Reserva no encontrada")).getUsuarioId();
            case "INCIDENCIA" -> incidencias.findById(referenciaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", "Incidencia no encontrada")).getUsuarioId();
            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "DESTINO_INVALIDO", "Tipo inválido");
        };
    }

    private String facultadReferencia(String tipo, Long referenciaId) {
        return switch (tipo) {
            case "SOLICITUD" -> solicitudes.findById(referenciaId)
                .map(KipuSolicitud::getFacultadCodigo).orElse(null);
            case "RESERVA" -> reservas.findById(referenciaId)
                .map(KanchaReserva::getFacultadCodigo).orElse(null);
            case "INCIDENCIA" -> incidencias.findById(referenciaId)
                .map(KanchaIncidencia::getFacultadCodigo).orElse(null);
            default -> null;
        };
    }

    private void validarTerminal(String modulo, String tipo, Long referenciaId) {
        String estado = switch (tipo) {
            case "SOLICITUD" -> solicitudes.findById(referenciaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", "Solicitud no encontrada")).getEstado();
            case "RESERVA" -> reservas.findById(referenciaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", "Reserva no encontrada")).getEstado();
            case "INCIDENCIA" -> incidencias.findById(referenciaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", "Incidencia no encontrada")).getEstado();
            default -> throw new ApiException(HttpStatus.BAD_REQUEST, "DESTINO_INVALIDO", "Tipo inválido");
        };
        boolean terminal = switch (tipo) {
            case "SOLICITUD" -> estado.equals("APROBADO") || estado.equals("RECHAZADO");
            case "RESERVA" -> estado.equals("APROBADA");
            case "INCIDENCIA" -> estado.equals("RESUELTO") || estado.equals("CERRADO");
            default -> false;
        };
        if (!terminal) throw new ApiException(HttpStatus.BAD_REQUEST, "FLUJO_NO_TERMINADO", "Solo puedes reseñar cuando el flujo terminó");
    }

    private boolean puedeAtender(Long actorId, String modulo, String facultad) {
        return "KIPU".equals(modulo)
                ? permisoService.puedeAtenderKipu(actorId, facultad)
                : permisoService.puedeAtenderKancha(actorId, facultad);
    }

    private ResenaBandejaResponse.Item aItem(Resena resena) {
        return switch (resena.getTipo()) {
            case "SOLICITUD" -> {
                KipuSolicitud solicitud = solicitudes.findById(resena.getReferenciaId()).orElse(null);
                yield solicitud == null ? null : new ResenaBandejaResponse.Item(resena.getId(), resena.getTipo(),
                        solicitud.getId(), solicitud.getCodigo(), recortar(solicitud.getAsunto()),
                        solicitud.getEstado(), nombreUsuario(resena.getUsuarioId()), resena.getCalificacion(),
                        resena.getComentario(), solicitud.getFacultadCodigo(),
                        nombreFacultad(solicitud.getFacultadCodigo()), resena.getCreadoEn());
            }
            case "RESERVA" -> {
                KanchaReserva reserva = reservas.findById(resena.getReferenciaId()).orElse(null);
                yield reserva == null ? null : new ResenaBandejaResponse.Item(resena.getId(), resena.getTipo(),
                        reserva.getId(), reserva.getCodigo(), recortar(reserva.getMotivo()),
                        reserva.getEstado(), nombreUsuario(resena.getUsuarioId()), resena.getCalificacion(),
                        resena.getComentario(), reserva.getFacultadCodigo(),
                        nombreFacultad(reserva.getFacultadCodigo()), resena.getCreadoEn());
            }
            case "INCIDENCIA" -> {
                KanchaIncidencia incidencia = incidencias.findById(resena.getReferenciaId()).orElse(null);
                yield incidencia == null ? null : new ResenaBandejaResponse.Item(resena.getId(), resena.getTipo(),
                        incidencia.getId(), incidencia.getCodigo(), recortar(incidencia.getDescripcion()),
                        incidencia.getEstado(), nombreUsuario(resena.getUsuarioId()), resena.getCalificacion(),
                        resena.getComentario(), incidencia.getFacultadCodigo(),
                        nombreFacultad(incidencia.getFacultadCodigo()), resena.getCreadoEn());
            }
            default -> null;
        };
    }

    private boolean coincide(ResenaBandejaResponse.Item item, String texto) {
        String contenido = String.join(" ",
                item.referenciaCodigo() == null ? "" : item.referenciaCodigo(),
                item.referenciaTitulo() == null ? "" : item.referenciaTitulo(),
                item.usuarioNombre() == null ? "" : item.usuarioNombre(),
                item.comentario() == null ? "" : item.comentario());
        return contenido.toLowerCase(Locale.ROOT).contains(texto);
    }

    private String recortar(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim();
        return limpio.length() > 160 ? limpio.substring(0, 157) + "..." : limpio;
    }

    private String nombreFacultad(String codigo) {
        return facultades.findByCodigo(codigo).map(Facultad::getNombre).orElse(codigo);
    }

    private String nombreUsuario(Long usuarioId) {
        if (usuarioId == null) {
            return null;
        }
        Usuario usuario = usuarios.findById(usuarioId).orElse(null);
        if (usuario == null || usuario.getPersona() == null) {
            return null;
        }
        Persona persona = usuario.getPersona();
        String nombre = ((persona.getNombres() == null ? "" : persona.getNombres()) + " "
                + (persona.getApellidos() == null ? "" : persona.getApellidos())).trim();
        return nombre.isBlank() ? null : nombre;
    }

    private ResenaResponse aResponse(Resena r) {
        return new ResenaResponse(r.getId(), r.getModulo(), r.getTipo(), r.getReferenciaId(),
            r.getUsuarioId(), nombreUsuario(r.getUsuarioId()), r.getCalificacion(), r.getComentario(), r.getCreadoEn());
    }

    private ApiException sinPermiso() {
        return new ApiException(HttpStatus.FORBIDDEN, "SIN_PERMISO",
                "No tienes acceso a las reseñas de esta facultad");
    }
}

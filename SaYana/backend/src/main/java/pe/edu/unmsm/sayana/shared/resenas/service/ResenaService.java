package pe.edu.unmsm.sayana.shared.resenas.service;

import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.kancha.repository.KanchaIncidenciaRepository;
import pe.edu.unmsm.sayana.kancha.repository.KanchaReservaRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;
import pe.edu.unmsm.sayana.shared.resenas.domain.Resena;
import pe.edu.unmsm.sayana.shared.resenas.dto.*;
import pe.edu.unmsm.sayana.shared.resenas.repository.ResenaRepository;

@Service
public class ResenaService {
    private static final Set<String> MODULOS = Set.of("KIPU", "KANCHA");
    private static final Set<String> TIPOS = Set.of("SOLICITUD", "RESERVA", "INCIDENCIA");

    private final ResenaRepository resenas;
    private final KipuSolicitudRepository solicitudes;
    private final KanchaReservaRepository reservas;
    private final KanchaIncidenciaRepository incidencias;

    public ResenaService(ResenaRepository resenas, KipuSolicitudRepository solicitudes,
            KanchaReservaRepository reservas, KanchaIncidenciaRepository incidencias) {
        this.resenas = resenas;
        this.solicitudes = solicitudes;
        this.reservas = reservas;
        this.incidencias = incidencias;
    }

    @Transactional(readOnly = true)
    public ResenaResumenResponse resumen(String modulo, String tipo, Long referenciaId, Long usuarioId) {
        validarDestino(modulo, tipo, referenciaId);
        List<Resena> todas = resenas.findByModuloAndTipoAndReferenciaIdOrderByCreadoEnDesc(modulo, tipo, referenciaId);
        double promedio = todas.stream().mapToInt(Resena::getCalificacion).average().orElse(0.0);
        ResenaResponse mia = todas.stream().filter(r -> r.getUsuarioId().equals(usuarioId)).findFirst().map(this::aResponse).orElse(null);
        return new ResenaResumenResponse(Math.round(promedio * 10.0) / 10.0, todas.size(), mia,
            todas.stream().map(this::aResponse).toList());
    }

    @Transactional
    public ResenaResponse guardar(Long usuarioId, ResenaRequest req) {
        validarDestino(req.modulo(), req.tipo(), req.referenciaId());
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

    private ResenaResponse aResponse(Resena r) {
        return new ResenaResponse(r.getId(), r.getModulo(), r.getTipo(), r.getReferenciaId(),
            r.getUsuarioId(), null, r.getCalificacion(), r.getComentario(), r.getCreadoEn());
    }
}

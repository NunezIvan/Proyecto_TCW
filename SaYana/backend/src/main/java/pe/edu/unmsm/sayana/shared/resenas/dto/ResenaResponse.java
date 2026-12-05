package pe.edu.unmsm.sayana.shared.resenas.dto;

import java.time.LocalDateTime;

public record ResenaResponse(Long id, String modulo, String tipo, Long referenciaId,
    Long usuarioId, String usuarioNombre, Integer calificacion, String comentario, LocalDateTime creadoEn) {}

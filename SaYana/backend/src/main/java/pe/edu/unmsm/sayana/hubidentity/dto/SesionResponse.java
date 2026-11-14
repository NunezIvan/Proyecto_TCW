package pe.edu.unmsm.sayana.hubidentity.dto;

import java.time.LocalDateTime;

public record SesionResponse(
        Long id,
        String dispositivo,
        String sistemaOperativo,
        String navegador,
        String ip,
        String ubicacion,
        LocalDateTime ultimoUso,
        LocalDateTime emitidoEn,
        LocalDateTime expiraEn,
        boolean actual,
        boolean revocada) {
}

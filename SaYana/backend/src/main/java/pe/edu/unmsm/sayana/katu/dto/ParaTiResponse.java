package pe.edu.unmsm.sayana.katu.dto;

import java.util.List;

public record ParaTiResponse(
        String nombre,
        String facultad,
        List<ServicioResponse> recomendados,
        List<ServicioResponse> populares,
        List<ServicioResponse> resultados,
        List<PackResponse> packs) {
}

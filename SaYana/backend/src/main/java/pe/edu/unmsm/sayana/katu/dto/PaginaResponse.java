package pe.edu.unmsm.sayana.katu.dto;

import java.util.List;

public record PaginaResponse<T>(
        List<T> contenido,
        long total,
        int pagina,
        int tamano,
        int totalPaginas) {
}

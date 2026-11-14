package pe.edu.unmsm.sayana.hubidentity.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.dto.CatalogoItemResponse;
import pe.edu.unmsm.sayana.hubidentity.repository.RolRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.TipoDocumentoRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;

@Service
@RequiredArgsConstructor
public class CatalogoService {

    public static final String TIPO_DOCUMENTO = "tipo-documento";
    public static final String ROL = "rol";

    private final TipoDocumentoRepository tipoDocumentoRepository;
    private final RolRepository rolRepository;

    @Transactional(readOnly = true)
    public List<CatalogoItemResponse> listar(String catalogo) {
        return switch (catalogo) {
            case TIPO_DOCUMENTO -> tipoDocumentoRepository.findAll().stream()
                    .map(t -> new CatalogoItemResponse(t.getId(), t.getCodigo(), t.getNombre(), null, t.isActivo()))
                    .toList();
            case ROL -> rolRepository.findAll().stream()
                    .map(r -> new CatalogoItemResponse(r.getId(), r.getCodigo(), r.getNombre(), r.getDescripcion(),
                            r.isActivo()))
                    .toList();
            default -> throw new ApiException(HttpStatus.NOT_FOUND, "CATALOGO_DESCONOCIDO",
                    "El catálogo solicitado no existe");
        };
    }
}

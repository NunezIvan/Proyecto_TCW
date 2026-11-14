package pe.edu.unmsm.sayana.hubidentity.service;

import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.domain.Facultad;
import pe.edu.unmsm.sayana.hubidentity.dto.FacultadRequest;
import pe.edu.unmsm.sayana.hubidentity.dto.FacultadResponse;
import pe.edu.unmsm.sayana.hubidentity.repository.FacultadRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioFacultadRolRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;

@Service
@RequiredArgsConstructor
public class FacultadService {

    private final FacultadRepository facultadRepository;
    private final UsuarioFacultadRolRepository usuarioFacultadRolRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public List<FacultadResponse> listar() {
        return facultadRepository.findAllByOrderByOrdenAsc().stream().map(this::aResponse).toList();
    }

    @Transactional
    public FacultadResponse crear(FacultadRequest request) {
        String codigo = codigo(request.codigo());
        if (facultadRepository.existsByCodigo(codigo)) {
            throw conflicto("Ya existe una facultad con el código " + codigo);
        }
        Facultad facultad = new Facultad();
        aplicar(facultad, request, codigo);
        return aResponse(facultadRepository.save(facultad));
    }

    @Transactional
    public FacultadResponse editar(Long id, FacultadRequest request) {
        Facultad facultad = facultadRepository.findById(id)
                .orElseThrow(() -> notFound("La facultad no existe"));
        String codigo = codigo(request.codigo());
        if (facultadRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw conflicto("Ya existe una facultad con el código " + codigo);
        }
        aplicar(facultad, request, codigo);
        return aResponse(facultadRepository.save(facultad));
    }

    @Transactional
    public void eliminar(Long id) {
        Facultad facultad = facultadRepository.findById(id)
                .orElseThrow(() -> notFound("La facultad no existe"));
        if (usuarioFacultadRolRepository.existsByFacultadCodigo(facultad.getCodigo())
                || usuarioRepository.existsByUnidepCodigo(facultad.getCodigo())) {
            throw conflicto("La facultad tiene usuarios o roles asociados");
        }
        try {
            facultadRepository.delete(facultad);
            facultadRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw conflicto("La facultad tiene registros asociados (precios u otros)");
        }
    }

    private void aplicar(Facultad facultad, FacultadRequest request, String codigo) {
        facultad.setCodigo(codigo);
        facultad.setNombre(request.nombre().trim().toUpperCase(Locale.ROOT));
        facultad.setOrden(request.orden() == null ? 0 : request.orden());
    }

    private FacultadResponse aResponse(Facultad facultad) {
        return new FacultadResponse(facultad.getId(), facultad.getCodigo(), facultad.getNombre(), facultad.getOrden());
    }

    private String codigo(String valor) {
        return valor.trim().toUpperCase(Locale.ROOT);
    }

    private ApiException conflicto(String mensaje) {
        return new ApiException(HttpStatus.CONFLICT, "CONFLICTO", mensaje);
    }

    private ApiException notFound(String mensaje) {
        return new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", mensaje);
    }
}

package pe.edu.unmsm.sayana.kancha.repository;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kancha.domain.KanchaIncidencia;

public interface KanchaIncidenciaRepository extends JpaRepository<KanchaIncidencia, Long> {
    List<KanchaIncidencia> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);
    List<KanchaIncidencia> findByFacultadCodigoInOrderByCreadoEnDesc(Collection<String> facultades);
    boolean existsByCodigo(String codigo);
}

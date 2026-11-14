package pe.edu.unmsm.sayana.kipu.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramite;

public interface KipuTramiteRepository extends JpaRepository<KipuTramite, Long> {

    List<KipuTramite> findByFacultadCodigoOrderByOrdenAsc(String facultadCodigo);

    List<KipuTramite> findAllByOrderByOrdenAsc();

    Optional<KipuTramite> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);
}

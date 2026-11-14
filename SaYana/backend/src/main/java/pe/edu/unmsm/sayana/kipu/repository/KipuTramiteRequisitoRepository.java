package pe.edu.unmsm.sayana.kipu.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramiteRequisito;

public interface KipuTramiteRequisitoRepository extends JpaRepository<KipuTramiteRequisito, Long> {

    List<KipuTramiteRequisito> findByTramiteIdOrderByOrdenAsc(Long tramiteId);

    Optional<KipuTramiteRequisito> findByIdAndTramiteId(Long id, Long tramiteId);
}

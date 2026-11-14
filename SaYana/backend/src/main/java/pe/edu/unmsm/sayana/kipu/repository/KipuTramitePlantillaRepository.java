package pe.edu.unmsm.sayana.kipu.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramitePlantilla;

public interface KipuTramitePlantillaRepository extends JpaRepository<KipuTramitePlantilla, Long> {

    List<KipuTramitePlantilla> findByTramiteIdOrderByOrdenAsc(Long tramiteId);

    Optional<KipuTramitePlantilla> findByIdAndTramiteId(Long id, Long tramiteId);
}

package pe.edu.unmsm.sayana.kipu.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuDocumentoResultado;

public interface KipuDocumentoResultadoRepository extends JpaRepository<KipuDocumentoResultado, Long> {

    List<KipuDocumentoResultado> findBySolicitudIdOrderByCreadoEnDesc(Long solicitudId);

    Optional<KipuDocumentoResultado> findByIdAndSolicitudId(Long id, Long solicitudId);

    long countBySolicitudId(Long solicitudId);
}

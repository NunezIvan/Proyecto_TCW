package pe.edu.unmsm.sayana.kipu.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuDocumentoEmitido;

public interface KipuDocumentoEmitidoRepository extends JpaRepository<KipuDocumentoEmitido, Long> {

    List<KipuDocumentoEmitido> findBySolicitudIdOrderByEmitidoEnDesc(Long solicitudId);

    Optional<KipuDocumentoEmitido> findFirstBySolicitudId(Long solicitudId);

    Optional<KipuDocumentoEmitido> findByCodigoVerificacion(String codigoVerificacion);
}

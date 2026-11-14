package pe.edu.unmsm.sayana.kipu.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitudRequisito;

public interface KipuSolicitudRequisitoRepository extends JpaRepository<KipuSolicitudRequisito, Long> {

    List<KipuSolicitudRequisito> findBySolicitudIdOrderByOrdenAsc(Long solicitudId);

    Optional<KipuSolicitudRequisito> findByIdAndSolicitudId(Long id, Long solicitudId);

    List<KipuSolicitudRequisito> findBySolicitudIdIn(Collection<Long> solicitudIds);
}

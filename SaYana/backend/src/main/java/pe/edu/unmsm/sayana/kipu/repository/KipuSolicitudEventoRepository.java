package pe.edu.unmsm.sayana.kipu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitudEvento;

public interface KipuSolicitudEventoRepository extends JpaRepository<KipuSolicitudEvento, Long> {

    List<KipuSolicitudEvento> findBySolicitudIdOrderByCreadoEnAsc(Long solicitudId);
}

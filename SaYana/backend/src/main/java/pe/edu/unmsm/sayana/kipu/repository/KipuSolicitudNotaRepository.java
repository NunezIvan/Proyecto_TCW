package pe.edu.unmsm.sayana.kipu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitudNota;

public interface KipuSolicitudNotaRepository extends JpaRepository<KipuSolicitudNota, Long> {

    List<KipuSolicitudNota> findBySolicitudIdOrderByCreadaEnAsc(Long solicitudId);
}

package pe.edu.unmsm.sayana.kipu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuExpedienteMovimiento;

public interface KipuExpedienteMovimientoRepository extends JpaRepository<KipuExpedienteMovimiento, Long> {

    List<KipuExpedienteMovimiento> findBySolicitudIdOrderByCreadoEnAsc(Long solicitudId);
}

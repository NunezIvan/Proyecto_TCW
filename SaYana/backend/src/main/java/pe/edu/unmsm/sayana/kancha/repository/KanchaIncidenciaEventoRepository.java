package pe.edu.unmsm.sayana.kancha.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kancha.domain.KanchaIncidenciaEvento;

public interface KanchaIncidenciaEventoRepository extends JpaRepository<KanchaIncidenciaEvento, Long> {
    List<KanchaIncidenciaEvento> findByIncidenciaIdOrderByCreadoEnAsc(Long incidenciaId);
}

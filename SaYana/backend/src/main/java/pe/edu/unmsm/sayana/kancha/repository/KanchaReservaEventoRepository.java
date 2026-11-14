package pe.edu.unmsm.sayana.kancha.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kancha.domain.KanchaReservaEvento;

public interface KanchaReservaEventoRepository extends JpaRepository<KanchaReservaEvento, Long> {
    List<KanchaReservaEvento> findByReservaIdOrderByCreadoEnAsc(Long reservaId);
}

package pe.edu.unmsm.sayana.kancha.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kancha.domain.KanchaEspacioBloqueo;

public interface KanchaEspacioBloqueoRepository extends JpaRepository<KanchaEspacioBloqueo, Long> {
    List<KanchaEspacioBloqueo> findByEspacioIdAndInicioLessThanAndFinGreaterThan(
            Long espacioId, LocalDateTime fin, LocalDateTime inicio);
    List<KanchaEspacioBloqueo> findByEspacioIdOrderByInicioAsc(Long espacioId);
}

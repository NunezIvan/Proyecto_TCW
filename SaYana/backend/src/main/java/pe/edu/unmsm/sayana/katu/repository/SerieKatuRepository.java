package pe.edu.unmsm.sayana.katu.repository;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import pe.edu.unmsm.sayana.katu.domain.SerieKatu;

public interface SerieKatuRepository extends JpaRepository<SerieKatu, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<SerieKatu> findByTipoAndSerie(String tipo, String serie);
}

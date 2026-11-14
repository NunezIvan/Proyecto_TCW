package pe.edu.unmsm.sayana.katu.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.katu.domain.PackKatu;

public interface PackKatuRepository extends JpaRepository<PackKatu, Long> {

    List<PackKatu> findByActivoTrueOrderByNombreAsc();

    List<PackKatu> findAllByOrderByNombreAsc();

    Optional<PackKatu> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);
}

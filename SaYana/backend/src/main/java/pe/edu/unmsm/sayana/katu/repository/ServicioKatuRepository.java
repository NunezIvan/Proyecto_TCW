package pe.edu.unmsm.sayana.katu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.katu.domain.ServicioKatu;

public interface ServicioKatuRepository extends JpaRepository<ServicioKatu, Long> {

    List<ServicioKatu> findByActivoTrueOrderByNombreAsc();

    List<ServicioKatu> findByActivoTrueAndTipoOrderByNombreAsc(String tipo);

    List<ServicioKatu> findAllByOrderByNombreAsc();

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);
}

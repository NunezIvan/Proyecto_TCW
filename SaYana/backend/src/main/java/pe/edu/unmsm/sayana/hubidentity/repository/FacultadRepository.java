package pe.edu.unmsm.sayana.hubidentity.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.hubidentity.domain.Facultad;

public interface FacultadRepository extends JpaRepository<Facultad, Long> {

    List<Facultad> findAllByOrderByOrdenAsc();

    Optional<Facultad> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, Long id);
}

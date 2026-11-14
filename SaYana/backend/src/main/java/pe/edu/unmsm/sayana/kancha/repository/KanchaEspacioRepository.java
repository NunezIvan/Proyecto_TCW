package pe.edu.unmsm.sayana.kancha.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kancha.domain.KanchaEspacio;

public interface KanchaEspacioRepository extends JpaRepository<KanchaEspacio, Long> {
    List<KanchaEspacio> findByFacultadCodigoAndActivoTrueOrderByOrdenAsc(String facultadCodigo);
    List<KanchaEspacio> findByFacultadCodigoOrderByOrdenAsc(String facultadCodigo);
    List<KanchaEspacio> findAllByOrderByOrdenAsc();
    Optional<KanchaEspacio> findByCodigo(String codigo);
}

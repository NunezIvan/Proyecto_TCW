package pe.edu.unmsm.sayana.kancha.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kancha.domain.KanchaCategoriaIncidencia;

public interface KanchaCategoriaIncidenciaRepository extends JpaRepository<KanchaCategoriaIncidencia, Long> {
    List<KanchaCategoriaIncidencia> findByActivoTrueOrderByOrdenAsc();
    List<KanchaCategoriaIncidencia> findAllByOrderByOrdenAsc();
}

package pe.edu.unmsm.sayana.katu.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.katu.domain.PrecioFacultad;

public interface PrecioFacultadRepository extends JpaRepository<PrecioFacultad, Long> {

    Optional<PrecioFacultad> findByServicioIdAndFacultadCodigo(Long servicioId, String facultadCodigo);

    List<PrecioFacultad> findByFacultadCodigo(String facultadCodigo);

    List<PrecioFacultad> findByServicioId(Long servicioId);

    boolean existsByServicioIdAndFacultadCodigo(Long servicioId, String facultadCodigo);

    boolean existsByServicioIdAndFacultadCodigoAndIdNot(Long servicioId, String facultadCodigo, Long id);
}

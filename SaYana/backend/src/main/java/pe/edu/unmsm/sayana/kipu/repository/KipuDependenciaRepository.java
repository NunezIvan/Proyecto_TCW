package pe.edu.unmsm.sayana.kipu.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuDependencia;

public interface KipuDependenciaRepository extends JpaRepository<KipuDependencia, Long> {

    List<KipuDependencia> findByFacultadCodigoOrderByOrdenAsc(String facultadCodigo);

    List<KipuDependencia> findByFacultadCodigoAndActivoTrueOrderByOrdenAsc(String facultadCodigo);

    Optional<KipuDependencia> findByFacultadCodigoAndCodigo(String facultadCodigo, String codigo);
}

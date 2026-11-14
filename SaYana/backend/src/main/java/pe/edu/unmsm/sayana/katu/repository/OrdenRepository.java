package pe.edu.unmsm.sayana.katu.repository;

import java.util.List;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.katu.domain.Orden;

public interface OrdenRepository extends JpaRepository<Orden, Long> {

    List<Orden> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);

    Optional<Orden> findByCodigoAndUsuarioId(String codigo, Long usuarioId);

    List<Orden> findByEstadoAndVigenteHastaBefore(String estado, LocalDateTime fecha);

    Optional<Orden> findByIdAndUsuarioId(Long id, Long usuarioId);

    boolean existsByCodigo(String codigo);
}

package pe.edu.unmsm.sayana.shared.resenas.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.shared.resenas.domain.Resena;

public interface ResenaRepository extends JpaRepository<Resena, Long> {
    List<Resena> findByModuloAndTipoAndReferenciaIdOrderByCreadoEnDesc(String modulo, String tipo, Long referenciaId);
    Optional<Resena> findByModuloAndTipoAndReferenciaIdAndUsuarioId(String modulo, String tipo, Long referenciaId, Long usuarioId);
    List<Resena> findByModuloOrderByCreadoEnDesc(String modulo);
    List<Resena> findByModuloAndCreadoEnBetweenOrderByCreadoEnDesc(String modulo, LocalDateTime desde, LocalDateTime hasta);
}

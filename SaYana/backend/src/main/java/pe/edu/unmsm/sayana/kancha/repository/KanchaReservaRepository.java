package pe.edu.unmsm.sayana.kancha.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kancha.domain.KanchaReserva;

public interface KanchaReservaRepository extends JpaRepository<KanchaReserva, Long> {
    List<KanchaReserva> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);
    List<KanchaReserva> findByFacultadCodigoInOrderByCreadoEnDesc(Collection<String> facultades);
    List<KanchaReserva> findByEspacioIdAndEstadoInAndInicioLessThanAndFinGreaterThan(
            Long espacioId, Collection<String> estados, LocalDateTime fin, LocalDateTime inicio);
    boolean existsByCodigo(String codigo);
}

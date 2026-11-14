package pe.edu.unmsm.sayana.kipu.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitud;

public interface KipuSolicitudRepository extends JpaRepository<KipuSolicitud, Long> {

    List<KipuSolicitud> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);

    List<KipuSolicitud> findByUsuarioIdAndTramiteIdOrderByCreadoEnDesc(Long usuarioId, Long tramiteId);

    List<KipuSolicitud> findByFacultadCodigoInOrderByCreadoEnDesc(Collection<String> facultades);

    Optional<KipuSolicitud> findByIdAndUsuarioId(Long id, Long usuarioId);

    long countByTramiteId(Long tramiteId);

    boolean existsByCodigo(String codigo);

    Optional<KipuSolicitud> findByOrdenId(Long ordenId);

    List<KipuSolicitud> findByEstado(String estado);

    List<KipuSolicitud> findByTramiteIdAndEstadoIn(Long tramiteId, java.util.Collection<String> estados);

    List<KipuSolicitud> findByEstadoInAndFechaLimiteLessThanEqual(java.util.Collection<String> estados,
                                                                   java.time.LocalDate fecha);

    List<KipuSolicitud> findByCreadoEnBetween(LocalDateTime inicio, LocalDateTime fin);

    List<KipuSolicitud> findByFacultadCodigoAndCreadoEnBetween(String facultad,
                                                               LocalDateTime inicio, LocalDateTime fin);
}

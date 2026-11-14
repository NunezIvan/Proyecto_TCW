package pe.edu.unmsm.sayana.hubidentity.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.unmsm.sayana.hubidentity.domain.Notificacion;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    List<Notificacion> findByUsuarioIdOrderByCreadoEnDesc(Long usuarioId);

    long countByUsuarioIdAndLeidaFalse(Long usuarioId);

    long countByCreadoEnBetween(java.time.LocalDateTime desde, java.time.LocalDateTime hasta);

    @Query("select count(n) from Notificacion n where n.creadoEn between :desde and :hasta "
            + "and n.usuario.unidepCodigo = :facultad")
    long countByFacultadEntre(@Param("facultad") String facultad,
                              @Param("desde") java.time.LocalDateTime desde,
                              @Param("hasta") java.time.LocalDateTime hasta);

    Optional<Notificacion> findByIdAndUsuarioId(Long id, Long usuarioId);

    long deleteByUsuarioId(Long usuarioId);
}

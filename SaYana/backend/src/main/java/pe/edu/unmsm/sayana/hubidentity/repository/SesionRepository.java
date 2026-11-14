package pe.edu.unmsm.sayana.hubidentity.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.unmsm.sayana.hubidentity.domain.Sesion;

public interface SesionRepository extends JpaRepository<Sesion, Long> {

    long countByEmitidoEnBetween(LocalDateTime desde, LocalDateTime hasta);

    @Query("select count(s) from Sesion s where s.emitidoEn between :desde and :hasta "
            + "and s.usuario.unidepCodigo = :facultad")
    long countByFacultadEntre(@Param("facultad") String facultad,
                              @Param("desde") LocalDateTime desde,
                              @Param("hasta") LocalDateTime hasta);

    List<Sesion> findByUsuarioIdOrderByEmitidoEnDesc(Long usuarioId);

    Optional<Sesion> findByIdAndUsuarioId(Long id, Long usuarioId);
}

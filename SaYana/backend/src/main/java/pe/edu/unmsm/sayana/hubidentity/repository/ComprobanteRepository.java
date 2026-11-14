package pe.edu.unmsm.sayana.hubidentity.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.unmsm.sayana.hubidentity.domain.Comprobante;

public interface ComprobanteRepository extends JpaRepository<Comprobante, Long> {

    List<Comprobante> findByUsuarioIdOrderByEmitidoEnDesc(Long usuarioId);

    List<Comprobante> findByUsuarioIdAndSubsistemaOrderByEmitidoEnDesc(Long usuarioId, String subsistema);

    Optional<Comprobante> findByIdAndUsuarioId(Long id, Long usuarioId);

    Optional<Comprobante> findByOrdenIdAndUsuarioId(Long ordenId, Long usuarioId);

    long countByEmitidoEnBetween(LocalDateTime desde, LocalDateTime hasta);

    @Query("select count(c) from Comprobante c where c.emitidoEn between :desde and :hasta "
            + "and c.usuario.unidepCodigo = :facultad")
    long countByFacultadEntre(@Param("facultad") String facultad,
                              @Param("desde") LocalDateTime desde,
                              @Param("hasta") LocalDateTime hasta);

    @Query("select coalesce(sum(c.monto), 0) from Comprobante c where c.emitidoEn between :desde and :hasta "
            + "and c.usuario.unidepCodigo = :facultad")
    BigDecimal sumarMontoEntreFacultad(@Param("facultad") String facultad,
                                       @Param("desde") LocalDateTime desde,
                                       @Param("hasta") LocalDateTime hasta);

    @Query("select coalesce(sum(c.monto), 0) from Comprobante c where c.emitidoEn between :desde and :hasta")
    BigDecimal sumarMontoEntre(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
}

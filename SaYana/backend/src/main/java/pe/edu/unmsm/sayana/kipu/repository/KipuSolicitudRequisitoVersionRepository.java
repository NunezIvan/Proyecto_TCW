package pe.edu.unmsm.sayana.kipu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitudRequisitoVersion;

public interface KipuSolicitudRequisitoVersionRepository extends JpaRepository<KipuSolicitudRequisitoVersion, Long> {

    List<KipuSolicitudRequisitoVersion> findByRequisitoSolicitudIdOrderByCreadoEnDesc(Long requisitoSolicitudId);

    boolean existsByRequisitoSolicitudIdAndArchivo(Long requisitoSolicitudId, String archivo);
}

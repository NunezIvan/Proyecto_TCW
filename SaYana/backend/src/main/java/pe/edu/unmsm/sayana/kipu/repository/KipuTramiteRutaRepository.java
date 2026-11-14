package pe.edu.unmsm.sayana.kipu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramiteRuta;

public interface KipuTramiteRutaRepository extends JpaRepository<KipuTramiteRuta, Long> {

    List<KipuTramiteRuta> findByTramiteIdOrderByOrdenAsc(Long tramiteId);

    void deleteByTramiteId(Long tramiteId);
}

package pe.edu.unmsm.sayana.hubidentity.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.hubidentity.domain.ComprobanteItem;

public interface ComprobanteItemRepository extends JpaRepository<ComprobanteItem, Long> {

    List<ComprobanteItem> findByComprobanteIdOrderByIdAsc(Long comprobanteId);
}

package pe.edu.unmsm.sayana.katu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.katu.domain.PackItem;

public interface PackItemRepository extends JpaRepository<PackItem, Long> {

    List<PackItem> findByPackIdOrderByIdAsc(Long packId);

    void deleteByPackId(Long packId);
}

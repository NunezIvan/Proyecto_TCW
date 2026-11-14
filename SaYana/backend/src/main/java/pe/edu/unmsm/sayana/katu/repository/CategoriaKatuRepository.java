package pe.edu.unmsm.sayana.katu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.katu.domain.CategoriaKatu;

public interface CategoriaKatuRepository extends JpaRepository<CategoriaKatu, Long> {

    List<CategoriaKatu> findAllByOrderByOrdenAsc();

    boolean existsBySlug(String slug);

    boolean existsBySlugAndIdNot(String slug, Long id);
}

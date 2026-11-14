package pe.edu.unmsm.sayana.hubidentity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.hubidentity.domain.Organizacion;

public interface OrganizacionRepository extends JpaRepository<Organizacion, Long> {
}

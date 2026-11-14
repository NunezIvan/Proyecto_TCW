package pe.edu.unmsm.sayana.hubidentity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.hubidentity.domain.Auditoria;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
}

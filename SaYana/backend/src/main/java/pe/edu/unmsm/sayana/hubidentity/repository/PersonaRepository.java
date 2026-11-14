package pe.edu.unmsm.sayana.hubidentity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.hubidentity.domain.Persona;
import pe.edu.unmsm.sayana.hubidentity.domain.TipoPersona;

public interface PersonaRepository extends JpaRepository<Persona, Long> {

    boolean existsByTipoDocumentoIdAndNumeroDocumento(Long tipoDocumentoId, String numeroDocumento);

    boolean existsByTipoDocumentoId(Long tipoDocumentoId);

    long countByTipo(TipoPersona tipo);
}

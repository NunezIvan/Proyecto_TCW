package pe.edu.unmsm.sayana.kipu.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pe.edu.unmsm.sayana.kipu.domain.UsuarioDependencia;

public interface UsuarioDependenciaRepository extends JpaRepository<UsuarioDependencia, Long> {

    List<UsuarioDependencia> findByUsuarioId(Long usuarioId);

    List<UsuarioDependencia> findByDependenciaId(Long dependenciaId);

    boolean existsByUsuarioIdAndDependenciaId(Long usuarioId, Long dependenciaId);

    void deleteByUsuarioIdAndDependenciaId(Long usuarioId, Long dependenciaId);

    void deleteByDependenciaId(Long dependenciaId);
}

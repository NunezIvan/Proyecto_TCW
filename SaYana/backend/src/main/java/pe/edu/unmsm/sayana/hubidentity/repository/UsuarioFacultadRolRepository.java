package pe.edu.unmsm.sayana.hubidentity.repository;

import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.unmsm.sayana.hubidentity.domain.UsuarioFacultadRol;

public interface UsuarioFacultadRolRepository extends JpaRepository<UsuarioFacultadRol, Long> {

    @Query("select a from UsuarioFacultadRol a join fetch a.facultad join fetch a.rol "
            + "where a.usuario.id = :usuarioId order by a.id asc")
    List<UsuarioFacultadRol> ambitosDe(@Param("usuarioId") Long usuarioId);

    List<UsuarioFacultadRol> findByFacultadCodigoIn(Collection<String> facultades);

    boolean existsByFacultadCodigo(String facultadCodigo);

    void deleteByUsuarioId(Long usuarioId);
}

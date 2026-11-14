package pe.edu.unmsm.sayana.hubidentity.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByRolesId(Long rolId);

    long countByActivoTrue();

    long countByUnidepCodigo(String unidepCodigo);

    long countByUnidepCodigoAndActivoTrue(String unidepCodigo);

    boolean existsByUnidepCodigo(String unidepCodigo);

    List<Usuario> findByUnidepCodigoIn(Collection<String> facultades);

    @Query(value = "SELECT DISTINCT ufr.usuario_id FROM usuario_facultad_rol ufr "
            + "JOIN rol r ON r.id = ufr.rol_id "
            + "WHERE ufr.facultad_codigo = ?1 "
            + "AND r.codigo IN ('TECNICO', 'SUPERVISOR', 'ADMINISTRADOR')", nativeQuery = true)
    List<Long> idsStaffFacultad(String facultadCodigo);

    @Query("select u.perfilInstitucional, count(u) from Usuario u where u.unidepCodigo = :facultad "
            + "and u.perfilInstitucional is not null group by u.perfilInstitucional")
    List<Object[]> contarPorPerfilPorFacultad(@Param("facultad") String facultad);

    @Query("select p.tipo, count(p) from Usuario u join u.persona p where u.unidepCodigo = :facultad group by p.tipo")
    List<Object[]> contarPersonasPorTipoPorFacultad(@Param("facultad") String facultad);

    @Query("select u.perfilInstitucional, count(u) from Usuario u where u.perfilInstitucional is not null group by u.perfilInstitucional")
    List<Object[]> contarPorPerfil();
}

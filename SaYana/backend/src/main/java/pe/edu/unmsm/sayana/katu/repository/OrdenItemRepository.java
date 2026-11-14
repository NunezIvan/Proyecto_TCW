package pe.edu.unmsm.sayana.katu.repository;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import pe.edu.unmsm.sayana.katu.domain.OrdenItem;

@Repository
public interface OrdenItemRepository extends JpaRepository<OrdenItem, Long> {

    @Query("""
            select i.servicio.id, sum(i.cantidad)
            from OrdenItem i
            where i.orden.estado = 'PAGADA' and i.servicio is not null
            group by i.servicio.id
            order by sum(i.cantidad) desc
            """)
    List<Object[]> populares(Pageable pageable);
}

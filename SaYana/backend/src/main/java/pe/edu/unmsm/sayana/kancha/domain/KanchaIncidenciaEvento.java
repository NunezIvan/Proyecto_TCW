package pe.edu.unmsm.sayana.kancha.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "kancha_incidencia_evento")
@Getter @Setter @NoArgsConstructor
public class KanchaIncidenciaEvento {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "incidencia_id", nullable = false)
    private Long incidenciaId;
    @Column(nullable = false, length = 20)
    private String estado;
    @Column(nullable = false, length = 400)
    private String descripcion;
    @Column(name = "actor_id")
    private Long actorId;
    @CreationTimestamp @Column(name = "creado_en", updatable = false)
    private LocalDateTime creadoEn;
}

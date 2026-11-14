package pe.edu.unmsm.sayana.kipu.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "kipu_expediente_movimiento")
@Getter
@Setter
@NoArgsConstructor
public class KipuExpedienteMovimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(name = "origen_dependencia_id")
    private Long origenDependenciaId;

    @Column(name = "destino_dependencia_id")
    private Long destinoDependenciaId;

    @Column(nullable = false, length = 40)
    private String accion;

    @Column(name = "actor_id")
    private Long actorId;

    @Column(length = 400)
    private String nota;

    @Column(nullable = false)
    private boolean publica = true;

    @CreationTimestamp
    @Column(name = "creado_en", updatable = false)
    private LocalDateTime creadoEn;
}

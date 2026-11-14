package pe.edu.unmsm.sayana.kancha.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "kancha_espacio_bloqueo")
@Getter @Setter @NoArgsConstructor
public class KanchaEspacioBloqueo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "espacio_id", nullable = false)
    private Long espacioId;
    @Column(nullable = false)
    private LocalDateTime inicio;
    @Column(nullable = false)
    private LocalDateTime fin;
    @Column(nullable = false, length = 200)
    private String motivo;
    @CreationTimestamp @Column(name = "creado_en", updatable = false)
    private LocalDateTime creadoEn;
}

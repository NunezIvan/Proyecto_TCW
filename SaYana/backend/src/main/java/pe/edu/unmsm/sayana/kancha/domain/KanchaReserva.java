package pe.edu.unmsm.sayana.kancha.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "kancha_reserva")
@Getter @Setter @NoArgsConstructor
public class KanchaReserva {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 24)
    private String codigo;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    @Column(name = "espacio_id", nullable = false)
    private Long espacioId;
    @Column(name = "facultad_codigo", nullable = false, length = 20)
    private String facultadCodigo;
    @Column(nullable = false)
    private LocalDateTime inicio;
    @Column(nullable = false)
    private LocalDateTime fin;
    @Column(nullable = false, length = 300)
    private String motivo;
    @Column(nullable = false, length = 20)
    private String estado = "PENDIENTE";
    @Column(length = 300)
    private String observacion;
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;
    @CreationTimestamp @Column(name = "creado_en", updatable = false)
    private LocalDateTime creadoEn;
    @UpdateTimestamp @Column(name = "actualizado_en")
    private LocalDateTime actualizadoEn;
}

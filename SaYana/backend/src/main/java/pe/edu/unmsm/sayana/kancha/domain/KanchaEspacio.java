package pe.edu.unmsm.sayana.kancha.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "kancha_espacio")
@Getter @Setter @NoArgsConstructor
public class KanchaEspacio {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 20)
    private String codigo;
    @Column(nullable = false, length = 160)
    private String nombre;
    @Column(nullable = false, length = 30)
    private String tipo;
    @Column(name = "facultad_codigo", nullable = false, length = 20)
    private String facultadCodigo;
    @Column(nullable = false, length = 200)
    private String ubicacion;
    @Column(nullable = false)
    private Integer capacidad = 0;
    @Column(length = 400)
    private String descripcion;
    @Column(name = "tarifa_hora", nullable = false, precision = 10, scale = 2)
    private BigDecimal tarifaHora = BigDecimal.ZERO;
    @Column(name = "requiere_aprobacion", nullable = false)
    private boolean requiereAprobacion = true;
    @Column(nullable = false)
    private boolean activo = true;
    @Column(nullable = false)
    private Integer orden = 0;
    @CreationTimestamp @Column(name = "creado_en", updatable = false)
    private LocalDateTime creadoEn;
}

package pe.edu.unmsm.sayana.kancha.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "kancha_incidencia")
@Getter @Setter @NoArgsConstructor
public class KanchaIncidencia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 24)
    private String codigo;
    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;
    @Column(name = "espacio_id")
    private Long espacioId;
    @Column(name = "facultad_codigo", nullable = false, length = 20)
    private String facultadCodigo;
    @Column(name = "categoria_id", nullable = false)
    private Long categoriaId;
    @Column(nullable = false, length = 20)
    private String prioridad = "MEDIA";
    @Column(nullable = false, length = 500)
    private String descripcion;
    @Column(nullable = false, length = 200)
    private String ubicacion;
    @Column(precision = 10, scale = 7)
    private BigDecimal latitud;
    @Column(precision = 10, scale = 7)
    private BigDecimal longitud;
    @Column(length = 255)
    private String foto;
    @Column(name = "foto_nombre", length = 255)
    private String fotoNombre;
    @Column(nullable = false, length = 20)
    private String estado = "REPORTADO";
    @Column(name = "asignado_a")
    private Long asignadoA;
    @Column(length = 400)
    private String observacion;
    @Column(name = "fecha_limite")
    private LocalDate fechaLimite;
    @CreationTimestamp @Column(name = "creado_en", updatable = false)
    private LocalDateTime creadoEn;
    @UpdateTimestamp @Column(name = "actualizado_en")
    private LocalDateTime actualizadoEn;
}

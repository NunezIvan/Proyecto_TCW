package pe.edu.unmsm.sayana.kipu.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "kipu_solicitud")
@Getter
@Setter
@NoArgsConstructor
public class KipuSolicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(name = "usuario_id", nullable = false)
    private Long usuarioId;

    @Column(name = "tramite_id", nullable = false)
    private Long tramiteId;

    @Column(name = "facultad_codigo", nullable = false, length = 20)
    private String facultadCodigo;

    @Column(name = "dependencia_actual_id")
    private Long dependenciaActualId;

    @Column(name = "asignado_a")
    private Long asignadoA;

    @Column(name = "fecha_limite")
    private LocalDate fechaLimite;

    @Column(nullable = false, length = 200)
    private String asunto;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(length = 500)
    private String observacion;

    @Column(length = 20)
    private String celular;

    @Column(length = 150)
    private String correo;

    @Column(name = "orden_id")
    private Long ordenId;

    @Column(name = "pago_estado", nullable = false, length = 20)
    private String pagoEstado = "NO_REQUIERE";

    @Column(name = "comprobante_id")
    private Long comprobanteId;

    @CreationTimestamp
    @Column(name = "creado_en", updatable = false)
    private LocalDateTime creadoEn;

    @UpdateTimestamp
    @Column(name = "actualizado_en")
    private LocalDateTime actualizadoEn;
}

package pe.edu.unmsm.sayana.kipu.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "kipu_tramite")
@Getter
@Setter
@NoArgsConstructor
public class KipuTramite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(nullable = false, length = 160)
    private String nombre;

    @Column(length = 1000)
    private String descripcion;

    @Column(name = "categoria_id", nullable = false)
    private Long categoriaId;

    @Column(name = "facultad_codigo", nullable = false, length = 20)
    private String facultadCodigo;

    @Column(nullable = false, length = 10)
    private String tipo = "TUPA";

    @Column(name = "katu_servicio_id")
    private Long katuServicioId;

    @Column(nullable = false)
    private boolean disponible = true;

    @Column(name = "cronograma_inicio")
    private LocalDate cronogramaInicio;

    @Column(name = "cronograma_fin")
    private LocalDate cronogramaFin;

    @Column(nullable = false)
    private Integer orden = 0;

    @Column(name = "requiere_documento_resultado", nullable = false)
    private boolean requiereDocumentoResultado = false;

    @Column(name = "nombre_documento_resultado", length = 160)
    private String nombreDocumentoResultado;
}

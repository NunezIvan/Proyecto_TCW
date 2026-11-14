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

@Entity
@Table(name = "kipu_solicitud_requisito")
@Getter
@Setter
@NoArgsConstructor
public class KipuSolicitudRequisito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(name = "requisito_id")
    private Long requisitoId;

    @Column(name = "dependencia_id")
    private Long dependenciaId;

    @Column(name = "condicion_perfil", length = 30)
    private String condicionPerfil;

    @Column(nullable = false, length = 160)
    private String nombre;

    @Column(name = "admite_archivo", nullable = false)
    private boolean admiteArchivo = true;

    @Column(nullable = false, length = 20)
    private String estado = "PENDIENTE";

    @Column(length = 500)
    private String observacion;

    @Column(length = 255)
    private String archivo;

    @Column(name = "archivo_nombre", length = 255)
    private String archivoNombre;

    @Column(name = "revisado_por")
    private Long revisadoPor;

    @Column(name = "revisado_en")
    private LocalDateTime revisadoEn;

    @Column(nullable = false)
    private Integer orden = 0;
}

package pe.edu.unmsm.sayana.kipu.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "kipu_tramite_requisito")
@Getter
@Setter
@NoArgsConstructor
public class KipuTramiteRequisito {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tramite_id", nullable = false)
    private Long tramiteId;

    @Column(nullable = false, length = 160)
    private String nombre;

    @Column(length = 400)
    private String descripcion;

    @Column(nullable = false)
    private boolean obligatorio = true;

    @Column(name = "admite_archivo", nullable = false)
    private boolean admiteArchivo = true;

    @Column(name = "condicion_perfil", length = 30)
    private String condicionPerfil;

    @Column(name = "dependencia_id")
    private Long dependenciaId;

    @Column(nullable = false)
    private Integer orden = 0;
}

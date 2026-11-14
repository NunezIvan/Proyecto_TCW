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
@Table(name = "kipu_tramite_plantilla")
@Getter
@Setter
@NoArgsConstructor
public class KipuTramitePlantilla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tramite_id", nullable = false)
    private Long tramiteId;

    @Column(nullable = false, length = 160)
    private String nombre;

    @Column(length = 400)
    private String descripcion;

    @Column(nullable = false, length = 255)
    private String archivo;

    @Column(name = "archivo_nombre", nullable = false, length = 255)
    private String archivoNombre;

    @Column(nullable = false)
    private Integer orden = 0;
}

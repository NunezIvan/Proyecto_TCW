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
@Table(name = "kipu_tramite_ruta")
@Getter
@Setter
@NoArgsConstructor
public class KipuTramiteRuta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tramite_id", nullable = false)
    private Long tramiteId;

    @Column(name = "dependencia_id", nullable = false)
    private Long dependenciaId;

    @Column(nullable = false)
    private Integer orden;

    @Column(name = "plazo_dias", nullable = false)
    private Integer plazoDias = 3;
}

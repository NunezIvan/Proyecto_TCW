package pe.edu.unmsm.sayana.katu.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "katu_servicio")
@Getter
@Setter
@NoArgsConstructor
public class ServicioKatu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private CategoriaKatu categoria;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(length = 400)
    private String descripcion;

    @Column(nullable = false, length = 20)
    private String tipo = "SERVICIO";

    @Column(name = "precio_interno", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioInterno;

    @Column(name = "precio_externo", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioExterno;

    @Column(name = "incluye_tramites", nullable = false)
    private Integer incluyeTramites = 0;

    @Column(length = 200)
    private String imagen;

    @Column(nullable = false)
    private boolean activo = true;
}

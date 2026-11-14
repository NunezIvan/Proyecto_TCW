package pe.edu.unmsm.sayana.kancha.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "kancha_categoria_incidencia")
@Getter @Setter @NoArgsConstructor
public class KanchaCategoriaIncidencia {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true, length = 120)
    private String nombre;
    @Column(nullable = false, length = 40)
    private String icono = "pi-exclamation-circle";
    @Column(nullable = false)
    private boolean activo = true;
    @Column(nullable = false)
    private Integer orden = 0;
}

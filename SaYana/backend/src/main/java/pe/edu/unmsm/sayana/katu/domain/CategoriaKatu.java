package pe.edu.unmsm.sayana.katu.domain;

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
@Table(name = "katu_categoria")
@Getter
@Setter
@NoArgsConstructor
public class CategoriaKatu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String slug;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(length = 60)
    private String icono;

    @Column(nullable = false)
    private Integer orden = 0;
}

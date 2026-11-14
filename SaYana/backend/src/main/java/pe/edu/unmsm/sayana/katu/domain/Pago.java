package pe.edu.unmsm.sayana.katu.domain;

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
@Table(name = "katu_pago")
@Getter
@Setter
@NoArgsConstructor
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "orden_id", nullable = false)
    private Long ordenId;

    @Column(nullable = false, length = 20)
    private String metodo;

    @Column(nullable = false, length = 20)
    private String estado = "APROBADO";

    @Column(nullable = false, length = 60)
    private String referencia;

    @Column(name = "pagado_en", nullable = false)
    private LocalDateTime pagadoEn = LocalDateTime.now();
}

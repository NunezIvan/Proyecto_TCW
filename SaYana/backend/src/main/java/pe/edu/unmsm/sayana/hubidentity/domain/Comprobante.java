package pe.edu.unmsm.sayana.hubidentity.domain;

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
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "comprobante")
@Getter
@Setter
@NoArgsConstructor
public class Comprobante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 20)
    private String tipo;

    @Column(nullable = false, length = 10)
    private String serie;

    @Column(nullable = false, length = 20)
    private String numero;

    @Column(nullable = false, length = 200)
    private String concepto;

    @Column(name = "orden_id")
    private Long ordenId;

    @Column(name = "cliente_nombre", length = 200)
    private String clienteNombre;

    @Column(name = "doc_tipo", length = 10)
    private String docTipo;

    @Column(name = "doc_numero", length = 20)
    private String docNumero;

    @Column(name = "razon_social", length = 200)
    private String razonSocial;

    @Column(length = 200)
    private String observacion;

    @Column(precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(precision = 10, scale = 2)
    private BigDecimal igv;

    @Column(precision = 10, scale = 2)
    private BigDecimal total;

    @Column(length = 200)
    private String unidad;

    @Column(nullable = false, length = 20)
    private String subsistema = "KATU";

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Column(nullable = false, length = 3)
    private String moneda = "PEN";

    @Column(nullable = false, length = 20)
    private String estado = "EMITIDO";

    @Column(name = "emitido_en", nullable = false)
    private LocalDateTime emitidoEn;
}

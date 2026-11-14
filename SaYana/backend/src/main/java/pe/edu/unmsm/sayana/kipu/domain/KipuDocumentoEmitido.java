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
import org.hibernate.annotations.CreationTimestamp;

@Entity
@Table(name = "kipu_documento_emitido")
@Getter
@Setter
@NoArgsConstructor
public class KipuDocumentoEmitido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(nullable = false, length = 200)
    private String nombre;

    @Column(nullable = false, length = 255)
    private String archivo;

    @Column(name = "archivo_nombre", nullable = false, length = 255)
    private String archivoNombre;

    @Column(name = "codigo_verificacion", nullable = false, unique = true, length = 40)
    private String codigoVerificacion;

    @CreationTimestamp
    @Column(name = "emitido_en", updatable = false)
    private LocalDateTime emitidoEn;
}

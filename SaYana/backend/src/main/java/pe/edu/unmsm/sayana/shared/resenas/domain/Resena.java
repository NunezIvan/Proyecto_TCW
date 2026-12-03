package pe.edu.unmsm.sayana.shared.resenas.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resena",
    uniqueConstraints = @UniqueConstraint(name = "uq_resena_unica",
        columnNames = {"modulo", "tipo", "referencia_id", "usuario_id"}))
public class Resena {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 10)
    private String modulo;
    @Column(nullable = false, length = 20)
    private String tipo;
    @Column(nullable = false)
    private Long referenciaId;
    @Column(nullable = false)
    private Long usuarioId;
    @Column(nullable = false, columnDefinition = "TINYINT")
    private Integer calificacion;
    @Column(length = 500)
    private String comentario;
    @Column(nullable = false)
    private LocalDateTime creadoEn;
    @Column(nullable = false)
    private LocalDateTime actualizadoEn;

    @PrePersist
    void prePersist() {
        LocalDateTime ahora = LocalDateTime.now();
        creadoEn = ahora;
        actualizadoEn = ahora;
    }

    @PreUpdate
    void preUpdate() {
        actualizadoEn = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getModulo() { return modulo; }
    public void setModulo(String modulo) { this.modulo = modulo; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public Long getReferenciaId() { return referenciaId; }
    public void setReferenciaId(Long referenciaId) { this.referenciaId = referenciaId; }
    public Long getUsuarioId() { return usuarioId; }
    public void setUsuarioId(Long usuarioId) { this.usuarioId = usuarioId; }
    public Integer getCalificacion() { return calificacion; }
    public void setCalificacion(Integer calificacion) { this.calificacion = calificacion; }
    public String getComentario() { return comentario; }
    public void setComentario(String comentario) { this.comentario = comentario; }
    public LocalDateTime getCreadoEn() { return creadoEn; }
}

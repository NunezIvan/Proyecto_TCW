import { Tag } from 'primereact/tag'

export default function TramiteCard({ tramite, onAbrir }) {
  return (
    <article
      className="kipu-tramite"
      role="button"
      tabIndex={0}
      onClick={onAbrir}
      onKeyDown={(evento) => {
        if (evento.key === 'Enter' || evento.key === ' ') {
          evento.preventDefault()
          onAbrir()
        }
      }}
    >
      <div className="kipu-tramite-icono" aria-hidden="true">
        <i className="pi pi-file-edit" />
      </div>
      <div className="kipu-tramite-cuerpo">
        <div className="kipu-tramite-top">
          <span className="kipu-codigo">{tramite.codigo}</span>
          <Tag
            value={tramite.tipo === 'TUPA' ? 'TUPA' : 'NO TUPA'}
            severity={tramite.tipo === 'TUPA' ? 'info' : 'secondary'}
          />
          <Tag
            value={tramite.disponible ? 'DISPONIBLE' : 'NO DISPONIBLE'}
            severity={tramite.disponible ? 'success' : 'warning'}
          />
        </div>
        <h3>{tramite.nombre}</h3>
        <p>{tramite.descripcion}</p>
        <div className="kipu-tramite-pie">
          <span>
            {tramite.categoriaNombre} · {tramite.facultadNombre}
          </span>
        </div>
      </div>
    </article>
  )
}

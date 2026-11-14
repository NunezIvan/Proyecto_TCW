import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { useCarrito } from '../../lib/carrito.jsx'
import { imagenServicio, urlImagen } from '../../lib/katu.js'
import { useVista } from '../../lib/vista.jsx'
import { usePermisos } from '../../lib/permisos.js'

export default function KatuCard({ servicio, onError }) {
  const { agregar } = useCarrito()
  const { facultad } = useVista()
  const { puedeComprar } = usePermisos()
  const navigate = useNavigate()
  const [agregado, setAgregado] = useState(false)
  const imagen = urlImagen(imagenServicio(servicio))
  const ruta = `/katu/servicio/${servicio.id}`

  const sumar = async (evento) => {
    evento?.stopPropagation()
    try {
      await agregar({ servicioId: servicio.id, facultad: facultad?.codigo })
      setAgregado(true)
      setTimeout(() => setAgregado(false), 1500)
    } catch (err) {
      onError?.(err.message)
    }
  }

  const abrir = (evento) => {
    if (evento.type === 'keydown') {
      if (evento.key !== 'Enter' && evento.key !== ' ') {
        return
      }
      evento.preventDefault()
    }
    navigate(ruta)
  }

  return (
    <article
      className="katu-card katu-card-click"
      role="link"
      tabIndex={0}
      aria-label={`Ver detalle de ${servicio.nombre}`}
      onClick={abrir}
      onKeyDown={abrir}
    >
      <div className="katu-card-media con-imagen">
        <img src={imagen} alt={servicio.nombre} loading="lazy" />
      </div>
      <div className="katu-card-body">
        <div className="katu-card-top">
          <span className={`katu-tipo ${servicio.tipo === 'TRAMITE' ? 'tramite' : 'servicio'}`}>
            {servicio.tipo === 'TRAMITE' ? 'TRÁMITE' : 'SERVICIO'}
          </span>
          <span className="katu-categoria">{servicio.categoria}</span>
        </div>
        <h3>{servicio.nombre}</h3>
        <p>{servicio.descripcion}</p>
        {servicio.incluyeTramites > 0 && (
          <span className="katu-incluye">
            <i className="pi pi-sitemap" aria-hidden="true" /> Incluye {servicio.incluyeTramites} trámite
            {servicio.incluyeTramites === 1 ? '' : 's'}
          </span>
        )}
        <div className="katu-card-bottom">
          <strong>S/ {Number(servicio.precio).toFixed(2)}</strong>
          {puedeComprar && (
            <Button
              icon={agregado ? 'pi pi-check' : 'pi pi-shopping-cart'}
              rounded
              severity={agregado ? 'success' : undefined}
              aria-label={`Agregar ${servicio.nombre}`}
              onClick={sumar}
            />
          )}
        </div>
      </div>
    </article>
  )
}

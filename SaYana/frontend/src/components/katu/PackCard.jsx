import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { useCarrito } from '../../lib/carrito.jsx'
import { imagenPack, urlImagen } from '../../lib/katu.js'
import { usePermisos } from '../../lib/permisos.js'

export default function PackCard({ pack, onError }) {
  const { agregar } = useCarrito()
  const { puedeComprar } = usePermisos()
  const navigate = useNavigate()
  const [agregado, setAgregado] = useState(false)
  const imagen = urlImagen(imagenPack(pack))
  const ruta = `/katu/pack/${pack.id}`

  const sumar = async (evento) => {
    evento?.stopPropagation()
    try {
      await agregar({ packId: pack.id })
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
      className="katu-card katu-pack katu-card-click"
      role="link"
      tabIndex={0}
      aria-label={`Ver detalle de ${pack.nombre}`}
      onClick={abrir}
      onKeyDown={abrir}
    >
      <div className="katu-card-media con-imagen">
        <img src={imagen} alt={pack.nombre} loading="lazy" />
      </div>
      <div className="katu-card-body">
        <div className="katu-card-top">
          <span className="katu-tipo pack">PACK</span>
          <span className="katu-categoria">{pack.codigo}</span>
        </div>
        <h3>{pack.nombre}</h3>
        <p>{pack.descripcion}</p>
        <ul className="katu-pack-items">
          {pack.items.map((item) => (
            <li key={item.servicioId}>
              <i className="pi pi-check" aria-hidden="true" /> {item.nombre}
            </li>
          ))}
        </ul>
        <div className="katu-card-bottom">
          <strong>S/ {Number(pack.precio).toFixed(2)}</strong>
          {puedeComprar && (
            <Button
              icon={agregado ? 'pi pi-check' : 'pi pi-shopping-cart'}
              rounded
              severity={agregado ? 'success' : undefined}
              aria-label={`Agregar ${pack.nombre}`}
              onClick={sumar}
            />
          )}
        </div>
      </div>
    </article>
  )
}

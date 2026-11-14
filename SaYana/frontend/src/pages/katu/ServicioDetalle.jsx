import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { useAuth } from '../../lib/auth.jsx'
import { useCarrito } from '../../lib/carrito.jsx'
import { katuApi, imagenServicio, urlImagen } from '../../lib/katu.js'
import { useVista } from '../../lib/vista.jsx'
import { usePermisos } from '../../lib/permisos.js'

const MAX_CANTIDAD = 200

export default function ServicioDetalle() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { session } = useAuth()
  const { agregar } = useCarrito()
  const { facultad } = useVista()
  const { puedeComprar } = usePermisos()
  const [servicio, setServicio] = useState(null)
  const [error, setError] = useState(null)
  const [errorAccion, setErrorAccion] = useState(null)
  const [cantidad, setCantidad] = useState(1)
  const [agregando, setAgregando] = useState(false)
  const [agregado, setAgregado] = useState(false)
  const [copiado, setCopiado] = useState(false)

  useEffect(() => {
    katuApi
      .servicio(session.token, id, facultad?.codigo)
      .then(setServicio)
      .catch((err) => setError(err.message))
  }, [session.token, id, facultad?.codigo])

  const cambiar = (delta) => setCantidad((valor) => Math.min(MAX_CANTIDAD, Math.max(1, valor + delta)))

  const sumar = async (irAlCarrito) => {
    setAgregando(true)
    setErrorAccion(null)
    try {
      await agregar({ servicioId: servicio.id, cantidad, facultad: facultad?.codigo })
      if (irAlCarrito) {
        navigate('/katu/carrito')
        return
      }
      setAgregado(true)
      setTimeout(() => setAgregado(false), 2500)
    } catch (err) {
      setErrorAccion(err.message)
    } finally {
      setAgregando(false)
    }
  }

  const copiarCodigo = async () => {
    try {
      await navigator.clipboard.writeText(servicio.codigo)
      setCopiado(true)
      setTimeout(() => setCopiado(false), 1500)
    } catch {
      /* sin portapapeles */
    }
  }

  if (error) {
    return (
      <div className="katu">
        <Message severity="error" text={error} className="w-full" />
      </div>
    )
  }
  if (!servicio) {
    return (
      <div className="katu katu-cargando">
        <ProgressSpinner style={{ width: '40px', height: '40px' }} />
      </div>
    )
  }

  const facultadNombre = facultad?.nombre || session?.usuario?.facultad || 'Comunidad universitaria'

  return (
    <div className="katu">
      <Link to="/katu" className="katu-volver">
        <i className="pi pi-arrow-left" aria-hidden="true" /> Volver al catálogo
      </Link>

      <div className="katu-detalle-ref">
        <div className="katu-detalle-ref-media">
          <img src={urlImagen(imagenServicio(servicio))} alt={servicio.nombre} />
        </div>

        <div className="katu-detalle-ref-info">
          <div className="katu-detalle-ref-top">
            <span className={`katu-tipo ${servicio.tipo === 'TRAMITE' ? 'tramite' : 'servicio'}`}>
              {servicio.tipo === 'TRAMITE' ? 'TRÁMITE' : 'SERVICIO'}
            </span>
            <span className="katu-detalle-ref-unidad">{servicio.categoria}</span>
            <span className="katu-detalle-ref-codigo">
              Código: <strong>{servicio.codigo}</strong>
              <button
                type="button"
                className="katu-detalle-ref-copiar"
                onClick={copiarCodigo}
                aria-label="Copiar código"
                data-testid="detalle-copiar"
              >
                <i className={copiado ? 'pi pi-check' : 'pi pi-copy'} aria-hidden="true" />
              </button>
            </span>
          </div>

          <h1>{servicio.nombre}</h1>
          <p className="katu-detalle-ref-descripcion">{servicio.descripcion}</p>

          <dl className="katu-detalle-ref-meta">
            <div>
              <dt>Facultad</dt>
              <dd>{facultadNombre}</dd>
            </div>
            <div>
              <dt>Unidad</dt>
              <dd>{servicio.categoria}</dd>
            </div>
            {servicio.incluyeTramites > 0 && (
              <div>
                <dt>Incluye</dt>
                <dd>
                  {servicio.incluyeTramites} trámite{servicio.incluyeTramites === 1 ? '' : 's'}
                </dd>
              </div>
            )}
          </dl>

          <div className="katu-detalle-ref-precio">S/ {Number(servicio.precio).toFixed(2)}</div>

          {puedeComprar ? (
            <>
          <div className="katu-detalle-ref-cantidad">
            <span>Cantidad:</span>
            <button
              type="button"
              className="katu-stepper"
              onClick={() => cambiar(-1)}
              disabled={cantidad <= 1}
              aria-label="Quitar uno"
            >
              <i className="pi pi-minus" aria-hidden="true" />
            </button>
            <span className="katu-detalle-ref-num" data-testid="detalle-cantidad">
              {String(cantidad).padStart(2, '0')}
            </span>
            <button
              type="button"
              className="katu-stepper"
              onClick={() => cambiar(1)}
              disabled={cantidad >= MAX_CANTIDAD}
              aria-label="Agregar uno"
            >
              <i className="pi pi-plus" aria-hidden="true" />
            </button>
            <span className="katu-detalle-ref-max">Máximo {MAX_CANTIDAD} unidades</span>
          </div>

          <div className="katu-detalle-ref-acciones">
            <Button
              label="Agregar al carrito"
              icon="pi pi-shopping-cart"
              outlined
              loading={agregando}
              data-testid="detalle-agregar"
              onClick={() => sumar(false)}
            />
            <Button
              label="Comprar ahora"
              loading={agregando}
              data-testid="detalle-comprar"
              onClick={() => sumar(true)}
            />
          </div>

          {agregado && (
            <Message
              severity="success"
              text={`Agregado al carrito: ${cantidad} unidad${cantidad === 1 ? '' : 'es'}`}
              className="w-full"
            />
          )}
          {errorAccion && <Message severity="error" text={errorAccion} className="w-full" />}
            </>
          ) : (
            <p className="katu-detalle-ref-consulta">Inicia sesión para agregar al carrito o comprar desde el tarifario.</p>
          )}
        </div>
      </div>
    </div>
  )
}

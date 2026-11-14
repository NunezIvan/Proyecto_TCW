import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { useAuth } from '../../lib/auth.jsx'
import { useCarrito } from '../../lib/carrito.jsx'
import { katuApi, imagenPack, urlImagen } from '../../lib/katu.js'
import { useVista } from '../../lib/vista.jsx'
import { usePermisos } from '../../lib/permisos.js'

const MAX_CANTIDAD = 200

const monto = (valor) => Number(valor || 0).toFixed(2)

export default function PackDetalle() {
  const { id } = useParams()
  const navigate = useNavigate()
  const { session } = useAuth()
  const { agregar } = useCarrito()
  const { facultad } = useVista()
  const { puedeComprar } = usePermisos()
  const [pack, setPack] = useState(null)
  const [error, setError] = useState(null)
  const [errorAccion, setErrorAccion] = useState(null)
  const [cantidad, setCantidad] = useState(1)
  const [agregando, setAgregando] = useState(false)
  const [agregado, setAgregado] = useState(false)
  const [copiado, setCopiado] = useState(false)

  useEffect(() => {
    katuApi
      .pack(session.token, id, facultad?.codigo)
      .then(setPack)
      .catch((err) => setError(err.message))
  }, [session.token, id, facultad?.codigo])

  const cambiar = (delta) => setCantidad((valor) => Math.min(MAX_CANTIDAD, Math.max(1, valor + delta)))

  const sumar = async (irAlCarrito) => {
    setAgregando(true)
    setErrorAccion(null)
    try {
      await agregar({ packId: pack.id, cantidad })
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
      await navigator.clipboard.writeText(pack.codigo)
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
  if (!pack) {
    return (
      <div className="katu katu-cargando">
        <ProgressSpinner style={{ width: '40px', height: '40px' }} />
      </div>
    )
  }

  const referencia = pack.items.reduce(
    (suma, item) => suma + Number(item.precioReferencia || 0) * item.cantidad,
    0,
  )
  const facultadNombre = facultad?.nombre || session?.usuario?.facultad || 'Comunidad universitaria'

  return (
    <div className="katu">
      <Link to="/katu/packs" className="katu-volver">
        <i className="pi pi-arrow-left" aria-hidden="true" /> Volver a packs
      </Link>

      <div className="katu-detalle-ref">
        <div className="katu-detalle-ref-media">
          <img src={urlImagen(imagenPack(pack))} alt={pack.nombre} />
        </div>

        <div className="katu-detalle-ref-info">
          <div className="katu-detalle-ref-top">
            <span className="katu-tipo pack">PACK</span>
            <span className="katu-detalle-ref-unidad">Pack con descuento</span>
            <span className="katu-detalle-ref-codigo">
              Código: <strong>{pack.codigo}</strong>
              <button
                type="button"
                className="katu-detalle-ref-copiar"
                onClick={copiarCodigo}
                aria-label="Copiar código"
              >
                <i className={copiado ? 'pi pi-check' : 'pi pi-copy'} aria-hidden="true" />
              </button>
            </span>
          </div>

          <h1>{pack.nombre}</h1>
          <p className="katu-detalle-ref-descripcion">{pack.descripcion}</p>

          <dl className="katu-detalle-ref-meta">
            <div>
              <dt>Facultad</dt>
              <dd>{facultadNombre}</dd>
            </div>
            <div>
              <dt>Incluye</dt>
              <dd>{pack.items.length} servicio{pack.items.length === 1 ? '' : 's'}</dd>
            </div>
          </dl>

          <ul className="katu-detalle-ref-items">
            {pack.items.map((item) => (
              <li key={item.servicioId}>
                <i className="pi pi-check" aria-hidden="true" /> {item.nombre}
              </li>
            ))}
          </ul>

          <div className="katu-detalle-ref-precio">
            {referencia > Number(pack.precio) && (
              <span className="katu-detalle-ref-antes">S/ {monto(referencia)}</span>
            )}
            S/ {monto(pack.precio)}
          </div>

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
            <span className="katu-detalle-ref-num">{String(cantidad).padStart(2, '0')}</span>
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
              onClick={() => sumar(false)}
            />
            <Button label="Comprar ahora" loading={agregando} onClick={() => sumar(true)} />
          </div>

          {agregado && (
            <Message
              severity="success"
              text={`Agregado al carrito: ${cantidad} pack${cantidad === 1 ? '' : 's'}`}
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

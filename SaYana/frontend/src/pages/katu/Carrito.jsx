import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { InputText } from 'primereact/inputtext'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { RadioButton } from 'primereact/radiobutton'
import { apiFetch } from '../../lib/api.js'
import { useAuth } from '../../lib/auth.jsx'
import { useCarrito } from '../../lib/carrito.jsx'
import { katuApi } from '../../lib/katu.js'

export default function Carrito() {
  const navigate = useNavigate()
  const { session } = useAuth()
  const { carrito, actualizar, quitar, vaciar, cargar } = useCarrito()
  const [tipoComprobante, setTipoComprobante] = useState('BOLETA')
  const [docNumero, setDocNumero] = useState('')
  const [razonSocial, setRazonSocial] = useState('')
  const [error, setError] = useState(null)
  const [generando, setGenerando] = useState(false)

  useEffect(() => {
    cargar()
    apiFetch('/api/hub/profile', { token: session.token })
      .then((perfil) => setDocNumero(perfil.numeroDocumento || ''))
      .catch(() => {})
  }, [cargar, session.token])

  const cambiar = async (item, cantidad) => {
    if (cantidad < 1) {
      return
    }
    try {
      await actualizar(item.id, cantidad)
    } catch (err) {
      setError(err.message)
    }
  }

  const eliminar = async (item) => {
    try {
      await quitar(item.id)
    } catch (err) {
      setError(err.message)
    }
  }

  const generarTicket = async (evento) => {
    evento.preventDefault()
    setError(null)
    setGenerando(true)
    try {
      const orden = await katuApi.crearOrden(session.token, {
        tipoComprobante,
        docNumero,
        razonSocial: tipoComprobante === 'FACTURA' ? razonSocial : null,
      })
      await cargar()
      navigate(`/katu/ticket/${orden.codigo}`)
    } catch (err) {
      setError(err.message)
    } finally {
      setGenerando(false)
    }
  }

  const items = carrito?.items || []
  const subtotal = Number(carrito?.subtotal || 0)

  return (
    <div className="katu">
      <header className="katu-hero katu-hero-carrito">
        <div>
          <span className="katu-eyebrow">SaYana Katu · Carrito</span>
          <h1>Tu carrito</h1>
          <p>Revisa tus servicios y genera el ticket de pago para completar la compra.</p>
        </div>
      </header>

      {error && <Message severity="error" text={error} className="w-full" />}

      {!carrito ? (
        <div className="katu-cargando">
          <ProgressSpinner style={{ width: '40px', height: '40px' }} />
        </div>
      ) : items.length === 0 ? (
        <div className="katu-vacio">
          <i className="pi pi-shopping-cart" aria-hidden="true" />
          <p>Tu carrito está vacío.</p>
          <Link to="/katu" className="katu-ver">Explorar el catálogo</Link>
        </div>
      ) : (
        <div className="katu-carrito">
          <div className="katu-carrito-lista">
            {items.map((item) => (
              <article className="katu-carrito-item" key={item.id}>
                <div className="katu-carrito-info">
                  <span className={`katu-tipo ${item.tipo === 'PACK' ? 'pack' : 'servicio'}`}>{item.tipo}</span>
                  <strong>{item.nombre}</strong>
                  <span className="katu-carrito-detalle">{item.detalle}</span>
                </div>
                <div className="katu-carrito-cantidad">
                  <button
                    type="button"
                    className="katu-stepper"
                    aria-label="Quitar uno"
                    onClick={() => cambiar(item, item.cantidad - 1)}
                  >
                    <i className="pi pi-minus" aria-hidden="true" />
                  </button>
                  <span>{item.cantidad}</span>
                  <button
                    type="button"
                    className="katu-stepper"
                    aria-label="Agregar uno"
                    onClick={() => cambiar(item, item.cantidad + 1)}
                  >
                    <i className="pi pi-plus" aria-hidden="true" />
                  </button>
                </div>
                <div className="katu-carrito-precio">
                  <strong>S/ {Number(item.importe).toFixed(2)}</strong>
                  <span>S/ {Number(item.precioUnitario).toFixed(2)} c/u</span>
                </div>
                <Button icon="pi pi-trash" text severity="danger" aria-label={`Quitar ${item.nombre}`} onClick={() => eliminar(item)} />
              </article>
            ))}
            <div className="katu-carrito-acciones">
              <Button label="Vaciar carrito" text severity="danger" onClick={() => vaciar()} />
            </div>
          </div>

          <form className="katu-checkout" onSubmit={generarTicket}>
            <h2>Datos del comprobante</h2>
            <div className="katu-radio">
              <label>
                <RadioButton
                  value="BOLETA"
                  checked={tipoComprobante === 'BOLETA'}
                  onChange={(e) => setTipoComprobante(e.value)}
                />{' '}
                Boleta
              </label>
              <label>
                <RadioButton
                  value="FACTURA"
                  checked={tipoComprobante === 'FACTURA'}
                  onChange={(e) => setTipoComprobante(e.value)}
                />{' '}
                Factura
              </label>
            </div>
            {tipoComprobante === 'BOLETA' ? (
              <>
                <label htmlFor="docNumero">DNI</label>
                <InputText
                  id="docNumero"
                  value={docNumero}
                  onChange={(e) => setDocNumero(e.target.value.replace(/\D/g, '').slice(0, 8))}
                  placeholder="8 dígitos"
                />
              </>
            ) : (
              <>
                <label htmlFor="ruc">RUC</label>
                <InputText
                  id="ruc"
                  value={docNumero}
                  onChange={(e) => setDocNumero(e.target.value.replace(/\D/g, '').slice(0, 11))}
                  placeholder="11 dígitos"
                />
                <label htmlFor="razonSocial">Razón social</label>
                <InputText id="razonSocial" value={razonSocial} onChange={(e) => setRazonSocial(e.target.value)} />
              </>
            )}
            <div className="katu-checkout-total">
              <span>Total a pagar</span>
              <strong>S/ {subtotal.toFixed(2)}</strong>
            </div>
            <Button type="submit" label="Generar ticket de pago" icon="pi pi-ticket" loading={generando} />
          </form>
        </div>
      )}
    </div>
  )
}

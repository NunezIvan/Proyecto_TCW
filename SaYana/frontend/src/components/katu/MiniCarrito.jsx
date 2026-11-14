import { useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { useCarrito } from '../../lib/carrito.jsx'

export default function MiniCarrito({ onCerrar }) {
  const navigate = useNavigate()
  const { carrito } = useCarrito()
  const items = carrito?.items || []
  const total = Number(carrito?.subtotal || 0)

  const ir = (ruta) => {
    onCerrar()
    navigate(ruta)
  }

  return (
    <div className="mini-carrito-popover" role="dialog" aria-label="Tu carrito" data-testid="mini-carrito">
      <div className="mini-carrito-cabecera">
        <strong>Tu carrito</strong>
        <span>
          {items.length} ítem{items.length === 1 ? '' : 's'}
        </span>
      </div>

      {items.length === 0 ? (
        <p className="mini-carrito-vacio">Tu carrito está vacío.</p>
      ) : (
        <>
          <ul className="mini-carrito-lista">
            {items.map((item) => (
              <li key={item.id} className="mini-carrito-item">
                <div className="mini-carrito-item-info">
                  <strong>{item.nombre}</strong>
                  <span>
                    {item.cantidad} × S/ {Number(item.precioUnitario).toFixed(2)}
                  </span>
                </div>
                <span className="mini-carrito-item-importe">S/ {Number(item.importe).toFixed(2)}</span>
              </li>
            ))}
          </ul>
          <div className="mini-carrito-total">
            <span>Total</span>
            <strong>S/ {total.toFixed(2)}</strong>
          </div>
        </>
      )}

      <div className="mini-carrito-acciones">
        <Button label="Mis compras" text onClick={() => ir('/katu/mis-compras')} />
        <Button
          label="Ver carrito"
          icon="pi pi-shopping-cart"
          severity="success"
          disabled={items.length === 0}
          onClick={() => ir('/katu/carrito')}
        />
      </div>
    </div>
  )
}

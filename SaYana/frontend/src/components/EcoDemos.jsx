import { useState } from 'react'
import { Button } from 'primereact/button'
import { Dropdown } from 'primereact/dropdown'
import { ECOSISTEMA } from '../lib/ecosistema.js'
import Chacana from './Chacana.jsx'
import FrameBorder from './FrameBorder.jsx'

export function SwitcherDemo() {
  const [activa, setActiva] = useState('katu')
  const app = ECOSISTEMA.find((elemento) => elemento.slug === activa)

  return (
    <div className="demo" data-testid="demo-switcher">
      <div className="demo-chips">
        {ECOSISTEMA.map((elemento) => (
          <button
            key={elemento.slug}
            type="button"
            className={`demo-chip ${activa === elemento.slug ? 'activo' : ''}`}
            style={{ '--chip-color': elemento.color }}
            onClick={() => setActiva(elemento.slug)}
          >
            <span className="demo-chip-dot" style={{ background: elemento.color }} />
            {elemento.nombre}
          </button>
        ))}
      </div>
      <div className="demo-preview" style={{ '--demo-color': app.color }}>
        <FrameBorder overlay color={app.color} grosor={13} />
        <Chacana className="demo-preview-chacana" color={app.color} />
        <img src={app.logo} alt={`Logo ${app.nombre}`} />
        <strong>{app.nombre}</strong>
        <span className="demo-preview-sub">{app.subtitulo}</span>
        <p>{app.descripcion}</p>
        <span className="demo-preview-chip">{app.estado}</span>
      </div>
    </div>
  )
}

const SERVICIOS = [
  { id: 1, nombre: 'Historial académico', detalle: 'Constancia', precio: 15 },
  { id: 2, nombre: 'Carpeta título profesional', detalle: 'Pregrado', precio: 672 },
  { id: 3, nombre: 'Curso de Excel', detalle: 'Capacitación', precio: 200 },
]

export function KatuDemo() {
  const [carrito, setCarrito] = useState([])
  const [ticket, setTicket] = useState(null)
  const total = carrito.reduce((suma, item) => suma + item.precio, 0)

  const agregar = (servicio) => {
    setTicket(null)
    setCarrito((prev) => (prev.find((item) => item.id === servicio.id) ? prev : [...prev, servicio]))
  }
  const quitar = (id) => {
    setTicket(null)
    setCarrito((prev) => prev.filter((item) => item.id !== id))
  }
  const generar = () => {
    if (carrito.length === 0) {
      return
    }
    setTicket({
      codigo: `SM-${Math.random().toString(36).slice(2, 8).toUpperCase()}`,
      total,
    })
  }

  return (
    <div className="demo demo-katu" data-testid="demo-katu">
      <div className="demo-catalogo">
        {SERVICIOS.map((servicio) => (
          <article key={servicio.id} className="demo-producto">
            <span className="demo-producto-detalle">{servicio.detalle}</span>
            <strong>{servicio.nombre}</strong>
            <span className="demo-producto-precio">S/ {servicio.precio.toFixed(2)}</span>
            <Button label="Agregar" icon="pi pi-plus" size="small" outlined onClick={() => agregar(servicio)} />
          </article>
        ))}
      </div>
      <div className="demo-carrito">
        <h4>Carrito ({carrito.length})</h4>
        {carrito.length === 0 && <p className="demo-vacio">Agrega un servicio para continuar.</p>}
        <ul>
          {carrito.map((item) => (
            <li key={item.id}>
              <span>{item.nombre}</span>
              <span>S/ {item.precio.toFixed(2)}</span>
              <Button icon="pi pi-times" text size="small" aria-label={`Quitar ${item.nombre}`} onClick={() => quitar(item.id)} />
            </li>
          ))}
        </ul>
        <div className="demo-total">
          <span>Total</span>
          <strong>S/ {total.toFixed(2)}</strong>
        </div>
        <Button label="Generar ticket de pago" icon="pi pi-ticket" onClick={generar} disabled={carrito.length === 0} />
        {ticket && (
          <div className="demo-ticket" data-testid="demo-ticket">
            <i className="pi pi-check-circle" aria-hidden="true" />
            <div>
              <strong>Ticket {ticket.codigo}</strong>
              <span>S/ {ticket.total.toFixed(2)} · vigencia 24 h · paga en BCP o medio interno simulado</span>
            </div>
          </div>
        )}
      </div>
    </div>
  )
}

const ESTADOS_KIPU = ['Registrado', 'En revisión', 'Derivado a FISI', 'Atendido']

export function KipuTimeline() {
  const [paso, setPaso] = useState(0)

  const avanzar = () => setPaso((prev) => (prev >= ESTADOS_KIPU.length - 1 ? 0 : prev + 1))

  return (
    <div className="demo demo-kipu" data-testid="demo-kipu">
      <div className="demo-expediente">
        <i className="pi pi-file" aria-hidden="true" />
        Expediente UNMSM-20260001234 · FUT virtual 00975043
      </div>
      <ol className="demo-timeline">
        {ESTADOS_KIPU.map((estado, indice) => (
          <li key={estado} className={indice <= paso ? 'completado' : ''}>
            <span className="demo-timeline-dot" />
            <span className="demo-timeline-texto">{estado}</span>
          </li>
        ))}
      </ol>
      <div className="demo-acciones">
        <Button
          label={paso >= ESTADOS_KIPU.length - 1 ? 'Reiniciar' : 'Avanzar estado'}
          icon={paso >= ESTADOS_KIPU.length - 1 ? 'pi pi-refresh' : 'pi pi-arrow-right'}
          onClick={avanzar}
        />
        <span className="demo-estado">
          Estado actual: <strong data-testid="estado-kipu">{ESTADOS_KIPU[paso]}</strong>
        </span>
      </div>
    </div>
  )
}

const RECINTOS = [
  { label: 'Aula 204 — FISI', value: 'a204' },
  { label: 'Auditorio — FISI', value: 'auditorio' },
  { label: 'Laboratorio de cómputo 3', value: 'lab3' },
]

const ESTADOS_KANCHA = ['Reportado', 'Asignado', 'En atención', 'Resuelto']

export function KanchaTicket() {
  const [recinto, setRecinto] = useState(RECINTOS[0])
  const [paso, setPaso] = useState(0)

  const avanzar = () => setPaso((prev) => (prev >= ESTADOS_KANCHA.length - 1 ? 0 : prev + 1))

  return (
    <div className="demo demo-kancha" data-testid="demo-kancha">
      <div className="demo-ticket-header">
        <div>
          <strong>Incidencia #12</strong>
          <span>{recinto.label}</span>
        </div>
        <Dropdown
          value={recinto}
          options={RECINTOS}
          onChange={(e) => setRecinto(e.value)}
          aria-label="Seleccionar recinto"
        />
      </div>
      <div className="demo-kancha-foto">
        <i className="pi pi-camera" aria-hidden="true" />
        Foto de la incidencia + ubicación (simulado)
      </div>
      <ol className="demo-timeline">
        {ESTADOS_KANCHA.map((estado, indice) => (
          <li key={estado} className={indice <= paso ? 'completado' : ''}>
            <span className="demo-timeline-dot" />
            <span className="demo-timeline-texto">{estado}</span>
          </li>
        ))}
      </ol>
      <div className="demo-acciones">
        <Button
          label={paso >= ESTADOS_KANCHA.length - 1 ? 'Reiniciar' : 'Avanzar estado'}
          icon={paso >= ESTADOS_KANCHA.length - 1 ? 'pi pi-refresh' : 'pi pi-arrow-right'}
          onClick={avanzar}
        />
        {paso >= 1 && <span className="demo-estado">Técnico asignado: Técnico SaYana</span>}
      </div>
    </div>
  )
}

export const DEMOS = {
  switcher: SwitcherDemo,
  katu: KatuDemo,
  kipu: KipuTimeline,
  kancha: KanchaTicket,
}

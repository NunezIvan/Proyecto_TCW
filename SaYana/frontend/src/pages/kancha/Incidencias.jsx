import { useCallback, useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { InputTextarea } from 'primereact/inputtextarea'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import { useAuth } from '../../lib/auth.jsx'
import { kanchaApi } from '../../lib/kancha.js'

const PRIORIDADES = [
  { label: 'Baja', value: 'BAJA' },
  { label: 'Media', value: 'MEDIA' },
  { label: 'Alta', value: 'ALTA' },
]
const ESTADOS = {
  REPORTADO: { label: 'Reportado', severity: 'warning' },
  ASIGNADO: { label: 'Asignado', severity: 'info' },
  EN_ATENCION: { label: 'En atención', severity: 'info' },
  RESUELTO: { label: 'Resuelto', severity: 'success' },
  CERRADO: { label: 'Cerrado', severity: 'secondary' },
}
const fecha = (valor) => (valor ? new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' }) : '—')

export default function Incidencias() {
  const { session } = useAuth()
  const navigate = useNavigate()
  const [items, setItems] = useState([])
  const [categorias, setCategorias] = useState([])
  const [espacios, setEspacios] = useState([])
  const [nuevo, setNuevo] = useState(false)
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [guardando, setGuardando] = useState(false)
  const [form, setForm] = useState({ categoriaId: null, espacioId: null, prioridad: 'MEDIA', descripcion: '', ubicacion: '' })
  const [archivo, setArchivo] = useState(null)

  const cargar = useCallback(async () => {
    setCargando(true)
    try {
      const [lista, cats, espaciosLista] = await Promise.all([
        kanchaApi.misIncidencias(session.token),
        kanchaApi.categorias(session.token),
        kanchaApi.espacios(session.token),
      ])
      setItems(lista)
      setCategorias(cats)
      setEspacios(espaciosLista)
    } catch (err) { setError(err.message) } finally { setCargando(false) }
  }, [session.token])
  useEffect(() => { cargar() }, [cargar])

  const crear = async () => {
    setGuardando(true)
    setError(null)
    try {
      const incidencia = await kanchaApi.crearIncidencia(session.token, form)
      if (archivo) {
        await kanchaApi.subirFoto(session.token, incidencia.id, archivo)
      }
      setNuevo(false)
      setForm({ categoriaId: null, espacioId: null, prioridad: 'MEDIA', descripcion: '', ubicacion: '' })
      setArchivo(null)
      await cargar()
    } catch (err) { setError(err.message) } finally { setGuardando(false) }
  }

  return (
    <div className="kancha">
      <section className="kancha-cabecera">
        <div>
          <span className="kancha-eyebrow">SaYana Kancha · Incidencias</span>
          <h1>Mis incidencias</h1>
          <p>Reporta problemas del campus y sigue su atención.</p>
        </div>
        <Button label="Reportar incidencia" icon="pi pi-camera" onClick={() => setNuevo(true)} />
      </section>
      {error && <Message severity="error" text={error} className="w-full" />}
      {cargando && <div className="kancha-cargando"><ProgressSpinner style={{ width: '40px', height: '40px' }} /></div>}
      {!cargando && items.length === 0 && <p className="kancha-vacio">No has reportado incidencias.</p>}
      <ul className="kancha-lista">
        {items.map((item) => (
          <li key={item.id} className="kancha-fila-clic" onClick={() => navigate(`/kancha/incidencias/${item.id}`)}>
            <div>
              <strong>{item.codigo} · {item.categoriaNombre}</strong>
              <span>{item.descripcion}</span>
              <span>{item.espacioNombre || item.ubicacion} · {fecha(item.creadoEn)}</span>
            </div>
            <Tag value={ESTADOS[item.estado]?.label || item.estado} severity={ESTADOS[item.estado]?.severity || 'info'} />
            <Button label="Ver detalle" size="small" outlined onClick={(e) => { e.stopPropagation(); navigate(`/kancha/incidencias/${item.id}`) }} />
          </li>
        ))}
      </ul>

      <Dialog className="kancha-dialog" header="Reportar incidencia" visible={nuevo} style={{ width: 'min(600px, 94vw)' }} onHide={() => setNuevo(false)} footer={<div className="flex justify-content-end gap-2"><Button label="Cancelar" text onClick={() => setNuevo(false)} /><Button label="Enviar reporte" icon="pi pi-send" loading={guardando} disabled={!form.categoriaId || !form.descripcion.trim() || !form.ubicacion.trim()} onClick={crear} /></div>}>
        {error && <Message severity="error" text={error} className="w-full mb-3" />}
        <div className="kancha-form-grid">
          <div><label htmlFor="inc-categoria">Categoría</label><Dropdown inputId="inc-categoria" value={form.categoriaId} options={categorias} optionLabel="nombre" optionValue="id" placeholder="Selecciona una categoría" onChange={(e) => setForm({ ...form, categoriaId: e.value })} /></div>
          <div><label htmlFor="inc-espacio">Espacio (opcional)</label><Dropdown inputId="inc-espacio" value={form.espacioId} options={espacios} optionLabel="nombre" optionValue="id" placeholder="Sin espacio específico" showClear onChange={(e) => setForm({ ...form, espacioId: e.value })} /></div>
          <div><label htmlFor="inc-prioridad">Prioridad</label><Dropdown inputId="inc-prioridad" value={form.prioridad} options={PRIORIDADES} onChange={(e) => setForm({ ...form, prioridad: e.value })} /></div>
          <div><label htmlFor="inc-ubicacion">Ubicación</label><InputText id="inc-ubicacion" value={form.ubicacion} onChange={(e) => setForm({ ...form, ubicacion: e.target.value })} /></div>
        </div>
        <label htmlFor="inc-descripcion">Descripción</label>
        <InputTextarea id="inc-descripcion" rows={3} value={form.descripcion} onChange={(e) => setForm({ ...form, descripcion: e.target.value })} />
        <label htmlFor="inc-foto">Foto (opcional)</label>
        <input id="inc-foto" type="file" accept="image/jpeg,image/png" onChange={(e) => setArchivo(e.target.files?.[0] || null)} />
      </Dialog>

    </div>
  )
}

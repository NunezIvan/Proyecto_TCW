import { useCallback, useEffect, useState } from 'react'
import { Button } from 'primereact/button'
import { Checkbox } from 'primereact/checkbox'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Dialog } from 'primereact/dialog'
import { Dropdown } from 'primereact/dropdown'
import { InputNumber } from 'primereact/inputnumber'
import { InputText } from 'primereact/inputtext'
import { InputTextarea } from 'primereact/inputtextarea'
import { Message } from 'primereact/message'
import { useAuth } from '../../../lib/auth.jsx'
import { useVista } from '../../../lib/vista.jsx'
import { usePermisos } from '../../../lib/permisos.js'
import { kanchaApi } from '../../../lib/kancha.js'

const TIPOS = [
  { label: 'Aula', value: 'AULA' },
  { label: 'Laboratorio', value: 'LABORATORIO' },
  { label: 'Auditorio', value: 'AUDITORIO' },
  { label: 'Deporte', value: 'DEPORTE' },
  { label: 'Otro', value: 'OTRO' },
]
const VACIO = { codigo: '', nombre: '', tipo: 'AULA', facultadCodigo: 'F0620', ubicacion: '', capacidad: 30, descripcion: '', tarifaHora: 0, requiereAprobacion: true, activo: true, orden: 0 }

export default function KanchaMantenimiento() {
  const { session } = useAuth()
  const { facultades, facultad } = useVista()
  const { puedeEditarKancha, puedeEditarCategoriasKancha } = usePermisos()
  const [tab, setTab] = useState('espacios')
  const [espacios, setEspacios] = useState([])
  const [categorias, setCategorias] = useState([])
  const [espacio, setEspacio] = useState(null)
  const [categoria, setCategoria] = useState(null)
  const [error, setError] = useState(null)
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => {
    try {
      const [e, c] = await Promise.all([kanchaApi.adminEspacios(session.token), kanchaApi.adminCategorias(session.token)])
      setEspacios(e)
      setCategorias(c)
    } catch (err) { setError(err.message) }
  }, [session.token])
  useEffect(() => { cargar() }, [cargar])

  const guardarEspacio = async () => {
    setGuardando(true); setError(null)
    try {
      if (espacio.id) await kanchaApi.adminEditarEspacio(session.token, espacio.id, espacio)
      else await kanchaApi.adminCrearEspacio(session.token, espacio)
      setEspacio(null); await cargar()
    } catch (err) { setError(err.message) } finally { setGuardando(false) }
  }
  const guardarCategoria = async () => {
    setGuardando(true); setError(null)
    try {
      await kanchaApi.adminGuardarCategoria(session.token, categoria.id, categoria)
      setCategoria(null); await cargar()
    } catch (err) { setError(err.message) } finally { setGuardando(false) }
  }

  return (
    <div className="katu-admin kancha-admin">
      <div className="katu-admin-tabs">
        <div className="wallet-tabs" role="tablist">
          <button type="button" className={`wallet-tab ${tab === 'espacios' ? 'activa' : ''}`} onClick={() => setTab('espacios')}>Espacios</button>
          <button type="button" className={`wallet-tab ${tab === 'categorias' ? 'activa' : ''}`} onClick={() => setTab('categorias')}>Categorías de incidencia</button>
        </div>
      </div>
      {error && <Message severity="error" text={error} className="w-full mb-3" />}
      {tab === 'espacios' && (
        <>
          <div className="katu-admin-encabezado flex align-items-center justify-content-between gap-2 flex-wrap">
            <div><h2 style={{ margin: 0 }}>Espacios</h2><p style={{ margin: 0, color: 'var(--text-color-secondary)' }}>Aulas, laboratorios, auditorios y recintos.</p></div>
            {puedeEditarKancha && <Button label="Nuevo espacio" icon="pi pi-plus" onClick={() => setEspacio({ ...VACIO, facultadCodigo: facultad?.codigo || facultades[0]?.codigo || 'F0620' })} />}
          </div>
          <DataTable value={espacios} dataKey="id" paginator rows={10} size="small">
            <Column header="Código" field="codigo" />
            <Column header="Nombre" field="nombre" />
            <Column header="Tipo" field="tipo" />
            <Column header="Facultad" field="facultadCodigo" />
            <Column header="Capacidad" field="capacidad" />
            <Column header="Tarifa" body={(row) => `S/ ${Number(row.tarifaHora || 0).toFixed(2)}`} />
            <Column header="Estado" body={(row) => (row.activo ? 'Activo' : 'Inactivo')} />
            <Column header="Acciones" body={(row) => (puedeEditarKancha ? <Button label="Editar" size="small" text onClick={() => setEspacio({ ...row })} /> : null)} />
          </DataTable>
        </>
      )}
      {tab === 'categorias' && (
        <>
          <div className="katu-admin-encabezado flex align-items-center justify-content-between gap-2 flex-wrap">
            <div><h2 style={{ margin: 0 }}>Categorías de incidencia</h2><p style={{ margin: 0, color: 'var(--text-color-secondary)' }}>Clasificación de los reportes.</p></div>
            {puedeEditarCategoriasKancha && <Button label="Nueva categoría" icon="pi pi-plus" onClick={() => setCategoria({ nombre: '', icono: 'pi-exclamation-circle', activo: true, orden: 0 })} />}
          </div>
          <DataTable value={categorias} dataKey="id" size="small">
            <Column header="Nombre" field="nombre" />
            <Column header="Icono" field="icono" />
            <Column header="Estado" body={(row) => (row.activo ? 'Activa' : 'Inactiva')} />
            <Column header="Acciones" body={(row) => (puedeEditarCategoriasKancha ? <Button label="Editar" size="small" text onClick={() => setCategoria({ ...row })} /> : null)} />
          </DataTable>
        </>
      )}

      <Dialog className="kancha-dialog" header={espacio?.id ? 'Editar espacio' : 'Nuevo espacio'} visible={espacio !== null} style={{ width: 'min(640px, 94vw)' }} onHide={() => setEspacio(null)} footer={<div className="flex justify-content-end gap-2"><Button label="Cancelar" text onClick={() => setEspacio(null)} /><Button label="Guardar" icon="pi pi-save" loading={guardando} onClick={guardarEspacio} /></div>}>
        {espacio && (
          <div className="kancha-form-grid">
            <div><label>Código</label><InputText value={espacio.codigo} onChange={(e) => setEspacio({ ...espacio, codigo: e.target.value })} /></div>
            <div><label>Nombre</label><InputText value={espacio.nombre} onChange={(e) => setEspacio({ ...espacio, nombre: e.target.value })} /></div>
            <div><label>Tipo</label><Dropdown value={espacio.tipo} options={TIPOS} onChange={(e) => setEspacio({ ...espacio, tipo: e.value })} /></div>
            <div><label>Facultad</label><Dropdown value={espacio.facultadCodigo} options={facultades} optionLabel="nombre" optionValue="codigo" onChange={(e) => setEspacio({ ...espacio, facultadCodigo: e.value })} /></div>
            <div><label>Ubicación</label><InputText value={espacio.ubicacion} onChange={(e) => setEspacio({ ...espacio, ubicacion: e.target.value })} /></div>
            <div><label>Capacidad</label><InputNumber value={espacio.capacidad} min={0} onValueChange={(e) => setEspacio({ ...espacio, capacidad: e.value || 0 })} /></div>
            <div><label>Tarifa por hora</label><InputNumber value={espacio.tarifaHora} min={0} mode="currency" currency="PEN" onValueChange={(e) => setEspacio({ ...espacio, tarifaHora: e.value || 0 })} /></div>
            <div><label>Orden</label><InputNumber value={espacio.orden} min={0} onValueChange={(e) => setEspacio({ ...espacio, orden: e.value || 0 })} /></div>
            <div className="kancha-form-full"><label>Descripción</label><InputTextarea rows={2} value={espacio.descripcion || ''} onChange={(e) => setEspacio({ ...espacio, descripcion: e.target.value })} /></div>
            <div className="flex align-items-center gap-2"><Checkbox checked={espacio.requiereAprobacion} onChange={(e) => setEspacio({ ...espacio, requiereAprobacion: e.checked })} /><label>Requiere aprobación</label></div>
            <div className="flex align-items-center gap-2"><Checkbox checked={espacio.activo} onChange={(e) => setEspacio({ ...espacio, activo: e.checked })} /><label>Activo</label></div>
          </div>
        )}
      </Dialog>

      <Dialog className="kancha-dialog" header={categoria?.id ? 'Editar categoría' : 'Nueva categoría'} visible={categoria !== null} style={{ width: 'min(480px, 94vw)' }} onHide={() => setCategoria(null)} footer={<div className="flex justify-content-end gap-2"><Button label="Cancelar" text onClick={() => setCategoria(null)} /><Button label="Guardar" icon="pi pi-save" loading={guardando} onClick={guardarCategoria} /></div>}>
        {categoria && (
          <div className="flex flex-column gap-2">
            <label>Nombre</label><InputText value={categoria.nombre} onChange={(e) => setCategoria({ ...categoria, nombre: e.target.value })} />
            <label>Icono</label><InputText value={categoria.icono} onChange={(e) => setCategoria({ ...categoria, icono: e.target.value })} />
            <div className="flex align-items-center gap-2"><Checkbox checked={categoria.activo} onChange={(e) => setCategoria({ ...categoria, activo: e.checked })} /><label>Activa</label></div>
          </div>
        )}
      </Dialog>
    </div>
  )
}

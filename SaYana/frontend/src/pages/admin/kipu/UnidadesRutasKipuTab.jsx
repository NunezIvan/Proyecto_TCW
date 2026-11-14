import { useCallback, useEffect, useMemo, useState } from 'react'
import { Button } from 'primereact/button'
import { Checkbox } from 'primereact/checkbox'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Dialog } from 'primereact/dialog'
import { Dropdown } from 'primereact/dropdown'
import { InputNumber } from 'primereact/inputnumber'
import { InputText } from 'primereact/inputtext'
import { Message } from 'primereact/message'
import { useAuth } from '../../../lib/auth.jsx'
import { kipuApi } from '../../../lib/kipu.js'

const vacia = { facultadCodigo: '', codigo: '', nombre: '', orden: 1, activo: true }

export default function UnidadesRutasKipuTab({ puedeEditar }) {
  const { session } = useAuth()
  const [dependencias, setDependencias] = useState([])
  const [tramites, setTramites] = useState([])
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [edicion, setEdicion] = useState(null)
  const [personalDe, setPersonalDe] = useState(null)
  const [personal, setPersonal] = useState([])
  const [seleccion, setSeleccion] = useState([])
  const [tramiteRuta, setTramiteRuta] = useState(null)
  const [pasos, setPasos] = useState([])
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => {
    setCargando(true)
    setError(null)
    try {
      const [unidades, listaTramites] = await Promise.all([
        kipuApi.adminDependencias(session.token),
        kipuApi.adminTramites(session.token),
      ])
      setDependencias(unidades)
      setTramites(listaTramites)
    } catch (err) {
      setError(err.message)
    } finally {
      setCargando(false)
    }
  }, [session.token])

  useEffect(() => {
    cargar()
  }, [cargar])

  const facultades = useMemo(() => {
    const mapa = new Map()
    tramites.forEach((tramite) => mapa.set(tramite.facultadCodigo, tramite.facultadNombre))
    dependencias.forEach((unidad) => {
      if (!mapa.has(unidad.facultadCodigo)) mapa.set(unidad.facultadCodigo, unidad.facultadCodigo)
    })
    return [...mapa.entries()].map(([codigo, nombre]) => ({ label: nombre, value: codigo }))
  }, [tramites, dependencias])

  const unidadesDeFacultad = (facultadCodigo) =>
    dependencias
      .filter((unidad) => unidad.facultadCodigo === facultadCodigo)
      .map((unidad) => ({ label: unidad.nombre, value: unidad.id }))

  const guardarUnidad = async () => {
    setGuardando(true)
    setError(null)
    try {
      const cuerpo = {
        facultadCodigo: edicion.facultadCodigo,
        codigo: edicion.codigo,
        nombre: edicion.nombre,
        orden: edicion.orden,
        activo: edicion.activo,
      }
      if (edicion.id) {
        await kipuApi.adminEditarDependencia(session.token, edicion.id, cuerpo)
      } else {
        await kipuApi.adminCrearDependencia(session.token, cuerpo)
      }
      setEdicion(null)
      await cargar()
    } catch (err) {
      setError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const abrirPersonal = async (unidad) => {
    setPersonalDe(unidad)
    setError(null)
    try {
      const lista = await kipuApi.adminPersonal(session.token, unidad.id)
      setPersonal(lista)
      setSeleccion(lista.filter((item) => item.asignado).map((item) => item.id))
    } catch (err) {
      setError(err.message)
    }
  }

  const guardarPersonal = async () => {
    setGuardando(true)
    setError(null)
    try {
      await kipuApi.adminGuardarPersonal(session.token, personalDe.id, seleccion)
      setPersonalDe(null)
    } catch (err) {
      setError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const cargarRuta = async (tramite) => {
    setTramiteRuta(tramite)
    setError(null)
    try {
      setPasos(await kipuApi.adminRuta(session.token, tramite.id))
    } catch (err) {
      setError(err.message)
      setPasos([])
    }
  }

  const guardarRuta = async () => {
    if (!tramiteRuta) return
    setGuardando(true)
    setError(null)
    try {
      setPasos(
        await kipuApi.adminGuardarRuta(
          session.token,
          tramiteRuta.id,
          pasos.map((paso) => ({ dependenciaId: paso.dependenciaId, plazoDias: paso.plazoDias })),
        ),
      )
    } catch (err) {
      setError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const agregarPaso = () => {
    const unidades = unidadesDeFacultad(tramiteRuta?.facultadCodigo)
    setPasos((lista) => [...lista, { dependenciaId: unidades[0]?.value || null, plazoDias: 3 }])
  }

  return (
    <div data-testid="kipu-unidades-tab">
      <div className="katu-admin-encabezado flex align-items-center justify-content-between gap-2 flex-wrap">
        <div>
          <h2 style={{ fontSize: '1.25rem', margin: '0 0 0.25rem' }}>Unidades y rutas</h2>
          <p style={{ color: 'var(--text-color-secondary)', margin: 0 }}>
            Dependencias por facultad, personal asignado y secuencia de revisión por trámite.
          </p>
        </div>
        {puedeEditar && (
          <Button
            label="Nueva unidad"
            icon="pi pi-plus"
            onClick={() => setEdicion({ ...vacia, facultadCodigo: facultades[0]?.value || '' })}
            data-testid="kipu-nueva-unidad"
          />
        )}
      </div>

      {error && <Message severity="error" text={error} className="w-full mb-3" />}

      <DataTable value={dependencias} loading={cargando} dataKey="id" size="small" paginator rows={10}>
        <Column header="Facultad" field="facultadCodigo" />
        <Column header="Código" field="codigo" />
        <Column header="Unidad" field="nombre" />
        <Column header="Orden" field="orden" />
        <Column header="Estado" body={(row) => (row.activo ? 'Activa' : 'Inactiva')} />
        <Column
          header="Acciones"
          body={(row) => (
            <span className="flex gap-1">
              {puedeEditar && (
                <Button
                  label="Editar"
                  size="small"
                  text
                  onClick={() => setEdicion({ ...row, id: row.id || undefined })}
                />
              )}
              <Button label="Personal" size="small" text onClick={() => abrirPersonal(row)} />
            </span>
          )}
        />
      </DataTable>

      <div className="kipu-route-editor">
        <h3>Ruta por trámite</h3>
        <Dropdown
          value={tramiteRuta}
          options={tramites}
          optionLabel="nombre"
          placeholder="Selecciona un trámite"
          onChange={(e) => cargarRuta(e.value)}
          filter
          data-testid="kipu-ruta-tramite"
        />
        {tramiteRuta && (
          <>
            <div className="kipu-route-pasos">
              {pasos.map((paso, indice) => (
                <div className="kipu-route-paso" key={`${paso.dependenciaId}-${indice}`}>
                  <span className="kipu-route-orden">{indice + 1}</span>
                  <Dropdown
                    value={paso.dependenciaId}
                    options={unidadesDeFacultad(tramiteRuta.facultadCodigo)}
                    onChange={(e) =>
                      setPasos((lista) =>
                        lista.map((item, i) => (i === indice ? { ...item, dependenciaId: e.value } : item)),
                      )
                    }
                    disabled={!puedeEditar}
                  />
                  <InputNumber
                    value={paso.plazoDias}
                    min={1}
                    suffix=" días"
                    onChange={(e) =>
                      setPasos((lista) =>
                        lista.map((item, i) => (i === indice ? { ...item, plazoDias: e.value || 1 } : item)),
                      )
                    }
                    disabled={!puedeEditar}
                  />
                  {puedeEditar && (
                    <Button
                      icon="pi pi-trash"
                      text
                      severity="danger"
                      aria-label="Quitar paso"
                      onClick={() => setPasos((lista) => lista.filter((_, i) => i !== indice))}
                    />
                  )}
                </div>
              ))}
            </div>
            {puedeEditar && (
              <div className="flex gap-2 mt-2">
                <Button label="Agregar paso" icon="pi pi-plus" text onClick={agregarPaso} />
                <Button
                  label="Guardar ruta"
                  icon="pi pi-save"
                  loading={guardando}
                  onClick={guardarRuta}
                  data-testid="kipu-guardar-ruta"
                />
              </div>
            )}
          </>
        )}
      </div>

      <Dialog
        header={edicion?.id ? 'Editar unidad' : 'Nueva unidad'}
        visible={edicion !== null}
        style={{ width: 'min(520px, 94vw)' }}
        onHide={() => setEdicion(null)}
        footer={
          <div className="flex justify-content-end gap-2">
            <Button label="Cancelar" text onClick={() => setEdicion(null)} />
            <Button label="Guardar" icon="pi pi-save" loading={guardando} onClick={guardarUnidad} />
          </div>
        }
      >
        <div className="flex flex-column gap-2">
          {error && <Message severity="error" text={error} className="w-full" />}
          <label htmlFor="unidad-facultad">Facultad</label>
          <Dropdown
            inputId="unidad-facultad"
            value={edicion?.facultadCodigo}
            options={facultades}
            onChange={(e) => setEdicion((prev) => ({ ...prev, facultadCodigo: e.value }))}
            disabled={Boolean(edicion?.id)}
          />
          <label htmlFor="unidad-codigo">Código</label>
          <InputText
            id="unidad-codigo"
            value={edicion?.codigo || ''}
            onChange={(e) => setEdicion((prev) => ({ ...prev, codigo: e.target.value }))}
            disabled={Boolean(edicion?.id)}
          />
          <label htmlFor="unidad-nombre">Nombre</label>
          <InputText
            id="unidad-nombre"
            value={edicion?.nombre || ''}
            onChange={(e) => setEdicion((prev) => ({ ...prev, nombre: e.target.value }))}
          />
          <label htmlFor="unidad-orden">Orden</label>
          <InputNumber
            inputId="unidad-orden"
            value={edicion?.orden}
            min={0}
            onChange={(e) => setEdicion((prev) => ({ ...prev, orden: e.value || 0 }))}
          />
          <div className="flex align-items-center gap-2">
            <Checkbox
              inputId="unidad-activa"
              checked={Boolean(edicion?.activo)}
              onChange={(e) => setEdicion((prev) => ({ ...prev, activo: e.checked }))}
            />
            <label htmlFor="unidad-activa">Activa</label>
          </div>
        </div>
      </Dialog>

      <Dialog
        header={`Personal · ${personalDe?.nombre || ''}`}
        visible={personalDe !== null}
        style={{ width: 'min(520px, 94vw)' }}
        onHide={() => setPersonalDe(null)}
        footer={
          <div className="flex justify-content-end gap-2">
            <Button label="Cancelar" text onClick={() => setPersonalDe(null)} />
            {puedeEditar && (
              <Button label="Guardar personal" icon="pi pi-save" loading={guardando} onClick={guardarPersonal} />
            )}
          </div>
        }
      >
        <div className="flex flex-column gap-2">
          {personal.map((persona) => (
            <div className="flex align-items-center gap-2" key={persona.id}>
              <Checkbox
                inputId={`personal-${persona.id}`}
                checked={seleccion.includes(persona.id)}
                disabled={!puedeEditar}
                onChange={(e) =>
                  setSeleccion((lista) =>
                    e.checked ? [...lista, persona.id] : lista.filter((id) => id !== persona.id),
                  )
                }
              />
              <label htmlFor={`personal-${persona.id}`}>
                {persona.nombre} · {persona.correo}
              </label>
            </div>
          ))}
        </div>
      </Dialog>
    </div>
  )
}

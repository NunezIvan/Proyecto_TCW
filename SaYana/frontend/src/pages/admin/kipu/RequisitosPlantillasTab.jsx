import { useCallback, useEffect, useMemo, useState } from 'react'
import { Button } from 'primereact/button'
import { Checkbox } from 'primereact/checkbox'
import { Column } from 'primereact/column'
import { confirmDialog } from 'primereact/confirmdialog'
import { DataTable } from 'primereact/datatable'
import { Dialog } from 'primereact/dialog'
import { Dropdown } from 'primereact/dropdown'
import { InputNumber } from 'primereact/inputnumber'
import { InputText } from 'primereact/inputtext'
import { InputTextarea } from 'primereact/inputtextarea'
import { Message } from 'primereact/message'
import { Tag } from 'primereact/tag'
import { descargarBlob, kipuApi } from '../../../lib/kipu.js'

const VACIO = {
  nombre: '',
  descripcion: '',
  obligatorio: true,
  admiteArchivo: true,
  condicionPerfil: null,
  orden: 0,
}

const PERFILES = [
  { label: 'Todos los perfiles', value: null },
  { label: 'Estudiante', value: 'ESTUDIANTE' },
  { label: 'Docente', value: 'DOCENTE' },
  { label: 'Investigador', value: 'INVESTIGADOR' },
  { label: 'Administrativo', value: 'ADMINISTRATIVO' },
]

export default function RequisitosPlantillasTab({ token, puedeEditar, facultadesPermitidas }) {
  const [tramites, setTramites] = useState([])
  const [tramiteId, setTramiteId] = useState(null)
  const [requisitos, setRequisitos] = useState([])
  const [plantillas, setPlantillas] = useState([])
  const [error, setError] = useState(null)
  const [errorDialogo, setErrorDialogo] = useState(null)
  const [datos, setDatos] = useState(null)
  const [guardando, setGuardando] = useState(false)
  const [subiendo, setSubiendo] = useState(false)
  const [nombrePlantilla, setNombrePlantilla] = useState('')
  const [archivoPlantilla, setArchivoPlantilla] = useState(null)

  useEffect(() => {
    kipuApi
      .adminTramites(token)
      .then((lista) => {
        setTramites(lista)
        setTramiteId((previo) => previo || lista[0]?.id || null)
      })
      .catch((err) => setError(err.message))
  }, [token])

  const opcionesTramite = useMemo(
    () => tramites.map((tramite) => ({ label: `${tramite.codigo} · ${tramite.nombre}`, value: tramite.id })),
    [tramites],
  )

  const cargar = useCallback(async () => {
    if (!tramiteId) {
      return
    }
    try {
      const [reqs, plant] = await Promise.all([
        kipuApi.adminRequisitos(token, tramiteId),
        kipuApi.adminPlantillas(token, tramiteId),
      ])
      setRequisitos(reqs)
      setPlantillas(plant)
    } catch (err) {
      setError(err.message)
    }
  }, [token, tramiteId])

  useEffect(() => {
    cargar()
  }, [cargar])

  const abrir = (requisito) => {
    setErrorDialogo(null)
    setDatos(requisito ? { ...requisito } : { ...VACIO, orden: requisitos.length + 1 })
  }

  const cambiar = (campo, valor) => setDatos((prev) => ({ ...prev, [campo]: valor }))

  const guardar = async () => {
    setGuardando(true)
    setErrorDialogo(null)
    try {
      const cuerpo = {
        nombre: datos.nombre,
        descripcion: datos.descripcion,
        obligatorio: Boolean(datos.obligatorio),
        admiteArchivo: Boolean(datos.admiteArchivo),
        orden: datos.orden ?? 0,
      }
      if (datos.id) {
        await kipuApi.adminEditarRequisito(token, tramiteId, datos.id, cuerpo)
      } else {
        await kipuApi.adminCrearRequisito(token, tramiteId, cuerpo)
      }
      setDatos(null)
      await cargar()
    } catch (err) {
      setErrorDialogo(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const eliminarRequisito = (requisito) => {
    confirmDialog({
      message: `¿Eliminar el requisito ${requisito.nombre}?`,
      header: 'Confirmar eliminación',
      icon: 'pi pi-exclamation-triangle',
      acceptLabel: 'Eliminar',
      rejectLabel: 'Cancelar',
      accept: async () => {
        try {
          await kipuApi.adminEliminarRequisito(token, tramiteId, requisito.id)
          await cargar()
        } catch (err) {
          setError(err.message)
        }
      },
    })
  }

  const subirPlantilla = async () => {
    if (!archivoPlantilla) {
      return
    }
    setSubiendo(true)
    setError(null)
    try {
      await kipuApi.adminSubirPlantilla(token, tramiteId, archivoPlantilla, nombrePlantilla, '')
      setArchivoPlantilla(null)
      setNombrePlantilla('')
      await cargar()
    } catch (err) {
      setError(err.message)
    } finally {
      setSubiendo(false)
    }
  }

  const descargarPlantilla = async (plantilla) => {
    try {
      const blob = await kipuApi.descargar(token, plantilla.url)
      descargarBlob(blob, plantilla.archivoNombre)
    } catch (err) {
      setError(err.message)
    }
  }

  const eliminarPlantilla = (plantilla) => {
    confirmDialog({
      message: `¿Eliminar la plantilla ${plantilla.nombre}?`,
      header: 'Confirmar eliminación',
      icon: 'pi pi-exclamation-triangle',
      acceptLabel: 'Eliminar',
      rejectLabel: 'Cancelar',
      accept: async () => {
        try {
          await kipuApi.adminEliminarPlantilla(token, tramiteId, plantilla.id)
          await cargar()
        } catch (err) {
          setError(err.message)
        }
      },
    })
  }

  return (
    <div className="flex flex-column gap-3">
      <div className="flex align-items-center justify-content-between gap-3 flex-wrap">
        <div className="flex align-items-center gap-2">
          <span className="kipu-label">Trámite</span>
          <Dropdown
            value={tramiteId}
            options={opcionesTramite}
            filter
            onChange={(e) => setTramiteId(e.value)}
            style={{ minWidth: '320px' }}
          />
        </div>
        {puedeEditar && <Button label="Nuevo requisito" icon="pi pi-plus" onClick={() => abrir(null)} />}
      </div>

      {error && <Message severity="error" text={error} className="w-full" />}

      <h3 className="m-0">Requisitos</h3>
      <DataTable value={requisitos} dataKey="id" emptyMessage="Sin requisitos">
        <Column field="nombre" header="Requisito" />
        <Column field="descripcion" header="Descripción" body={(requisito) => requisito.descripcion || '—'} />
        <Column
          header="Perfil"
          body={(requisito) => requisito.condicionPerfil || 'Todos'}
        />
        <Column
          header="Obligatorio"
          body={(requisito) => (
            <Tag value={requisito.obligatorio ? 'SÍ' : 'NO'} severity={requisito.obligatorio ? 'info' : 'secondary'} />
          )}
        />
        <Column header="Orden" field="orden" />
        {puedeEditar && (
          <Column
            header="Acciones"
            body={(requisito) => (
              <span className="flex gap-1">
                <Button icon="pi pi-pencil" text rounded aria-label="Editar" onClick={() => abrir(requisito)} />
                <Button
                  icon="pi pi-trash"
                  text
                  rounded
                  severity="danger"
                  aria-label="Eliminar"
                  onClick={() => eliminarRequisito(requisito)}
                />
              </span>
            )}
          />
        )}
      </DataTable>

      <h3 className="m-0">Plantillas de documentos</h3>
      <ul className="kipu-plantillas kipu-plantillas-admin">
        {plantillas.length === 0 && <li className="kipu-vacio">Sin plantillas cargadas.</li>}
        {plantillas.map((plantilla) => (
          <li key={plantilla.id}>
            <div>
              <strong>{plantilla.nombre}</strong>
              <span>{plantilla.archivoNombre}</span>
            </div>
            <div className="flex gap-1">
              <Button icon="pi pi-download" text rounded aria-label="Descargar" onClick={() => descargarPlantilla(plantilla)} />
              {puedeEditar && (
                <Button
                  icon="pi pi-trash"
                  text
                  rounded
                  severity="danger"
                  aria-label="Eliminar plantilla"
                  onClick={() => eliminarPlantilla(plantilla)}
                />
              )}
            </div>
          </li>
        ))}
      </ul>
      {puedeEditar && (
        <div className="flex align-items-center gap-2 flex-wrap">
          <InputText
            value={nombrePlantilla}
            onChange={(e) => setNombrePlantilla(e.target.value)}
            placeholder="Nombre de la plantilla (Anexo 01…)"
          />
          <input
            type="file"
            accept=".pdf,.jpg,.jpeg,.png"
            className="kipu-archivo"
            onChange={(e) => setArchivoPlantilla(e.target.files?.[0] || null)}
          />
          <Button
            label="Subir plantilla"
            icon="pi pi-upload"
            loading={subiendo}
            disabled={!archivoPlantilla}
            onClick={subirPlantilla}
          />
        </div>
      )}

      <Dialog
        blockScroll
        header={datos?.id ? 'Editar requisito' : 'Nuevo requisito'}
        visible={datos !== null}
        style={{ width: '460px' }}
        onHide={() => setDatos(null)}
        footer={
          <div className="flex justify-content-end gap-2">
            <Button label="Cancelar" text onClick={() => setDatos(null)} />
            <Button label="Guardar" icon="pi pi-save" loading={guardando} onClick={guardar} />
          </div>
        }
      >
        {datos && (
          <div className="flex flex-column gap-2">
            {errorDialogo && <Message severity="error" text={errorDialogo} className="w-full" />}
            <label htmlFor="req-nombre">Nombre</label>
            <InputText id="req-nombre" value={datos.nombre} onChange={(e) => cambiar('nombre', e.target.value)} />
            <label htmlFor="req-descripcion">Descripción</label>
            <InputTextarea
              id="req-descripcion"
              rows={2}
              value={datos.descripcion || ''}
              onChange={(e) => cambiar('descripcion', e.target.value)}
            />
            <label htmlFor="req-perfil">Perfil requerido</label>
            <Dropdown
              inputId="req-perfil"
              value={datos.condicionPerfil}
              options={PERFILES}
              onChange={(e) => cambiar('condicionPerfil', e.value)}
              placeholder="Todos los perfiles"
            />
            <label htmlFor="req-orden">Orden</label>
            <InputNumber
              inputId="req-orden"
              value={datos.orden ?? 0}
              min={0}
              onValueChange={(e) => cambiar('orden', e.value ?? 0)}
            />
            <div className="flex align-items-center gap-2">
              <Checkbox
                inputId="req-obligatorio"
                checked={Boolean(datos.obligatorio)}
                onChange={(e) => cambiar('obligatorio', e.checked)}
              />
              <label htmlFor="req-obligatorio">Obligatorio</label>
            </div>
            <div className="flex align-items-center gap-2">
              <Checkbox
                inputId="req-archivo"
                checked={Boolean(datos.admiteArchivo)}
                onChange={(e) => cambiar('admiteArchivo', e.checked)}
              />
              <label htmlFor="req-archivo">Admite archivo</label>
            </div>
          </div>
        )}
      </Dialog>
    </div>
  )
}

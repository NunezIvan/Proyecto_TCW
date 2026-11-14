import { useCallback, useEffect, useState } from 'react'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { confirmDialog } from 'primereact/confirmdialog'
import { DataTable } from 'primereact/datatable'
import { Dialog } from 'primereact/dialog'
import { InputNumber } from 'primereact/inputnumber'
import { InputText } from 'primereact/inputtext'
import { Message } from 'primereact/message'
import { katuAdminApi } from '../../../lib/katuAdmin.js'

const VACIO = { codigo: '', nombre: '', orden: 0 }

export default function FacultadesTab({ token, puedeEditar }) {
  const [items, setItems] = useState([])
  const [error, setError] = useState(null)
  const [errorDialogo, setErrorDialogo] = useState(null)
  const [datos, setDatos] = useState(null)
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => {
    try {
      setItems(await katuAdminApi.facultades(token))
    } catch (err) {
      setError(err.message)
    }
  }, [token])

  useEffect(() => {
    cargar()
  }, [cargar])

  const abrir = (facultad) => {
    setErrorDialogo(null)
    setDatos(facultad ? { ...facultad } : { ...VACIO })
  }

  const cambiar = (campo, valor) => setDatos((prev) => ({ ...prev, [campo]: valor }))

  const guardar = async () => {
    setGuardando(true)
    setErrorDialogo(null)
    try {
      const cuerpo = { codigo: datos.codigo, nombre: datos.nombre, orden: datos.orden }
      if (datos.id) {
        await katuAdminApi.editarFacultad(token, datos.id, cuerpo)
      } else {
        await katuAdminApi.crearFacultad(token, cuerpo)
      }
      setDatos(null)
      await cargar()
    } catch (err) {
      setErrorDialogo(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const eliminar = (facultad) => {
    confirmDialog({
      message: `¿Eliminar la facultad "${facultad.nombre}"?`,
      header: 'Confirmar eliminación',
      icon: 'pi pi-exclamation-triangle',
      acceptLabel: 'Eliminar',
      rejectLabel: 'Cancelar',
      accept: async () => {
        try {
          await katuAdminApi.eliminarFacultad(token, facultad.id)
          await cargar()
        } catch (err) {
          setError(err.message)
        }
      },
    })
  }

  return (
    <div>
      <div className="flex align-items-center justify-content-between gap-3 flex-wrap mb-3">
        <p className="m-0" style={{ color: 'var(--text-color-secondary)' }}>
          Facultades usadas por el selector “Vista para” y los precios por facultad.
        </p>
        {puedeEditar && <Button label="Nueva facultad" icon="pi pi-plus" onClick={() => abrir(null)} />}
      </div>
      {error && <Message severity="error" text={error} className="w-full mb-3" />}
      <DataTable value={items} dataKey="id" paginator rows={15} emptyMessage="Sin facultades">
        <Column field="orden" header="Orden" />
        <Column field="codigo" header="Código" />
        <Column field="nombre" header="Nombre" />
        {puedeEditar && (
          <Column
            header="Acciones"
            body={(f) => (
              <span className="flex gap-1">
                <Button icon="pi pi-pencil" text rounded aria-label="Editar" onClick={() => abrir(f)} />
                <Button
                  icon="pi pi-trash"
                  text
                  rounded
                  severity="danger"
                  aria-label="Eliminar"
                  onClick={() => eliminar(f)}
                />
              </span>
            )}
          />
        )}
      </DataTable>

      <Dialog

        blockScroll
        contentStyle={{ maxHeight: '60vh', overflowY: 'auto' }}
        header={datos?.id ? 'Editar facultad' : 'Nueva facultad'}
        visible={datos !== null}
        style={{ width: '480px' }}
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
            <label htmlFor="fac-codigo">Código</label>
            <InputText
              id="fac-codigo"
              value={datos.codigo}
              maxLength={20}
              placeholder="F0620"
              onChange={(e) => cambiar('codigo', e.target.value)}
            />
            <label htmlFor="fac-nombre">Nombre</label>
            <InputText
              id="fac-nombre"
              value={datos.nombre}
              maxLength={160}
              onChange={(e) => cambiar('nombre', e.target.value)}
            />
            <label htmlFor="fac-orden">Orden</label>
            <InputNumber
              inputId="fac-orden"
              value={datos.orden}
              min={0}
              onValueChange={(e) => cambiar('orden', e.value ?? 0)}
            />
          </div>
        )}
      </Dialog>
    </div>
  )
}

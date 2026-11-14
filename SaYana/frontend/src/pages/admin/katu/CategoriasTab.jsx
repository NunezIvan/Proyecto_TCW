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

const VACIO = { slug: '', nombre: '', icono: 'pi-tag', orden: 0 }

export default function CategoriasTab({ token, puedeEditar }) {
  const [items, setItems] = useState([])
  const [error, setError] = useState(null)
  const [errorDialogo, setErrorDialogo] = useState(null)
  const [datos, setDatos] = useState(null)
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => {
    try {
      setItems(await katuAdminApi.categorias(token))
    } catch (err) {
      setError(err.message)
    }
  }, [token])

  useEffect(() => {
    cargar()
  }, [cargar])

  const abrir = (categoria) => {
    setErrorDialogo(null)
    setDatos(categoria ? { ...categoria } : { ...VACIO })
  }

  const cambiar = (campo, valor) => setDatos((prev) => ({ ...prev, [campo]: valor }))

  const guardar = async () => {
    setGuardando(true)
    setErrorDialogo(null)
    try {
      const cuerpo = {
        slug: datos.slug,
        nombre: datos.nombre,
        icono: datos.icono,
        orden: datos.orden,
      }
      if (datos.id) {
        await katuAdminApi.editarCategoria(token, datos.id, cuerpo)
      } else {
        await katuAdminApi.crearCategoria(token, cuerpo)
      }
      setDatos(null)
      await cargar()
    } catch (err) {
      setErrorDialogo(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const eliminar = (categoria) => {
    confirmDialog({
      message: `¿Eliminar la categoría "${categoria.nombre}"?`,
      header: 'Confirmar eliminación',
      icon: 'pi pi-exclamation-triangle',
      acceptLabel: 'Eliminar',
      rejectLabel: 'Cancelar',
      accept: async () => {
        try {
          await katuAdminApi.eliminarCategoria(token, categoria.id)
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
          Categorías del catálogo, con ícono y orden de aparición.
        </p>
        {puedeEditar && <Button label="Nueva categoría" icon="pi pi-plus" onClick={() => abrir(null)} />}
      </div>
      {error && <Message severity="error" text={error} className="w-full mb-3" />}
      <DataTable value={items} dataKey="id" paginator rows={10} emptyMessage="Sin categorías">
        <Column field="orden" header="Orden" />
        <Column field="slug" header="Slug" />
        <Column field="nombre" header="Nombre" />
        <Column
          header="Ícono"
          body={(c) => (
            <span className="flex align-items-center gap-2">
              <i className={`pi ${c.icono || 'pi-tag'}`} aria-hidden="true" /> {c.icono}
            </span>
          )}
        />
        {puedeEditar && (
          <Column
            header="Acciones"
            body={(c) => (
              <span className="flex gap-1">
                <Button icon="pi pi-pencil" text rounded aria-label="Editar" onClick={() => abrir(c)} />
                <Button
                  icon="pi pi-trash"
                  text
                  rounded
                  severity="danger"
                  aria-label="Eliminar"
                  onClick={() => eliminar(c)}
                />
              </span>
            )}
          />
        )}
      </DataTable>

      <Dialog

        blockScroll
        contentStyle={{ maxHeight: '60vh', overflowY: 'auto' }}
        header={datos?.id ? 'Editar categoría' : 'Nueva categoría'}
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
            <label htmlFor="cat-slug">Slug</label>
            <InputText
              id="cat-slug"
              value={datos.slug}
              maxLength={60}
              onChange={(e) => cambiar('slug', e.target.value)}
            />
            <label htmlFor="cat-nombre">Nombre</label>
            <InputText
              id="cat-nombre"
              value={datos.nombre}
              maxLength={120}
              onChange={(e) => cambiar('nombre', e.target.value)}
            />
            <label htmlFor="cat-icono">Ícono (PrimeIcons)</label>
            <InputText
              id="cat-icono"
              value={datos.icono || ''}
              maxLength={60}
              placeholder="pi-tag"
              onChange={(e) => cambiar('icono', e.target.value)}
            />
            <label htmlFor="cat-orden">Orden</label>
            <InputNumber
              inputId="cat-orden"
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

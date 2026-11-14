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
import { katuAdminApi } from '../../../lib/katuAdmin.js'
import { urlImagen } from '../../../lib/katu.js'
import ImagenCampo from './ImagenCampo.jsx'

const VACIO = {
  codigo: '',
  nombre: '',
  descripcion: '',
  precio: 0,
  imagen: null,
  activo: true,
  items: [],
}

export default function PacksTab({ token, puedeEditar }) {
  const [items, setItems] = useState([])
  const [servicios, setServicios] = useState([])
  const [error, setError] = useState(null)
  const [errorDialogo, setErrorDialogo] = useState(null)
  const [datos, setDatos] = useState(null)
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => {
    try {
      const [packs, listaServicios] = await Promise.all([
        katuAdminApi.packs(token),
        katuAdminApi.servicios(token),
      ])
      setItems(packs)
      setServicios(listaServicios)
    } catch (err) {
      setError(err.message)
    }
  }, [token])

  useEffect(() => {
    cargar()
  }, [cargar])

  const opcionesServicio = useMemo(
    () => servicios.map((s) => ({ label: `${s.codigo} · ${s.nombre}`, value: s.id })),
    [servicios],
  )

  const abrir = (pack) => {
    setErrorDialogo(null)
    setDatos(
      pack
        ? { ...pack, items: pack.items.map((i) => ({ servicioId: i.servicioId, cantidad: i.cantidad })) }
        : { ...VACIO, items: [] },
    )
  }

  const cambiar = (campo, valor) => setDatos((prev) => ({ ...prev, [campo]: valor }))

  const cambiarItem = (indice, campo, valor) =>
    setDatos((prev) => ({
      ...prev,
      items: prev.items.map((item, i) => (i === indice ? { ...item, [campo]: valor } : item)),
    }))

  const agregarItem = () =>
    setDatos((prev) => ({ ...prev, items: [...prev.items, { servicioId: null, cantidad: 1 }] }))

  const quitarItem = (indice) =>
    setDatos((prev) => ({ ...prev, items: prev.items.filter((_, i) => i !== indice) }))

  const guardar = async () => {
    const limpios = datos.items
      .filter((item) => item.servicioId)
      .map((item) => ({ servicioId: item.servicioId, cantidad: item.cantidad || 1 }))
    if (limpios.length === 0) {
      setErrorDialogo('Agrega al menos un servicio al pack')
      return
    }
    setGuardando(true)
    setErrorDialogo(null)
    try {
      const cuerpo = {
        codigo: datos.codigo,
        nombre: datos.nombre,
        descripcion: datos.descripcion,
        precio: datos.precio,
        imagen: datos.imagen,
        activo: datos.activo,
        items: limpios,
      }
      if (datos.id) {
        await katuAdminApi.editarPack(token, datos.id, cuerpo)
      } else {
        await katuAdminApi.crearPack(token, cuerpo)
      }
      setDatos(null)
      await cargar()
    } catch (err) {
      setErrorDialogo(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const cambiarEstado = async (pack) => {
    try {
      await katuAdminApi.estadoPack(token, pack.id, !pack.activo)
      await cargar()
    } catch (err) {
      setError(err.message)
    }
  }

  const eliminar = (pack) => {
    confirmDialog({
      message: `¿Eliminar el pack "${pack.nombre}"?`,
      header: 'Confirmar eliminación',
      icon: 'pi pi-exclamation-triangle',
      acceptLabel: 'Eliminar',
      rejectLabel: 'Cancelar',
      accept: async () => {
        try {
          await katuAdminApi.eliminarPack(token, pack.id)
          await cargar()
        } catch (err) {
          setError(err.message)
        }
      },
    })
  }

  const miniatura = (pack) => {
    const vista = urlImagen(pack.imagen)
    return vista ? (
      <img className="katu-admin-thumb" src={vista} alt="" />
    ) : (
      <span className="katu-admin-thumb vacio">
        <i className="pi pi-box" aria-hidden="true" />
      </span>
    )
  }

  return (
    <div>
      <div className="flex align-items-center justify-content-between gap-3 flex-wrap mb-3">
        <p className="m-0" style={{ color: 'var(--text-color-secondary)' }}>
          Packs con precio especial y los servicios que incluyen.
        </p>
        {puedeEditar && <Button label="Nuevo pack" icon="pi pi-plus" onClick={() => abrir(null)} />}
      </div>
      {error && <Message severity="error" text={error} className="w-full mb-3" />}
      <DataTable value={items} dataKey="id" paginator rows={10} emptyMessage="Sin packs">
        <Column header="Imagen" body={miniatura} />
        <Column field="codigo" header="Código" />
        <Column field="nombre" header="Nombre" />
        <Column header="Ítems" body={(p) => p.items.length} />
        <Column header="Precio" body={(p) => `S/ ${Number(p.precio).toFixed(2)}`} />
        <Column
          header="Estado"
          body={(p) => (
            <Tag value={p.activo ? 'ACTIVO' : 'INACTIVO'} severity={p.activo ? 'success' : 'danger'} />
          )}
        />
        {puedeEditar && (
          <Column
            header="Acciones"
            body={(p) => (
              <span className="flex gap-1">
                <Button icon="pi pi-pencil" text rounded aria-label="Editar" onClick={() => abrir(p)} />
                <Button
                  icon={p.activo ? 'pi pi-ban' : 'pi pi-check'}
                  text
                  rounded
                  severity={p.activo ? 'danger' : 'success'}
                  aria-label={p.activo ? 'Desactivar' : 'Activar'}
                  onClick={() => cambiarEstado(p)}
                />
                <Button
                  icon="pi pi-trash"
                  text
                  rounded
                  severity="danger"
                  aria-label="Eliminar"
                  onClick={() => eliminar(p)}
                />
              </span>
            )}
          />
        )}
      </DataTable>

      <Dialog

        blockScroll
        contentStyle={{ maxHeight: '60vh', overflowY: 'auto' }}
        header={datos?.id ? 'Editar pack' : 'Nuevo pack'}
        visible={datos !== null}
        style={{ width: '600px' }}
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
            <div className="katu-form-grid">
              <div>
                <label htmlFor="pack-codigo">Código</label>
                <InputText
                  id="pack-codigo"
                  value={datos.codigo}
                  maxLength={30}
                  onChange={(e) => cambiar('codigo', e.target.value)}
                />
              </div>
              <div>
                <label htmlFor="pack-precio">Precio</label>
                <InputNumber
                  inputId="pack-precio"
                  value={datos.precio}
                  mode="decimal"
                  minFractionDigits={2}
                  min={0}
                  onValueChange={(e) => cambiar('precio', e.value ?? 0)}
                />
              </div>
            </div>
            <label htmlFor="pack-nombre">Nombre</label>
            <InputText
              id="pack-nombre"
              value={datos.nombre}
              maxLength={200}
              onChange={(e) => cambiar('nombre', e.target.value)}
            />
            <label htmlFor="pack-descripcion">Descripción</label>
            <InputTextarea
              id="pack-descripcion"
              value={datos.descripcion || ''}
              rows={2}
              maxLength={400}
              autoResize
              onChange={(e) => cambiar('descripcion', e.target.value)}
            />
            <div className="flex align-items-center gap-2">
              <Checkbox
                inputId="pack-activo"
                checked={Boolean(datos.activo)}
                onChange={(e) => cambiar('activo', e.checked)}
              />
              <label htmlFor="pack-activo">Activo en el catálogo</label>
            </div>
            <label>Imagen</label>
            <ImagenCampo
              token={token}
              valor={datos.imagen}
              onChange={(imagen) => cambiar('imagen', imagen)}
              onError={setErrorDialogo}
            />
            <label className="mt-2">Servicios incluidos</label>
            <div className="katu-items-editor">
              {datos.items.map((item, indice) => (
                <div className="katu-item-fila" key={indice}>
                  <Dropdown
                    value={item.servicioId}
                    options={opcionesServicio}
                    filter
                    placeholder="Elige un servicio"
                    onChange={(e) => cambiarItem(indice, 'servicioId', e.value)}
                  />
                  <InputNumber
                    value={item.cantidad}
                    min={1}
                    showButtons
                    onValueChange={(e) => cambiarItem(indice, 'cantidad', e.value ?? 1)}
                  />
                  <Button
                    icon="pi pi-times"
                    text
                    rounded
                    severity="danger"
                    aria-label="Quitar servicio"
                    onClick={() => quitarItem(indice)}
                  />
                </div>
              ))}
              <Button label="Agregar servicio" icon="pi pi-plus" text onClick={agregarItem} />
            </div>
          </div>
        )}
      </Dialog>
    </div>
  )
}

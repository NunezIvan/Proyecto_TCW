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
  tipo: 'SERVICIO',
  categoriaId: null,
  precioInterno: 0,
  precioExterno: 0,
  incluyeTramites: 0,
  imagen: null,
  activo: true,
}

export default function ServiciosTab({ token, puedeEditar }) {
  const [items, setItems] = useState([])
  const [categorias, setCategorias] = useState([])
  const [error, setError] = useState(null)
  const [errorDialogo, setErrorDialogo] = useState(null)
  const [datos, setDatos] = useState(null)
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => {
    try {
      const [servicios, cats] = await Promise.all([
        katuAdminApi.servicios(token),
        katuAdminApi.categorias(token),
      ])
      setItems(servicios)
      setCategorias(cats)
    } catch (err) {
      setError(err.message)
    }
  }, [token])

  useEffect(() => {
    cargar()
  }, [cargar])

  const opcionesCategoria = useMemo(
    () => categorias.map((c) => ({ label: c.nombre, value: c.id })),
    [categorias],
  )

  const abrir = (servicio) => {
    setErrorDialogo(null)
    setDatos(servicio ? { ...servicio } : { ...VACIO })
  }

  const cambiar = (campo, valor) => setDatos((prev) => ({ ...prev, [campo]: valor }))

  const guardar = async () => {
    setGuardando(true)
    setErrorDialogo(null)
    try {
      const cuerpo = {
        codigo: datos.codigo,
        nombre: datos.nombre,
        descripcion: datos.descripcion,
        tipo: datos.tipo,
        categoriaId: datos.categoriaId,
        precioInterno: datos.precioInterno,
        precioExterno: datos.precioExterno,
        incluyeTramites: datos.incluyeTramites,
        imagen: datos.imagen,
        activo: datos.activo,
      }
      if (datos.id) {
        await katuAdminApi.editarServicio(token, datos.id, cuerpo)
      } else {
        await katuAdminApi.crearServicio(token, cuerpo)
      }
      setDatos(null)
      await cargar()
    } catch (err) {
      setErrorDialogo(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const cambiarEstado = async (servicio) => {
    try {
      await katuAdminApi.estadoServicio(token, servicio.id, !servicio.activo)
      await cargar()
    } catch (err) {
      setError(err.message)
    }
  }

  const eliminar = (servicio) => {
    confirmDialog({
      message: `¿Eliminar el servicio "${servicio.nombre}"?`,
      header: 'Confirmar eliminación',
      icon: 'pi pi-exclamation-triangle',
      acceptLabel: 'Eliminar',
      rejectLabel: 'Cancelar',
      accept: async () => {
        try {
          await katuAdminApi.eliminarServicio(token, servicio.id)
          await cargar()
        } catch (err) {
          setError(err.message)
        }
      },
    })
  }

  const miniatura = (servicio) => {
    const vista = urlImagen(servicio.imagen)
    return vista ? (
      <img className="katu-admin-thumb" src={vista} alt="" />
    ) : (
      <span className="katu-admin-thumb vacio">
        <i className="pi pi-image" aria-hidden="true" />
      </span>
    )
  }

  return (
    <div>
      <div className="flex align-items-center justify-content-between gap-3 flex-wrap mb-3">
        <p className="m-0" style={{ color: 'var(--text-color-secondary)' }}>
          Servicios y tasas del catálogo, con precio interno/externo e imagen.
        </p>
        {puedeEditar && <Button label="Nuevo servicio" icon="pi pi-plus" onClick={() => abrir(null)} />}
      </div>
      {error && <Message severity="error" text={error} className="w-full mb-3" />}
      <DataTable value={items} dataKey="id" paginator rows={20} emptyMessage="Sin servicios">
        <Column header="Imagen" body={miniatura} />
        <Column field="codigo" header="Código" />
        <Column field="nombre" header="Nombre" />
        <Column field="categoria" header="Categoría" />
        <Column
          header="Tipo"
          body={(s) => <Tag value={s.tipo} severity={s.tipo === 'TRAMITE' ? 'info' : 'success'} />}
        />
        <Column
          header="Precios"
          body={(s) => `S/ ${Number(s.precioInterno).toFixed(2)} · S/ ${Number(s.precioExterno).toFixed(2)}`}
        />
        <Column
          header="Estado"
          body={(s) => (
            <Tag value={s.activo ? 'ACTIVO' : 'INACTIVO'} severity={s.activo ? 'success' : 'danger'} />
          )}
        />
        {puedeEditar && (
          <Column
            header="Acciones"
            body={(s) => (
              <span className="flex gap-1">
                <Button icon="pi pi-pencil" text rounded aria-label="Editar" onClick={() => abrir(s)} />
                <Button
                  icon={s.activo ? 'pi pi-ban' : 'pi pi-check'}
                  text
                  rounded
                  severity={s.activo ? 'danger' : 'success'}
                  aria-label={s.activo ? 'Desactivar' : 'Activar'}
                  onClick={() => cambiarEstado(s)}
                />
                <Button
                  icon="pi pi-trash"
                  text
                  rounded
                  severity="danger"
                  aria-label="Eliminar"
                  onClick={() => eliminar(s)}
                />
              </span>
            )}
          />
        )}
      </DataTable>

      <Dialog

        blockScroll
        contentStyle={{ maxHeight: '60vh', overflowY: 'auto' }}
        header={datos?.id ? 'Editar servicio' : 'Nuevo servicio'}
        visible={datos !== null}
        style={{ width: '560px' }}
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
                <label htmlFor="svc-codigo">Código</label>
                <InputText
                  id="svc-codigo"
                  value={datos.codigo}
                  maxLength={30}
                  onChange={(e) => cambiar('codigo', e.target.value)}
                />
              </div>
              <div>
                <label htmlFor="svc-tipo">Tipo</label>
                <Dropdown
                  inputId="svc-tipo"
                  value={datos.tipo}
                  options={[
                    { label: 'Servicio', value: 'SERVICIO' },
                    { label: 'Trámite', value: 'TRAMITE' },
                  ]}
                  onChange={(e) => cambiar('tipo', e.value)}
                />
              </div>
            </div>
            <label htmlFor="svc-nombre">Nombre</label>
            <InputText
              id="svc-nombre"
              value={datos.nombre}
              maxLength={200}
              onChange={(e) => cambiar('nombre', e.target.value)}
            />
            <label htmlFor="svc-descripcion">Descripción</label>
            <InputTextarea
              id="svc-descripcion"
              value={datos.descripcion || ''}
              rows={2}
              maxLength={400}
              autoResize
              onChange={(e) => cambiar('descripcion', e.target.value)}
            />
            <label htmlFor="svc-categoria">Categoría</label>
            <Dropdown
              inputId="svc-categoria"
              value={datos.categoriaId}
              options={opcionesCategoria}
              placeholder="Elige una categoría"
              onChange={(e) => cambiar('categoriaId', e.value)}
            />
            <div className="katu-form-grid">
              <div>
                <label htmlFor="svc-precio-int">Precio interno</label>
                <InputNumber
                  inputId="svc-precio-int"
                  value={datos.precioInterno}
                  mode="decimal"
                  minFractionDigits={2}
                  min={0}
                  onValueChange={(e) => cambiar('precioInterno', e.value ?? 0)}
                />
              </div>
              <div>
                <label htmlFor="svc-precio-ext">Precio externo</label>
                <InputNumber
                  inputId="svc-precio-ext"
                  value={datos.precioExterno}
                  mode="decimal"
                  minFractionDigits={2}
                  min={0}
                  onValueChange={(e) => cambiar('precioExterno', e.value ?? 0)}
                />
              </div>
            </div>
            <div className="katu-form-grid">
              <div>
                <label htmlFor="svc-tramites">Trámites incluidos</label>
                <InputNumber
                  inputId="svc-tramites"
                  value={datos.incluyeTramites}
                  min={0}
                  onValueChange={(e) => cambiar('incluyeTramites', e.value ?? 0)}
                />
              </div>
              <div className="flex align-items-center gap-2 pt-4">
                <Checkbox
                  inputId="svc-activo"
                  checked={Boolean(datos.activo)}
                  onChange={(e) => cambiar('activo', e.checked)}
                />
                <label htmlFor="svc-activo">Activo en el catálogo</label>
              </div>
            </div>
            <label>Imagen</label>
            <ImagenCampo
              token={token}
              valor={datos.imagen}
              onChange={(imagen) => cambiar('imagen', imagen)}
              onError={setErrorDialogo}
            />
          </div>
        )}
      </Dialog>
    </div>
  )
}

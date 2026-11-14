import { useCallback, useEffect, useMemo, useState } from 'react'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { confirmDialog } from 'primereact/confirmdialog'
import { DataTable } from 'primereact/datatable'
import { Dialog } from 'primereact/dialog'
import { Dropdown } from 'primereact/dropdown'
import { InputNumber } from 'primereact/inputnumber'
import { Message } from 'primereact/message'
import { katuAdminApi } from '../../../lib/katuAdmin.js'

const VACIO = { servicioId: null, facultadCodigo: '', precio: 0 }

export default function PreciosTab({ token, puedeEditar, facultadesPermitidas }) {
  const [items, setItems] = useState([])
  const [servicios, setServicios] = useState([])
  const [facultades, setFacultades] = useState([])
  const [error, setError] = useState(null)
  const [errorDialogo, setErrorDialogo] = useState(null)
  const [datos, setDatos] = useState(null)
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => {
    try {
      const [precios, listaServicios, listaFacultades] = await Promise.all([
        katuAdminApi.precios(token),
        katuAdminApi.servicios(token),
        katuAdminApi.facultades(token),
      ])
      setItems(precios)
      setServicios(listaServicios)
      setFacultades(listaFacultades)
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

  const opcionesFacultad = useMemo(() => {
    const lista = facultadesPermitidas
      ? facultades.filter((f) => facultadesPermitidas.includes(f.codigo))
      : facultades
    return lista.map((f) => ({ label: `${f.codigo} · ${f.nombre}`, value: f.codigo }))
  }, [facultades, facultadesPermitidas])

  const abrir = (precio) => {
    setErrorDialogo(null)
    const inicial = facultadesPermitidas?.[0] || facultades[0]?.codigo || ''
    setDatos(precio ? { ...precio } : { ...VACIO, facultadCodigo: inicial })
  }

  const cambiar = (campo, valor) => setDatos((prev) => ({ ...prev, [campo]: valor }))

  const guardar = async () => {
    setGuardando(true)
    setErrorDialogo(null)
    try {
      const cuerpo = {
        servicioId: datos.servicioId,
        facultadCodigo: datos.facultadCodigo,
        precio: datos.precio,
      }
      if (datos.id) {
        await katuAdminApi.editarPrecio(token, datos.id, cuerpo)
      } else {
        await katuAdminApi.crearPrecio(token, cuerpo)
      }
      setDatos(null)
      await cargar()
    } catch (err) {
      setErrorDialogo(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const eliminar = (precio) => {
    confirmDialog({
      message: `¿Eliminar el precio de ${precio.servicioNombre} para ${precio.facultadCodigo}?`,
      header: 'Confirmar eliminación',
      icon: 'pi pi-exclamation-triangle',
      acceptLabel: 'Eliminar',
      rejectLabel: 'Cancelar',
      accept: async () => {
        try {
          await katuAdminApi.eliminarPrecio(token, precio.id)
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
          Precios especiales por facultad (sobrescriben el precio interno/externo).
        </p>
        {puedeEditar && <Button label="Nuevo precio" icon="pi pi-plus" onClick={() => abrir(null)} />}
      </div>
      {error && <Message severity="error" text={error} className="w-full mb-3" />}
      <DataTable value={items} dataKey="id" paginator rows={10} emptyMessage="Sin precios por facultad">
        <Column field="servicioNombre" header="Servicio" />
        <Column field="facultadCodigo" header="Facultad" />
        <Column header="Precio" body={(p) => `S/ ${Number(p.precio).toFixed(2)}`} />
        {puedeEditar && (
          <Column
            header="Acciones"
            body={(p) => (
              <span className="flex gap-1">
                <Button icon="pi pi-pencil" text rounded aria-label="Editar" onClick={() => abrir(p)} />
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
        header={datos?.id ? 'Editar precio' : 'Nuevo precio por facultad'}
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
            <label htmlFor="precio-servicio">Servicio</label>
            <Dropdown
              inputId="precio-servicio"
              value={datos.servicioId}
              options={opcionesServicio}
              filter
              placeholder="Elige un servicio"
              onChange={(e) => cambiar('servicioId', e.value)}
            />
            <label htmlFor="precio-facultad">Facultad</label>
            <Dropdown
              inputId="precio-facultad"
              value={datos.facultadCodigo}
              options={opcionesFacultad}
              filter
              disabled={Boolean(facultadesPermitidas && facultadesPermitidas.length <= 1)}
              placeholder="Elige una facultad"
              onChange={(e) => cambiar('facultadCodigo', e.value)}
            />
            <label htmlFor="precio-monto">Precio</label>
            <InputNumber
              inputId="precio-monto"
              value={datos.precio}
              mode="decimal"
              minFractionDigits={2}
              min={0}
              onValueChange={(e) => cambiar('precio', e.value ?? 0)}
            />
          </div>
        )}
      </Dialog>
    </div>
  )
}

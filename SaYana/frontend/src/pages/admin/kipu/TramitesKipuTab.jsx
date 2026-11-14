import { useCallback, useEffect, useMemo, useState } from 'react'
import { Button } from 'primereact/button'
import { Calendar } from 'primereact/calendar'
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
import { kipuApi } from '../../../lib/kipu.js'

const VACIO = {
  codigo: '',
  nombre: '',
  descripcion: '',
  categoriaId: null,
  facultadCodigo: '',
  tipo: 'TUPA',
  katuServicioId: null,
  disponible: true,
  cronogramaInicio: null,
  cronogramaFin: null,
  orden: 0,
  requiereDocumentoResultado: false,
  nombreDocumentoResultado: '',
}

const TIPOS = [
  { label: 'TUPA', value: 'TUPA' },
  { label: 'No TUPA', value: 'NO_TUPA' },
]

const iso = (valor) => {
  if (!valor) {
    return null
  }
  const fecha = valor instanceof Date ? valor : new Date(valor)
  if (Number.isNaN(fecha.getTime())) {
    return null
  }
  const copia = new Date(fecha.getTime() - fecha.getTimezoneOffset() * 60000)
  return copia.toISOString().slice(0, 10)
}

const aFecha = (valor) => (valor ? new Date(`${valor}T00:00:00`) : null)

export default function TramitesKipuTab({ token, puedeEditar, facultadesPermitidas }) {
  const [items, setItems] = useState([])
  const [categorias, setCategorias] = useState([])
  const [servicios, setServicios] = useState([])
  const [facultades, setFacultades] = useState([])
  const [error, setError] = useState(null)
  const [errorDialogo, setErrorDialogo] = useState(null)
  const [datos, setDatos] = useState(null)
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => {
    try {
      const [tramites, cats, servs, facs] = await Promise.all([
        kipuApi.adminTramites(token),
        katuAdminApi.categorias(token),
        katuAdminApi.servicios(token),
        katuAdminApi.facultades(token),
      ])
      setItems(tramites)
      setCategorias(cats)
      setServicios(servs.filter((servicio) => servicio.tipo === 'TRAMITE'))
      setFacultades(facs)
    } catch (err) {
      setError(err.message)
    }
  }, [token])

  useEffect(() => {
    cargar()
  }, [cargar])

  const opcionesCategoria = useMemo(
    () => categorias.map((categoria) => ({ label: categoria.nombre, value: categoria.id })),
    [categorias],
  )
  const opcionesServicio = useMemo(
    () => servicios.map((servicio) => ({ label: `${servicio.codigo} · ${servicio.nombre}`, value: servicio.id })),
    [servicios],
  )
  const opcionesFacultad = useMemo(() => {
    const lista = facultadesPermitidas
      ? facultades.filter((facultad) => facultadesPermitidas.includes(facultad.codigo))
      : facultades
    return lista.map((facultad) => ({ label: `${facultad.codigo} · ${facultad.nombre}`, value: facultad.codigo }))
  }, [facultades, facultadesPermitidas])

  const abrir = (tramite) => {
    setErrorDialogo(null)
    if (tramite) {
      setDatos({
        ...tramite,
        cronogramaInicio: aFecha(tramite.cronogramaInicio),
        cronogramaFin: aFecha(tramite.cronogramaFin),
      })
      return
    }
    setDatos({ ...VACIO, facultadCodigo: opcionesFacultad[0]?.value || '' })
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
        categoriaId: datos.categoriaId,
        facultadCodigo: datos.facultadCodigo,
        tipo: datos.tipo,
        katuServicioId: datos.katuServicioId ?? null,
        disponible: Boolean(datos.disponible),
        cronogramaInicio: iso(datos.cronogramaInicio),
        cronogramaFin: iso(datos.cronogramaFin),
        orden: datos.orden ?? 0,
        requiereDocumentoResultado: Boolean(datos.requiereDocumentoResultado),
        nombreDocumentoResultado: datos.requiereDocumentoResultado
          ? (datos.nombreDocumentoResultado || null)
          : null,
      }
      if (datos.id) {
        await kipuApi.adminEditar(token, datos.id, cuerpo)
      } else {
        await kipuApi.adminCrear(token, cuerpo)
      }
      setDatos(null)
      await cargar()
    } catch (err) {
      setErrorDialogo(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const cambiarDisponible = async (tramite) => {
    try {
      await kipuApi.adminDisponible(token, tramite.id, !tramite.disponible)
      await cargar()
    } catch (err) {
      setError(err.message)
    }
  }

  const eliminar = (tramite) => {
    confirmDialog({
      message: `¿Eliminar el trámite ${tramite.codigo}?`,
      header: 'Confirmar eliminación',
      icon: 'pi pi-exclamation-triangle',
      acceptLabel: 'Eliminar',
      rejectLabel: 'Cancelar',
      accept: async () => {
        try {
          await kipuApi.adminEliminar(token, tramite.id)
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
          Catálogo de trámites de Kipu: categoría, facultad/dependencia, cronograma y tasa en Katu.
        </p>
        {puedeEditar && <Button label="Nuevo trámite" icon="pi pi-plus" onClick={() => abrir(null)} />}
      </div>
      {error && <Message severity="error" text={error} className="w-full mb-3" />}
      <DataTable value={items} dataKey="id" paginator rows={10} emptyMessage="Sin trámites">
        <Column field="codigo" header="Código" />
        <Column field="nombre" header="Trámite" />
        <Column field="categoriaNombre" header="Categoría" />
        <Column field="facultadCodigo" header="Facultad" />
        <Column header="Tipo" body={(tramite) => <Tag value={tramite.tipo} severity="info" />} />
        <Column field="servicioNombre" header="Tasa Katu" body={(tramite) => tramite.servicioNombre || '—'} />
        <Column
          header="Disponible"
          body={(tramite) => (
            <Tag value={tramite.disponible ? 'SÍ' : 'NO'} severity={tramite.disponible ? 'success' : 'warning'} />
          )}
        />
        <Column header="Req. / Plant." body={(tramite) => `${tramite.requisitos} / ${tramite.plantillas}`} />
        <Column
          header="Doc. resultante"
          body={(tramite) => (
            tramite.requiereDocumentoResultado ? (
              <Tag value={tramite.nombreDocumentoResultado || 'Requerido'} severity="info" />
            ) : '—'
          )}
        />
        {puedeEditar && (
          <Column
            header="Acciones"
            body={(tramite) => (
              <span className="flex gap-1">
                <Button icon="pi pi-pencil" text rounded aria-label="Editar" onClick={() => abrir(tramite)} />
                <Button
                  icon={tramite.disponible ? 'pi pi-ban' : 'pi pi-check'}
                  text
                  rounded
                  severity={tramite.disponible ? 'warning' : 'success'}
                  aria-label="Cambiar disponibilidad"
                  onClick={() => cambiarDisponible(tramite)}
                />
                <Button
                  icon="pi pi-trash"
                  text
                  rounded
                  severity="danger"
                  aria-label="Eliminar"
                  onClick={() => eliminar(tramite)}
                />
              </span>
            )}
          />
        )}
      </DataTable>

      <Dialog
        blockScroll
        contentStyle={{ maxHeight: '65vh', overflowY: 'auto' }}
        header={datos?.id ? 'Editar trámite' : 'Nuevo trámite'}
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
            <label htmlFor="kipu-codigo">Código</label>
            <InputText id="kipu-codigo" value={datos.codigo} onChange={(e) => cambiar('codigo', e.target.value)} />
            <label htmlFor="kipu-nombre">Nombre</label>
            <InputText id="kipu-nombre" value={datos.nombre} onChange={(e) => cambiar('nombre', e.target.value)} />
            <label htmlFor="kipu-descripcion">Descripción</label>
            <InputTextarea
              id="kipu-descripcion"
              rows={2}
              value={datos.descripcion || ''}
              onChange={(e) => cambiar('descripcion', e.target.value)}
            />
            <div className="grid">
              <div className="col-6 flex flex-column gap-2">
                <label htmlFor="kipu-categoria">Categoría</label>
                <Dropdown
                  inputId="kipu-categoria"
                  value={datos.categoriaId}
                  options={opcionesCategoria}
                  onChange={(e) => cambiar('categoriaId', e.value)}
                />
              </div>
              <div className="col-6 flex flex-column gap-2">
                <label htmlFor="kipu-facultad">Facultad / dependencia</label>
                <Dropdown
                  inputId="kipu-facultad"
                  value={datos.facultadCodigo}
                  options={opcionesFacultad}
                  filter
                  disabled={Boolean(facultadesPermitidas && facultadesPermitidas.length <= 1)}
                  onChange={(e) => cambiar('facultadCodigo', e.value)}
                />
              </div>
              <div className="col-6 flex flex-column gap-2">
                <label htmlFor="kipu-tipo">Tipo</label>
                <Dropdown
                  inputId="kipu-tipo"
                  value={datos.tipo}
                  options={TIPOS}
                  onChange={(e) => cambiar('tipo', e.value)}
                />
              </div>
              <div className="col-6 flex flex-column gap-2">
                <label htmlFor="kipu-servicio">Tasa en Katu</label>
                <Dropdown
                  inputId="kipu-servicio"
                  value={datos.katuServicioId}
                  options={opcionesServicio}
                  filter
                  showClear
                  placeholder="Sin tasa"
                  onChange={(e) => cambiar('katuServicioId', e.value)}
                />
              </div>
              <div className="col-12 flex flex-column gap-2">
                <div className="flex align-items-center gap-2">
                  <Checkbox
                    inputId="kipu-requiere-resultado"
                    checked={Boolean(datos.requiereDocumentoResultado)}
                    onChange={(e) => cambiar('requiereDocumentoResultado', e.checked)}
                  />
                  <label htmlFor="kipu-requiere-resultado">Requiere documento resultante</label>
                </div>
                {datos.requiereDocumentoResultado && (
                  <InputText
                    id="kipu-nombre-resultado"
                    value={datos.nombreDocumentoResultado || ''}
                    onChange={(e) => cambiar('nombreDocumentoResultado', e.target.value)}
                    placeholder="Ej. Carta de presentación"
                  />
                )}
              </div>
              <div className="col-6 flex flex-column gap-2">
                <label htmlFor="kipu-inicio">Cronograma desde</label>
                <Calendar
                  inputId="kipu-inicio"
                  value={datos.cronogramaInicio}
                  onChange={(e) => cambiar('cronogramaInicio', e.value || null)}
                  dateFormat="dd/mm/yy"
                  showIcon
                />
              </div>
              <div className="col-6 flex flex-column gap-2">
                <label htmlFor="kipu-fin">Cronograma hasta</label>
                <Calendar
                  inputId="kipu-fin"
                  value={datos.cronogramaFin}
                  onChange={(e) => cambiar('cronogramaFin', e.value || null)}
                  dateFormat="dd/mm/yy"
                  showIcon
                />
              </div>
              <div className="col-6 flex flex-column gap-2">
                <label htmlFor="kipu-orden">Orden</label>
                <InputNumber
                  inputId="kipu-orden"
                  value={datos.orden ?? 0}
                  min={0}
                  onValueChange={(e) => cambiar('orden', e.value ?? 0)}
                />
              </div>
              <div className="col-6 flex align-items-center gap-2 pt-4">
                <Checkbox
                  inputId="kipu-disponible"
                  checked={Boolean(datos.disponible)}
                  onChange={(e) => cambiar('disponible', e.checked)}
                />
                <label htmlFor="kipu-disponible">Disponible</label>
              </div>
            </div>
          </div>
        )}
      </Dialog>
    </div>
  )
}

import { useMemo, useState } from 'react'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { TreeSelect } from 'primereact/treeselect'
import { arbolFacultades, useVista } from '../lib/vista.jsx'

export default function VistaSelector() {
  const { facultad, visibles, global, setFacultad } = useVista()
  const [abierto, setAbierto] = useState(false)
  const [borrador, setBorrador] = useState(null)
  const opciones = useMemo(() => arbolFacultades(visibles, global), [visibles, global])
  const interactivo = global || visibles.length > 1

  const abrir = () => {
    setBorrador(facultad?.codigo || (global ? '__todas__' : null))
    setAbierto(true)
  }

  const aplicar = () => {
    if (borrador && !borrador.startsWith('__')) {
      const elegida = visibles.find((item) => item.codigo === borrador)
      setFacultad(elegida || null)
    } else {
      setFacultad(null)
    }
    setAbierto(false)
  }

  if (!interactivo) {
    return (
      <div className="topbar-vista topbar-vista-fija" data-testid="vista-fija">
        <i className="pi pi-building" aria-hidden="true" />
        <span className="topbar-vista-label">Vista para:</span>
        <span className="topbar-vista-valor">{facultad?.nombre || 'Sin facultad'}</span>
      </div>
    )
  }

  return (
    <>
      <button
        type="button"
        className="topbar-vista"
        onClick={abrir}
        aria-label="Vista para: elegir facultad"
        data-testid="abrir-vista"
      >
        <i className="pi pi-building" aria-hidden="true" />
        <span className="topbar-vista-label">Vista para:</span>
        <span className="topbar-vista-valor">{facultad?.nombre || 'Todas las facultades'}</span>
        <i className="pi pi-angle-down" aria-hidden="true" />
      </button>

      <Dialog
        blockScroll
        header="Vista para"
        visible={abierto}
        style={{ width: '540px' }}
        onHide={() => setAbierto(false)}
        footer={
          <div className="flex justify-content-end gap-2">
            {global && (
              <Button
                label="Todas las facultades"
                text
                onClick={() => {
                  setFacultad(null)
                  setAbierto(false)
                }}
              />
            )}
            <Button label="Aplicar" icon="pi pi-check" onClick={aplicar} />
          </div>
        }
      >
        <p style={{ color: 'var(--text-color-secondary)', marginTop: 0, fontSize: '0.82rem' }}>
          {global
            ? 'Facultad para precios y resultados de los subsistemas.'
            : 'Facultades donde tienes un rol asignado. Tu vista y permisos cambian según la facultad.'}
        </p>
        <TreeSelect
          value={borrador}
          options={opciones}
          selectionMode="single"
          filter
          placeholder="Universidad Nacional Mayor de San Marcos"
          onChange={(e) => setBorrador(e.value)}
          className="w-full"
          data-testid="vista-tree"
        />
      </Dialog>
    </>
  )
}

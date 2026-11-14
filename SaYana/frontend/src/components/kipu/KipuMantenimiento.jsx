import { useState } from 'react'
import { ConfirmDialog } from 'primereact/confirmdialog'
import { Tag } from 'primereact/tag'
import { useAuth } from '../../lib/auth.jsx'
import { usePermisos } from '../../lib/permisos.js'
import TramitesKipuTab from '../../pages/admin/kipu/TramitesKipuTab.jsx'
import RequisitosPlantillasTab from '../../pages/admin/kipu/RequisitosPlantillasTab.jsx'
import PagosKipuTab from '../../pages/admin/kipu/PagosKipuTab.jsx'
import UnidadesRutasKipuTab from '../../pages/admin/kipu/UnidadesRutasKipuTab.jsx'

const TABS = [
  { key: 'tramites', label: 'Trámites' },
  { key: 'requisitos', label: 'Requisitos y plantillas' },
  { key: 'pagos', label: 'Pagos' },
  { key: 'unidades', label: 'Unidades y rutas' },
]

export default function KipuMantenimiento({ tabInicial = 'tramites' }) {
  const { session } = useAuth()
  const { global, puedeEditarKipu, facultadesAdministradas } = usePermisos()
  const [tab, setTab] = useState(tabInicial)
  const facultadesPermitidas = global ? null : facultadesAdministradas

  return (
    <div className="katu-admin">
      <div className="katu-admin-tabs">
        <div className="wallet-tabs" role="tablist" aria-label="Secciones del mantenimiento de Kipu">
          {TABS.map((item) => (
            <button
              key={item.key}
              type="button"
              role="tab"
              aria-selected={tab === item.key}
              className={`wallet-tab ${tab === item.key ? 'activa' : ''}`}
              onClick={() => setTab(item.key)}
            >
              {item.label}
            </button>
          ))}
        </div>
        {!puedeEditarKipu && <Tag value="Solo lectura" severity="warning" />}
        {puedeEditarKipu && !global && <Tag value="Edición de su facultad" severity="info" />}
      </div>

      {tab === 'tramites' && (
        <TramitesKipuTab
          token={session.token}
          puedeEditar={puedeEditarKipu}
          facultadesPermitidas={facultadesPermitidas}
        />
      )}
      {tab === 'requisitos' && (
        <RequisitosPlantillasTab
          token={session.token}
          puedeEditar={puedeEditarKipu}
          facultadesPermitidas={facultadesPermitidas}
        />
      )}
      {tab === 'pagos' && <PagosKipuTab puedeEditar={puedeEditarKipu} />}
      {tab === 'unidades' && <UnidadesRutasKipuTab puedeEditar={puedeEditarKipu} />}

      <ConfirmDialog />
    </div>
  )
}

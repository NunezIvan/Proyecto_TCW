import { useState } from 'react'
import { ConfirmDialog } from 'primereact/confirmdialog'
import { Tag } from 'primereact/tag'
import { useAuth } from '../../lib/auth.jsx'
import { usePermisos } from '../../lib/permisos.js'
import ServiciosTab from '../../pages/admin/katu/ServiciosTab.jsx'
import PacksTab from '../../pages/admin/katu/PacksTab.jsx'
import CategoriasTab from '../../pages/admin/katu/CategoriasTab.jsx'
import PreciosTab from '../../pages/admin/katu/PreciosTab.jsx'

const TABS = [
  { key: 'servicios', label: 'Servicios' },
  { key: 'packs', label: 'Packs' },
  { key: 'categorias', label: 'Categorías' },
  { key: 'precios', label: 'Precios por facultad' },
]

export default function KatuMantenimiento({ tabInicial = 'servicios' }) {
  const { session } = useAuth()
  const { global, puedeEditarPrecios, facultadesAdministradas } = usePermisos()
  const [tab, setTab] = useState(tabInicial)
  const puedeEditar = global

  return (
    <div className="katu-admin">
      <div className="katu-admin-tabs">
        <div className="wallet-tabs" role="tablist" aria-label="Secciones del mantenimiento de Katu">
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
        {!puedeEditarPrecios && <Tag value="Solo lectura" severity="warning" />}
        {puedeEditarPrecios && !global && <Tag value="Precios de su facultad" severity="info" />}
      </div>

      {tab === 'servicios' && <ServiciosTab token={session.token} puedeEditar={puedeEditar} />}
      {tab === 'packs' && <PacksTab token={session.token} puedeEditar={puedeEditar} />}
      {tab === 'categorias' && <CategoriasTab token={session.token} puedeEditar={puedeEditar} />}
      {tab === 'precios' && (
        <PreciosTab
          token={session.token}
          puedeEditar={puedeEditarPrecios}
          facultadesPermitidas={global ? null : facultadesAdministradas}
        />
      )}

      <ConfirmDialog />
    </div>
  )
}

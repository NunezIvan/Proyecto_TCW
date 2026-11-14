import { useEffect, useState } from 'react'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Tag } from 'primereact/tag'
import { apiFetch } from '../../lib/api.js'
import { useAuth } from '../../lib/auth.jsx'

const FIJOS = ['DNI', 'RUC', 'CE', 'PAS']

const NOMBRES = {
  DNI: 'Documento Nacional de Identidad',
  RUC: 'Registro Único de Contribuyentes',
  CE: 'Carné de Extranjería',
  PAS: 'Pasaporte',
}

export default function TiposDocumento() {
  const { session } = useAuth()
  const [items, setItems] = useState([])
  const [error, setError] = useState(null)

  useEffect(() => {
    const cargar = async () => {
      try {
        const data = await apiFetch('/api/hub/admin/catalogs/tipo-documento', { token: session.token })
        setItems(data.filter((item) => FIJOS.includes(item.codigo)))
      } catch (err) {
        setError(err.message)
      }
    }
    cargar()
  }, [session.token])

  return (
    <div className="sayana-card">
      <h1 style={{ fontSize: '1.5rem' }}>Tipos de documento</h1>
      <p style={{ color: 'var(--text-color-secondary)' }}>
        Catálogo fijo del sistema (solo lectura): DNI, RUC, CE y PAS.
      </p>
      {error && <p style={{ color: 'var(--danger, #b3261e)' }}>{error}</p>}
      <DataTable value={items} dataKey="id" emptyMessage="Sin datos">
        <Column field="codigo" header="Código" />
        <Column
          header="Nombre"
          body={(item) => item.nombre || NOMBRES[item.codigo] || '—'}
        />
        <Column header="Estado" body={() => <Tag value="ACTIVO" severity="success" />} />
      </DataTable>
    </div>
  )
}

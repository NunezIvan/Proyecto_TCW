import { useEffect, useState } from 'react'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Message } from 'primereact/message'
import { Tag } from 'primereact/tag'
import { apiFetch } from '../../lib/api.js'
import { useAuth } from '../../lib/auth.jsx'

const VALORES = {
  SI: { label: 'Sí', severity: 'success' },
  NO: { label: '—', severity: 'secondary' },
  LECTURA: { label: 'Lectura', severity: 'warning' },
  PRECIOS: { label: 'Precios', severity: 'info' },
  FACULTAD: { label: 'Su facultad', severity: 'info' },
  GLOBAL: { label: 'Global', severity: 'success' },
}

export default function Roles() {
  const { session } = useAuth()
  const [roles, setRoles] = useState([])
  const [matriz, setMatriz] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    const cargar = async () => {
      try {
        const [catalogo, definicion] = await Promise.all([
          apiFetch('/api/hub/admin/catalogs/rol', { token: session.token }),
          apiFetch('/api/hub/admin/roles/matriz', { token: session.token }),
        ])
        setRoles(catalogo)
        setMatriz(definicion)
      } catch (err) {
        setError(err.message)
      }
    }
    cargar()
  }, [session.token])

  return (
    <div className="sayana-card">
      <h1 style={{ fontSize: '1.5rem' }}>Roles y capacidades</h1>
      <p style={{ color: 'var(--text-color-secondary)' }}>
        Los roles se asignan por facultad desde Usuarios. La matriz muestra qué puede hacer cada rol en el ecosistema.
      </p>
      {error && <Message severity="error" text={error} className="w-full mb-3" />}

      <DataTable value={roles} dataKey="id" emptyMessage="Sin roles">
        <Column field="codigo" header="Código" />
        <Column field="nombre" header="Nombre" />
        <Column field="descripcion" header="Descripción" body={(r) => r.descripcion || '—'} />
        <Column
          header="Estado"
          body={(r) => <Tag value={r.activo ? 'ACTIVO' : 'INACTIVO'} severity={r.activo ? 'success' : 'danger'} />}
        />
      </DataTable>

      {matriz && (
        <section className="roles-matriz" data-testid="roles-matriz">
          <div className="roles-matriz-cabecera">
            <div>
              <h2>Matriz de capacidades</h2>
              <p>Capacidades efectivas según el rol y el ámbito de la vista activa.</p>
            </div>
            <span className="roles-matriz-leyenda"><i className="pi pi-info-circle" /> La configuración de roles base es del sistema.</span>
          </div>
          <div className="roles-matriz-scroll">
            <table>
              <thead>
                <tr>
                  <th>Capacidad</th>
                  {matriz.roles.map((rol) => (
                    <th key={rol.codigo} title={rol.descripcion}>
                      {rol.nombre}
                      <small>{rol.alcance}</small>
                    </th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {matriz.capacidades.map((capacidad) => (
                  <tr key={capacidad.codigo}>
                    <td>
                      <strong>{capacidad.nombre}</strong>
                      <small>{capacidad.descripcion}</small>
                    </td>
                    {matriz.roles.map((rol) => {
                      const valor = capacidad.niveles[rol.codigo] || 'NO'
                      const meta = VALORES[valor] || VALORES.NO
                      return (
                        <td key={`${capacidad.codigo}-${rol.codigo}`}>
                          <span className={`roles-nivel roles-nivel-${valor.toLowerCase()}`}>{meta.label}</span>
                        </td>
                      )
                    })}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}
    </div>
  )
}

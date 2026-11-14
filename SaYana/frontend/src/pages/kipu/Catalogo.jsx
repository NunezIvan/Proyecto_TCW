import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import TramiteCard from '../../components/kipu/TramiteCard.jsx'
import PaginadorModulo from '../../components/PaginadorModulo.jsx'
import { useAuth } from '../../lib/auth.jsx'
import { kipuApi } from '../../lib/kipu.js'
import { useVista } from '../../lib/vista.jsx'
import { usePermisos } from '../../lib/permisos.js'

const TAMANO_PAGINA = 12

const TIPOS = [
  { label: 'Todos los tipos', value: 'TODOS' },
  { label: 'TUPA', value: 'TUPA' },
  { label: 'No TUPA', value: 'NO_TUPA' },
]

export default function Catalogo() {
  const { session } = useAuth()
  const { facultad, global } = useVista()
  const { global: usuariosGlobal } = usePermisos()
  const navigate = useNavigate()
  const [categorias, setCategorias] = useState([])
  const [tramites, setTramites] = useState([])
  const [q, setQ] = useState('')
  const [categoria, setCategoria] = useState('')
  const [tipo, setTipo] = useState('TODOS')
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [pagina, setPagina] = useState(0)

  useEffect(() => {
    setPagina(0)
  }, [q, categoria, tipo, facultad?.codigo])

  useEffect(() => {
    let activo = true
    const tiempo = setTimeout(() => {
      setCargando(true)
      setError(null)
      Promise.all([
        kipuApi.categorias(session.token, facultad?.codigo),
        kipuApi.tramites(session.token, { q, categoria, tipo: tipo === 'TODOS' ? '' : tipo, facultad: facultad?.codigo }),
      ])
        .then(([cats, lista]) => {
          if (activo) {
            setCategorias(cats)
            setTramites(lista)
          }
        })
        .catch((err) => {
          if (activo) {
            setError(err.message)
          }
        })
        .finally(() => {
          if (activo) {
            setCargando(false)
          }
        })
    }, q ? 350 : 0)
    return () => {
      activo = false
      clearTimeout(tiempo)
    }
  }, [session.token, facultad?.codigo, q, categoria, tipo])

  const totalPaginas = Math.ceil(tramites.length / TAMANO_PAGINA)
  const visibles = tramites.slice(pagina * TAMANO_PAGINA, (pagina + 1) * TAMANO_PAGINA)

  return (
    <div className="kipu kipu-catalogo">
      <section className="sayana-card kipu-hero">
        <div>
          <span className="kipu-eyebrow">Kipu · Trámites</span>
          <h1>Realizar un trámite en línea</h1>
          <p>Plataforma virtual para solicitar y seguir trámites de la UNMSM.</p>
        </div>
        <div className="kipu-hero-facultad">
          <i className="pi pi-building" aria-hidden="true" />
          <span>{facultad?.nombre || (global ? 'Todas las facultades' : 'Sin facultad')}</span>
        </div>
      </section>

      <div className="kipu-filtros">
        <span className="kipu-buscar">
          <i className="pi pi-search" aria-hidden="true" />
          <InputText
            value={q}
            onChange={(e) => setQ(e.target.value)}
            placeholder="Ingrese el nombre del trámite…"
            className="w-full"
            data-testid="kipu-buscador"
          />
        </span>
        <Dropdown
          value={tipo}
          options={TIPOS}
          onChange={(e) => setTipo(e.value)}
          data-testid="kipu-tipo"
        />
      </div>

      <div className="kipu-categorias" role="tablist" aria-label="Categorías de trámites">
        <button
          type="button"
          className={`kipu-categoria ${categoria === '' ? 'activa' : ''}`}
          onClick={() => setCategoria('')}
        >
          Todos
        </button>
        {categorias.map((item) => (
          <button
            key={item.slug}
            type="button"
            className={`kipu-categoria ${categoria === item.slug ? 'activa' : ''}`}
            onClick={() => setCategoria(item.slug)}
          >
            {item.nombre}
          </button>
        ))}
      </div>

      {error && <Message severity="error" text={error} className="w-full" />}
      {cargando && (
        <div className="flex justify-content-center py-5">
          <ProgressSpinner style={{ width: '40px', height: '40px' }} />
        </div>
      )}
      {!cargando && !error && tramites.length === 0 && (
        <p className="kipu-vacio">
          No hay trámites disponibles con esos filtros
          {!facultad && !usuariosGlobal
            ? '. Selecciona una facultad en “Vista para” para ver su catálogo.'
            : ` para ${facultad?.nombre || 'tu facultad'}.`}
        </p>
      )}

      <div className="kipu-tramites" data-testid="kipu-tramites">
        {visibles.map((tramite) => (
          <TramiteCard
            key={tramite.id}
            tramite={tramite}
            onAbrir={() => navigate(`/kipu/tramites/${tramite.id}`)}
          />
        ))}
      </div>

      <PaginadorModulo
        pagina={pagina}
        totalPaginas={totalPaginas}
        total={tramites.length}
        onCambiar={setPagina}
        variante="kipu"
      />
    </div>
  )
}

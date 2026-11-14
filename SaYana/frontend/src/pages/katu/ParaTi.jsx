import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { useAuth } from '../../lib/auth.jsx'
import { useVista } from '../../lib/vista.jsx'
import { ordenarLista, useKatuFiltro } from '../../lib/katuFiltro.jsx'
import { katuApi } from '../../lib/katu.js'
import KatuCard from '../../components/katu/KatuCard.jsx'
import PackCard from '../../components/katu/PackCard.jsx'

export default function ParaTi() {
  const { session } = useAuth()
  const { facultad, global } = useVista()
  const { q, categoria, orden } = useKatuFiltro()
  const [data, setData] = useState(null)
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(true)

  useEffect(() => {
    let activo = true
    setCargando(true)
    setError(null)
    katuApi
      .paraTi(session.token, { q, facultad: facultad?.codigo })
      .then((res) => {
        if (activo) {
          setData(res)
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
    return () => {
      activo = false
    }
  }, [session.token, q, facultad?.codigo])

  const filtrar = (lista) =>
    ordenarLista(
      (lista || []).filter((servicio) => !categoria || servicio.categoriaSlug === categoria),
      orden,
    )
  const etiquetaFacultad =
    facultad?.nombre || (global ? 'Todas las facultades' : data?.facultad || 'Comunidad universitaria')
  const buscando = q.trim().length > 0
  const recomendados = filtrar(data?.recomendados)
  const populares = filtrar(data?.populares)
  const resultados = filtrar(data?.resultados)
  const packs = ordenarLista(
    (data?.packs || []).filter(
      (pack) =>
        !buscando ||
        `${pack.nombre} ${pack.codigo} ${pack.descripcion || ''}`.toLowerCase().includes(q.toLowerCase()),
    ),
    orden,
  )

  return (
    <div className="katu">
      <header className="katu-hero katu-hero-personal">
        <div>
          <span className="katu-eyebrow">SaYana Katu · Para ti</span>
          <h1>Hola, {data?.nombre || 'estudiante'}</h1>
          <p>{etiquetaFacultad} · Tasas, trámites y cursos con tu precio.</p>
        </div>
        <Link to="/katu/tramites" className="katu-hero-cta">
          Ver trámites <i className="pi pi-arrow-right" aria-hidden="true" />
        </Link>
      </header>

      {error && <Message severity="error" text={error} className="w-full" />}
      {cargando && !data && (
        <div className="katu-cargando">
          <ProgressSpinner style={{ width: '40px', height: '40px' }} />
        </div>
      )}

      {buscando ? (
        <section className="katu-seccion">
          <div className="katu-seccion-titulo">
            <h2>Resultados para “{q}”</h2>
            <span>
              {resultados.length} coincidencia{resultados.length === 1 ? '' : 's'}
            </span>
          </div>
          {data && resultados.length === 0 ? (
            <div className="katu-vacio">
              <i className="pi pi-search" aria-hidden="true" />
              <p>No encontramos servicios para “{q}”.</p>
            </div>
          ) : (
            <div className="katu-grid">
              {resultados.map((servicio) => (
                <KatuCard key={servicio.id} servicio={servicio} onError={setError} />
              ))}
            </div>
          )}
        </section>
      ) : (
        <>
          {recomendados.length > 0 && (
            <section className="katu-seccion">
              <div className="katu-seccion-titulo">
                <h2>Recomendado para ti</h2>
                <span>Con el precio de tu facultad</span>
              </div>
              <div className="katu-grid">
                {recomendados.map((servicio) => (
                  <KatuCard key={servicio.id} servicio={servicio} onError={setError} />
                ))}
              </div>
            </section>
          )}

          {populares.length > 0 && (
            <section className="katu-seccion">
              <div className="katu-seccion-titulo">
                <h2>Los más pedidos</h2>
              </div>
              <div className="katu-grid">
                {populares.map((servicio) => (
                  <KatuCard key={servicio.id} servicio={servicio} onError={setError} />
                ))}
              </div>
            </section>
          )}

          {packs.length > 0 && (
            <section className="katu-seccion">
              <div className="katu-seccion-titulo">
                <h2>Packs con descuento</h2>
                <Link to="/katu/packs">Ver todos</Link>
              </div>
              <div className="katu-grid katu-grid-packs">
                {packs.map((pack) => (
                  <PackCard key={pack.id} pack={pack} onError={setError} />
                ))}
              </div>
            </section>
          )}

          {data && recomendados.length + populares.length + packs.length === 0 && (
            <div className="katu-vacio">
              <i className="pi pi-filter" aria-hidden="true" />
              <p>No hay servicios para ese filtro.</p>
            </div>
          )}
        </>
      )}
    </div>
  )
}

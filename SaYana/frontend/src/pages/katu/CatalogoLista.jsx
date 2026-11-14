import { useEffect, useState } from 'react'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { useAuth } from '../../lib/auth.jsx'
import { katuApi } from '../../lib/katu.js'
import { useVista } from '../../lib/vista.jsx'
import { useKatuFiltro } from '../../lib/katuFiltro.jsx'
import KatuCard from '../../components/katu/KatuCard.jsx'
import PaginadorModulo from '../../components/PaginadorModulo.jsx'

const TAMANO = 9

export default function CatalogoLista({ tipo }) {
  const { session } = useAuth()
  const { facultad } = useVista()
  const { q, categoria, orden } = useKatuFiltro()
  const [pagina, setPagina] = useState(0)
  const [data, setData] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState(null)

  useEffect(() => {
    setPagina(0)
  }, [q, categoria, orden, tipo, facultad?.codigo])

  useEffect(() => {
    let activo = true
    setCargando(true)
    setError(null)
    katuApi
      .catalogo(session.token, { q, categoria, tipo, orden, pagina, tamano: TAMANO, facultad: facultad?.codigo })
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
  }, [session.token, q, categoria, orden, pagina, tipo, facultad?.codigo])

  const totalPaginas = data?.totalPaginas || 0

  return (
    <div className="katu-lista">
      {error && <Message severity="error" text={error} className="w-full" />}
      {cargando && (
        <div className="katu-cargando">
          <ProgressSpinner style={{ width: '40px', height: '40px' }} />
        </div>
      )}

      {!cargando && data && data.contenido.length === 0 && (
        <div className="katu-vacio">
          <i className="pi pi-search" aria-hidden="true" />
          <p>No encontramos servicios con esos filtros.</p>
        </div>
      )}

      <div className="katu-grid">
        {data?.contenido.map((servicio) => (
          <KatuCard key={servicio.id} servicio={servicio} onError={setError} />
        ))}
      </div>

      <PaginadorModulo
        pagina={pagina}
        totalPaginas={totalPaginas}
        total={data?.total ?? 0}
        onCambiar={setPagina}
        variante="katu"
      />
    </div>
  )
}

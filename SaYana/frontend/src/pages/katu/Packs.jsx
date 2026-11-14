import { useEffect, useState } from 'react'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { useAuth } from '../../lib/auth.jsx'
import { katuApi } from '../../lib/katu.js'
import { useVista } from '../../lib/vista.jsx'
import { ordenarLista, useKatuFiltro } from '../../lib/katuFiltro.jsx'
import PackCard from '../../components/katu/PackCard.jsx'

export default function Packs() {
  const { session } = useAuth()
  const { facultad } = useVista()
  const { q, orden } = useKatuFiltro()
  const [packs, setPacks] = useState(null)
  const [error, setError] = useState(null)

  useEffect(() => {
    katuApi
      .packs(session.token, facultad?.codigo)
      .then(setPacks)
      .catch((err) => setError(err.message))
  }, [session.token, facultad?.codigo])

  const visibles = ordenarLista(
    (packs || []).filter(
      (pack) =>
        !q.trim() ||
        `${pack.nombre} ${pack.codigo} ${pack.descripcion || ''}`.toLowerCase().includes(q.toLowerCase()),
    ),
    orden,
  )

  return (
    <div className="katu">
      <header className="katu-hero katu-hero-packs">
        <div>
          <span className="katu-eyebrow">SaYana Katu · Packs</span>
          <h1>Packs con precio especial</h1>
          <p>Combina varios servicios y trámites en un solo pago, con descuento frente al precio individual.</p>
        </div>
      </header>

      {error && <Message severity="error" text={error} className="w-full" />}
      {!packs && !error && (
        <div className="katu-cargando">
          <ProgressSpinner style={{ width: '40px', height: '40px' }} />
        </div>
      )}

      <div className="katu-grid katu-grid-packs">
        {visibles.map((pack) => (
          <PackCard key={pack.id} pack={pack} onError={setError} />
        ))}
      </div>

      {packs && visibles.length === 0 && (
        <div className="katu-vacio">
          <i className="pi pi-search" aria-hidden="true" />
          <p>No encontramos packs con esa búsqueda.</p>
        </div>
      )}
    </div>
  )
}

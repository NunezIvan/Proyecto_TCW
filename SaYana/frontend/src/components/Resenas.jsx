import { useCallback, useEffect, useState } from 'react'
import { useAuth } from '../lib/auth.jsx'
import { resenasApi } from '../lib/resenas.js'

export default function Resenas({ modulo, tipo, referenciaId }) {
  const { session } = useAuth()
  const token = session?.token
  const [datos, setDatos] = useState(null)
  const [calificacion, setCalificacion] = useState(5)
  const [comentario, setComentario] = useState('')
  const [error, setError] = useState('')
  const [ok, setOk] = useState('')

  const cargar = useCallback(async () => {
    if (!token || !referenciaId) return
    try {
      const r = await resenasApi.resumen(token, { modulo, tipo, referenciaId })
      setDatos(r)
      if (r?.miResena) {
        setCalificacion(r.miResena.calificacion)
        setComentario(r.miResena.comentario || '')
      }
    } catch (e) {
      setError(e.message)
    }
  }, [token, modulo, tipo, referenciaId])

  useEffect(() => {
    cargar()
  }, [cargar])

  const guardar = async (e) => {
    e.preventDefault()
    setError('')
    setOk('')
    try {
      await resenasApi.guardar(token, {
        modulo,
        tipo,
        referenciaId,
        calificacion,
        comentario,
      })
      setOk('Gracias por tu reseña')
      await cargar()
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <section className="resenas">
      <h3>Reseñas</h3>
      {datos && (
        <p>
          Promedio {datos.promedio} · {datos.total} reseñas
        </p>
      )}
      <div className="resenas-estrellas">
        {[1, 2, 3, 4, 5].map((n) => (
          <button
            key={n}
            type="button"
            aria-label={`${n} estrellas`}
            className={n <= calificacion ? 'activa' : ''}
            onClick={() => setCalificacion(n)}
          >
            ★
          </button>
        ))}
      </div>
      <form onSubmit={guardar}>
        <textarea
          value={comentario}
          onChange={(e) => setComentario(e.target.value)}
          maxLength={500}
          placeholder="Cuéntanos cómo te fue (máx. 500)"
          rows={3}
        />
        <button type="submit">Enviar reseña</button>
      </form>
      {error && <p className="resenas-error">{error}</p>}
      {ok && <p className="resenas-ok">{ok}</p>}
      <ul>
        {(datos?.resenas || []).map((r) => (
          <li key={r.id}>
            <strong>{'★'.repeat(r.calificacion)}</strong>
            <span>{r.comentario}</span>
          </li>
        ))}
      </ul>
    </section>
  )
}

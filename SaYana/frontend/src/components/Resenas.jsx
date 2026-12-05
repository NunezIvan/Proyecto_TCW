import { useCallback, useEffect, useState } from 'react'
import { useAuth } from '../lib/auth.jsx'
import { resenasApi } from '../lib/resenas.js'

const ETIQUETAS = ['Muy mala', 'Mala', 'Regular', 'Buena', 'Excelente']

export default function Resenas({ modulo, tipo, referenciaId, puedeEscribir = true }) {
  const { session } = useAuth()
  const token = session?.token
  const [datos, setDatos] = useState(null)
  const [calificacion, setCalificacion] = useState(0)
  const [hover, setHover] = useState(0)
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
      } else {
        setCalificacion(0)
        setComentario('')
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
    if (!calificacion) {
      setError('Selecciona una calificación de 1 a 5 estrellas')
      return
    }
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

  const visibles = hover || calificacion
  const acento = `resenas-${(modulo || '').toLowerCase()}`

  if (!puedeEscribir && datos && datos.total === 0) {
    return null
  }

  return (
    <section className={`resenas ${acento}`} data-testid="resenas">
      <div className="resenas-cabecera">
        <div>
          <h3>Reseñas</h3>
          {datos && (
            <p className="resenas-promedio">
              <span className="resenas-promedio-nota">{datos.promedio.toFixed(1)}</span>
              <span>
                {datos.total === 1 ? '1 reseña' : `${datos.total} reseñas`}
              </span>
            </p>
          )}
        </div>
        {datos?.miResena && <span className="resenas-insignia">Tu reseña</span>}
      </div>

      {puedeEscribir && (
        <form className="resenas-form" onSubmit={guardar}>
          <div className="resenas-campo">
            <span className="resenas-label" id="resenas-calificacion-label">
              Tu calificación
            </span>
            <div
              className="resenas-estrellas"
              role="radiogroup"
              aria-labelledby="resenas-calificacion-label"
              onMouseLeave={() => setHover(0)}
            >
              {[1, 2, 3, 4, 5].map((n) => (
                <button
                  key={n}
                  type="button"
                  role="radio"
                  aria-checked={calificacion === n}
                  aria-label={`${n} de 5 estrellas`}
                  className={`resenas-estrella${n <= visibles ? ' activa' : ''}`}
                  onMouseEnter={() => setHover(n)}
                  onFocus={() => setHover(n)}
                  onBlur={() => setHover(0)}
                  onClick={() => setCalificacion(n)}
                >
                  ★
                </button>
              ))}
              <span className={`resenas-etiqueta${visibles ? ' activa' : ''}`}>
                {visibles ? ETIQUETAS[visibles - 1] : 'Sin calificar'}
              </span>
            </div>
          </div>

          <textarea
            className="resenas-comentario"
            value={comentario}
            onChange={(e) => setComentario(e.target.value)}
            maxLength={500}
            placeholder="Cuéntanos cómo te fue (máx. 500 caracteres)"
            rows={3}
          />

          <div className="resenas-acciones">
            <span className="resenas-contador">{comentario.length}/500</span>
            <button type="submit" className="resenas-enviar">
              Enviar reseña
            </button>
          </div>
        </form>
      )}

      {!puedeEscribir && (
        <p className="resenas-solo-lectura">
          Solo quien registró el trámite puede dejar una reseña. Estas valoraciones ayudan a mejorar
          el proceso.
        </p>
      )}

      {error && <p className="resenas-error">{error}</p>}
      {ok && <p className="resenas-ok">{ok}</p>}

      {(datos?.resenas || []).length > 0 && (
        <ul className="resenas-lista">
          {(datos?.resenas || []).map((r) => (
            <li key={r.id} className="resenas-item">
              <div className="resenas-item-cabecera">
                <strong className="resenas-item-estrellas">{'★'.repeat(r.calificacion)}</strong>
                <span className="resenas-item-autor">{r.usuarioNombre || 'Usuario'}</span>
              </div>
              {r.comentario && <p>{r.comentario}</p>}
            </li>
          ))}
        </ul>
      )}
    </section>
  )
}

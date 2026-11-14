import { motion } from 'framer-motion'
import { useAnimaciones } from '../lib/animaciones.js'

const NUM_BARRAS = 10
const DURACION_BASE = 0.3
const DURACION_INCREMENTO = 0.04

export default function TransicionBarras({ overlay, onCompletar }) {
  const { animaciones } = useAnimaciones()

  if (!overlay || !animaciones) {
    return null
  }

  const { destino, fase } = overlay
  const claro = destino.color
  const oscuro = `color-mix(in srgb, ${destino.color} 55%, #000000)`

  return (
    <div className="transicion-barras" aria-hidden="true" data-testid="transicion-barras">
      <div className="transicion-barras-grupo">
        {Array.from({ length: NUM_BARRAS }).map((_, indice) => (
          <motion.span
            key={indice}
            className="transicion-barra"
            style={{ background: indice % 2 === 0 ? claro : oscuro }}
            initial={{ x: '100%' }}
            animate={{ x: fase === 'entrada' ? '0%' : '-100%' }}
            transition={{
              duration: DURACION_BASE + indice * DURACION_INCREMENTO,
              ease: 'easeInOut',
            }}
            onAnimationComplete={indice === NUM_BARRAS - 1 ? onCompletar : undefined}
          />
        ))}
      </div>
    </div>
  )
}

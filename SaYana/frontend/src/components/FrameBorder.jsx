import { useId } from 'react'
import '../theme/frame-border.css'
import { MARCO_D } from './marcoGrecaPath.js'

const V = 600
const S = 88
const PIEZAS = [
  ['tl', `0 0 ${S} ${S}`],
  ['t', `${S} 0 ${V - 2 * S} ${S}`],
  ['tr', `${V - S} 0 ${S} ${S}`],
  ['l', `0 ${S} ${S} ${V - 2 * S}`],
  ['r', `${V - S} ${S} ${S} ${V - 2 * S}`],
  ['bl', `0 ${V - S} ${S} ${S}`],
  ['b', `${S} ${V - S} ${V - 2 * S} ${S}`],
  ['br', `${V - S} ${V - S} ${S} ${S}`],
]

const SVG_BASE = `<svg xmlns="http://www.w3.org/2000/svg" width="${V}" height="${V}" viewBox="0 0 ${V} ${V}"><path d="${MARCO_D}" fill="currentColor" fill-rule="evenodd"/></svg>`
const cache = new Map()
const bordeDataUri = (color) => {
  if (!cache.has(color)) {
    cache.set(color, `url("data:image/svg+xml,${encodeURIComponent(SVG_BASE.replace(/currentColor/g, color))}")`)
  }
  return cache.get(color)
}

export default function FrameBorder({
  children,
  color,
  grosor = 48,
  className = '',
  contentClassName = '',
  overlay = false,
  ...rest
}) {
  const id = `marco-${useId().replace(/[:]/g, '')}`

  if (overlay) {
    return (
      <span
        className={`frame-border--overlay ${className}`}
        style={{
          borderWidth: `${grosor}px`,
          borderImageSource: bordeDataUri(color || 'currentColor'),
          borderImageSlice: S,
          borderImageRepeat: 'round',
        }}
        aria-hidden="true"
        {...rest}
      />
    )
  }

  const style = { '--fb-g': `${grosor}px` }
  if (color) style['--fb-color'] = color

  return (
    <div className={`frame-border ${className}`} style={style} {...rest}>
      <svg width="0" height="0" className="frame-border__defs" aria-hidden="true" focusable="false">
        <defs>
          <path id={id} d={MARCO_D} fill="currentColor" fillRule="evenodd" />
        </defs>
      </svg>
      {PIEZAS.map(([k, vb]) => (
        <svg
          key={k}
          className={`fb-${k}`}
          viewBox={vb}
          preserveAspectRatio="none"
          aria-hidden="true"
          focusable="false"
        >
          <use href={`#${id}`} />
        </svg>
      ))}
      <div className={`frame-border__content ${contentClassName}`}>{children}</div>
    </div>
  )
}

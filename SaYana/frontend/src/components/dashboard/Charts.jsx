const numero = new Intl.NumberFormat('es-PE', { maximumFractionDigits: 2 })
const entero = new Intl.NumberFormat('es-PE', { maximumFractionDigits: 0 })
const moneda = new Intl.NumberFormat('es-PE', { style: 'currency', currency: 'PEN', maximumFractionDigits: 2 })

export const fmtNumero = (valor) => numero.format(Number(valor) || 0)
export const fmtEntero = (valor) => entero.format(Number(valor) || 0)
export const fmtMoneda = (valor) => moneda.format(Number(valor) || 0)
export const fmtMonedaEje = (valor) => {
  const numeroValor = Number(valor) || 0
  if (numeroValor >= 1000000) return `S/ ${(numeroValor / 1000000).toFixed(1)}M`
  if (numeroValor >= 1000) return `S/ ${Math.round(numeroValor / 1000)}k`
  return `S/ ${Math.round(numeroValor)}`
}
export const fmtPorcentaje = (valor) => `${(Number(valor) || 0).toFixed(1)}%`
export const fmtFecha = (fecha) => {
  if (!fecha) return ''
  const [anio, mes, dia] = String(fecha).slice(0, 10).split('-')
  return `${dia}/${mes}`
}

export function LineaSerie({ datos = [], color = '#7A1C24', valor = (d) => d.valor, formato = fmtNumero, formatoEje, titulo }) {
  if (!datos.length) {
    return <p className="dash-vacio">No hay datos para el rango seleccionado.</p>
  }
  const ancho = 640
  const alto = 190
  const margenX = 14
  const margenY = 26
  const etiquetaEje = formatoEje || ((v) => (Number.isInteger(v) ? fmtEntero(v) : formato(v)))
  const valores = datos.map((d) => Number(valor(d)) || 0)
  const maximo = Math.max(...valores, 1)
  const paso = datos.length > 1 ? (ancho - margenX * 2) / (datos.length - 1) : 0
  const puntos = valores.map((v, i) => {
    const x = margenX + i * paso
    const y = alto - margenY - (v / maximo) * (alto - margenY * 2)
    return [x, y, v, datos[i]]
  })
  const linea = puntos.map(([x, y], i) => `${i === 0 ? 'M' : 'L'} ${x.toFixed(1)} ${y.toFixed(1)}`).join(' ')
  const area = `${linea} L ${(ancho - margenX).toFixed(1)} ${alto - margenY} L ${margenX} ${alto - margenY} Z`
  return (
    <div className="dash-linea">
      {titulo && <span className="dash-chart-caption">{titulo}</span>}
      <svg viewBox={`0 0 ${ancho} ${alto}`} role="img" aria-label={titulo || 'Serie temporal'}>
        {[0, 0.25, 0.5, 0.75, 1].map((p) => {
          const y = alto - margenY - p * (alto - margenY * 2)
          return (
            <g key={p}>
              <line x1={margenX} x2={ancho - margenX} y1={y} y2={y} className="dash-grid-line" />
              <text x={margenX} y={y - 4} className="dash-grid-label">
                {etiquetaEje(maximo * p)}
              </text>
            </g>
          )
        })}
        <path d={area} fill={color} opacity="0.12" />
        <path d={linea} fill="none" stroke={color} strokeWidth="2.5" strokeLinejoin="round" strokeLinecap="round" />
        {puntos.map(([x, y, v, d], i) => (
          <g key={`${d.fecha || i}-${i}`}>
            <circle cx={x} cy={y} r="3.2" fill="#fff" stroke={color} strokeWidth="1.6" />
            <title>{`${d.fecha || ''}: ${formato(v)}`}</title>
          </g>
        ))}
        <text x={margenX} y={alto - 5} className="dash-grid-label">{fmtFecha(datos[0]?.fecha)}</text>
        <text x={ancho - margenX} y={alto - 5} textAnchor="end" className="dash-grid-label">
          {fmtFecha(datos[datos.length - 1]?.fecha)}
        </text>
      </svg>
    </div>
  )
}

export function Barras({ items = [], color = '#7A1C24', formato = fmtEntero, monto = false }) {
  if (!items.length) {
    return <p className="dash-vacio">No hay datos para el rango seleccionado.</p>
  }
  const maximo = Math.max(...items.map((item) => Number(item.cantidad) || 0), 1)
  return (
    <ul className="dash-barras">
      {items.map((item) => (
        <li key={item.label}>
          <div className="dash-barra-cabecera">
            <span title={item.label}>{item.label}</span>
            <strong>
              {formato(item.cantidad)}
              {monto && item.monto !== undefined ? ` · ${fmtMoneda(item.monto)}` : ''}
            </strong>
          </div>
          <div className="dash-barra">
            <i style={{ width: `${Math.max(3, (Number(item.cantidad) / maximo) * 100)}%`, background: color }} />
          </div>
        </li>
      ))}
    </ul>
  )
}

export function Dona({ items = {}, colores = {}, titulo }) {
  const entradas = Object.entries(items).filter(([, valor]) => Number(valor) > 0)
  const total = entradas.reduce((suma, [, valor]) => suma + Number(valor), 0)
  if (!total) {
    return <p className="dash-vacio">No hay datos para el rango seleccionado.</p>
  }
  const radio = 52
  const circunferencia = 2 * Math.PI * radio
  let acumulado = 0
  return (
    <div className="dash-dona">
      <div className="dash-dona-svg">
        <svg viewBox="0 0 140 140" role="img" aria-label={titulo || 'Distribución'}>
          <circle cx="70" cy="70" r={radio} fill="none" stroke="var(--surface-border)" strokeWidth="13" />
          {entradas.map(([etiqueta, valor], indice) => {
            const proporcion = Number(valor) / total
            const segmento = (
              <circle
                key={etiqueta}
                cx="70"
                cy="70"
                r={radio}
                fill="none"
                stroke={colores[etiqueta] || ['#7A1C24', '#0D9F6E', '#1D70D6', '#4338CA', '#C59B3F', '#6B7280'][indice % 6]}
                strokeWidth="13"
                strokeDasharray={`${proporcion * circunferencia} ${circunferencia}`}
                strokeDashoffset={-acumulado * circunferencia}
                transform="rotate(-90 70 70)"
              />
            )
            acumulado += proporcion
            return segmento
          })}
          <text x="70" y="67" textAnchor="middle" className="dash-dona-total">{fmtEntero(total)}</text>
          <text x="70" y="84" textAnchor="middle" className="dash-dona-caption">total</text>
        </svg>
      </div>
      <ul className="dash-leyenda">
        {entradas.map(([etiqueta, valor], indice) => (
          <li key={etiqueta}>
            <i style={{ background: colores[etiqueta] || ['#7A1C24', '#0D9F6E', '#1D70D6', '#4338CA', '#C59B3F', '#6B7280'][indice % 6] }} />
            <span>{etiqueta}</span>
            <strong>{fmtEntero(valor)}</strong>
          </li>
        ))}
      </ul>
    </div>
  )
}

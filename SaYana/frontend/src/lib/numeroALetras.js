const UNIDADES = ['CERO', 'UNO', 'DOS', 'TRES', 'CUATRO', 'CINCO', 'SEIS', 'SIETE', 'OCHO', 'NUEVE', 'DIEZ', 'ONCE',
  'DOCE', 'TRECE', 'CATORCE', 'QUINCE', 'DIECISEIS', 'DIECISIETE', 'DIECIOCHO', 'DIECINUEVE']
const DECENAS = ['', '', 'VEINTE', 'TREINTA', 'CUARENTA', 'CINCUENTA', 'SESENTA', 'SETENTA', 'OCHENTA', 'NOVENTA']
const CENTENAS = ['', 'CIENTO', 'DOSCIENTOS', 'TRESCIENTOS', 'CUATROCIENTOS', 'QUINIENTOS', 'SEISCIENTOS',
  'SETECIENTOS', 'OCHOCIENTOS', 'NOVECIENTOS']

function letras(numero) {
  if (numero === 0) return 'CERO'
  if (numero < 20) return UNIDADES[numero]
  if (numero < 100) {
    const decena = Math.floor(numero / 10)
    const unidad = numero % 10
    if (unidad === 0) return DECENAS[decena]
    return decena === 2 ? `VEINTI${UNIDADES[unidad]}` : `${DECENAS[decena]} Y ${UNIDADES[unidad]}`
  }
  if (numero < 1000) {
    const centena = Math.floor(numero / 100)
    const resto = numero % 100
    const base = centena === 1 && resto === 0 ? 'CIEN' : CENTENAS[centena]
    return resto === 0 ? base : `${base} ${letras(resto)}`
  }
  const miles = Math.floor(numero / 1000)
  const resto = numero % 1000
  const base = miles === 1 ? 'MIL' : `${letras(miles)} MIL`
  return resto === 0 ? base : `${base} ${letras(resto)}`
}

export function sonSoles(total) {
  const valor = Number(total || 0)
  const entero = Math.floor(valor)
  const centavos = Math.round((valor - entero) * 100)
  const texto = entero === 1 ? 'UN' : letras(entero)
  return `${texto} Y ${String(centavos).padStart(2, '0')}/100 SOLES`
}

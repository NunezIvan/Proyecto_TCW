import { useId } from 'react'

export default function GrecaDivider({ color = '#D49B35', className = '', grosor = 2, altura = 12 }) {
  const id = useId()
  const unidad = altura * 2
  const a = altura * 0.3
  const b = altura * 0.6
  const d = `M0 ${altura - 1} h${a} v-${b} h${b} v${a} h-${a} v${a} h${unidad - b}`
  return (
    <svg
      className={className}
      width="100%"
      height={altura}
      aria-hidden="true"
      focusable="false"
      preserveAspectRatio="none"
    >
      <defs>
        <pattern id={id} width={unidad} height={altura} patternUnits="userSpaceOnUse">
          <path d={d} fill="none" stroke={color} strokeWidth={grosor} strokeLinecap="square" />
        </pattern>
      </defs>
      <rect width="100%" height="100%" fill={`url(#${id})`} />
    </svg>
  )
}

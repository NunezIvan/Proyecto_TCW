export const CHACANA_PATH =
  'M43 7 H57 V21 H71 V29 H93 V71 H71 V79 H57 V93 H43 V79 H29 V71 H7 V29 H29 V21 H43 Z'

export default function Chacana({ color = 'currentColor', className = '', title }) {
  return (
    <svg
      className={className}
      viewBox="0 0 100 100"
      role={title ? 'img' : 'presentation'}
      aria-hidden={title ? undefined : 'true'}
      focusable="false"
    >
      {title && <title>{title}</title>}
      <path d={CHACANA_PATH} fill={color} />
    </svg>
  )
}

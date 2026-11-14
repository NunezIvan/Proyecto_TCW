import { Button } from 'primereact/button'

export default function PaginadorModulo({ pagina, totalPaginas, total, onCambiar, variante = 'katu' }) {
  if (!totalPaginas || totalPaginas <= 1) {
    return null
  }
  return (
    <div className={`paginador-modulo ${variante}-paginador`}>
      <Button
        icon="pi pi-angle-left"
        text
        rounded
        disabled={pagina === 0}
        onClick={() => onCambiar(pagina - 1)}
        aria-label="Página anterior"
      />
      <span>
        Página <strong>{pagina + 1}</strong> de {totalPaginas} · {total} resultados
      </span>
      <Button
        icon="pi pi-angle-right"
        text
        rounded
        disabled={pagina >= totalPaginas - 1}
        onClick={() => onCambiar(pagina + 1)}
        aria-label="Página siguiente"
      />
    </div>
  )
}

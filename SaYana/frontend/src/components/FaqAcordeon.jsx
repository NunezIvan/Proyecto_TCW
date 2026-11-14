export default function FaqAcordeon({ preguntas, color = '#D49B35' }) {
  return (
    <div className="faq" style={{ '--faq-color': color }} data-testid="faq">
      {preguntas.map((item) => (
        <details className="faq-item" key={item.pregunta}>
          <summary>
            <span className="faq-rombo" aria-hidden="true" />
            <span className="faq-pregunta">{item.pregunta}</span>
            <i className="pi pi-chevron-down faq-icono" aria-hidden="true" />
          </summary>
          <p>{item.respuesta}</p>
        </details>
      ))}
    </div>
  )
}

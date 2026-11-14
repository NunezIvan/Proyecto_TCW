import CatalogoLista from './CatalogoLista.jsx'

export default function Tramites() {
  return (
    <div className="katu">
      <header className="katu-hero katu-hero-tramites">
        <div>
          <span className="katu-eyebrow">SaYana Katu · Trámites</span>
          <h1>Trámites y tasas</h1>
          <p>Tasas que habilitan tus trámites en Kipu: el pago se valida automáticamente, sin vouchers.</p>
        </div>
      </header>
      <CatalogoLista tipo="TRAMITE" />
    </div>
  )
}

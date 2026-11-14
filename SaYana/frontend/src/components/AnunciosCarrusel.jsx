import { Link } from 'react-router-dom'
import { Carousel } from 'primereact/carousel'
import { ANUNCIOS } from '../lib/anuncios.js'
import Chacana from './Chacana.jsx'

const responsiveOptions = [
  { breakpoint: '1024px', numVisible: 1, numScroll: 1 },
  { breakpoint: '640px', numVisible: 1, numScroll: 1 },
]

function PlantillaBanner(anuncio) {
  return (
    <article className="banner" style={{ '--eco-color': anuncio.color }}>
      <img className="banner-imagen" src={anuncio.imagen} alt="" aria-hidden="true" />
      <div className="banner-overlay" />
      <Chacana className="banner-chacana" color="#ffffff" />
      <div className="banner-contenido">
        <span className="banner-etiqueta">{anuncio.etiqueta}</span>
        <img className="banner-logo" src={anuncio.logo} alt="" aria-hidden="true" />
        <h2>{anuncio.titulo}</h2>
        <p>{anuncio.texto}</p>
        <Link to={anuncio.enlace} className="banner-cta">
          {anuncio.cta} <i className="pi pi-arrow-right" aria-hidden="true" />
        </Link>
      </div>
    </article>
  )
}

export default function AnunciosCarrusel() {
  return (
    <section className="banners" aria-label="Novedades y avisos" data-testid="banners">
      <Carousel
        value={ANUNCIOS}
        numVisible={1}
        numScroll={1}
        circular
        autoplayInterval={6500}
        responsiveOptions={responsiveOptions}
        itemTemplate={PlantillaBanner}
        showIndicators
        showNavigators
        className="banners-carrusel"
      />
    </section>
  )
}

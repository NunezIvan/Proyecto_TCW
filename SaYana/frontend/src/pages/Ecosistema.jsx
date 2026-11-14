import { Link, Navigate, useParams } from 'react-router-dom'
import { useAuth } from '../lib/auth.jsx'
import { ECOSISTEMA, FAQ_GENERAL, elementoPorSlug } from '../lib/ecosistema.js'
import { DEMOS } from '../components/EcoDemos.jsx'
import Chacana, { CHACANA_PATH } from '../components/Chacana.jsx'
import GrecaDivider from '../components/GrecaDivider.jsx'
import FaqAcordeon from '../components/FaqAcordeon.jsx'
import PublicNav from '../components/PublicNav.jsx'
import PublicFooter from '../components/PublicFooter.jsx'

export default function Ecosistema() {
  const { slug } = useParams()
  const { session } = useAuth()
  const elemento = elementoPorSlug(slug)

  if (!elemento) {
    return <Navigate to="/sayana" replace />
  }

  const Demo = DEMOS[elemento.demo]
  const otros = ECOSISTEMA.filter((otro) => otro.slug !== elemento.slug)

  return (
    <div
      className="eco-page"
      style={{ '--eco-color': elemento.color, '--eco-color-oscuro': elemento.colorOscuro }}
    >
      <PublicNav />

      <section className="eco-hero">
        <svg className="eco-hero-pattern" aria-hidden="true" focusable="false">
          <defs>
            <pattern id="patron-eco" width="120" height="120" patternUnits="userSpaceOnUse">
              <path
                d={CHACANA_PATH}
                fill="none"
                stroke="#D49B35"
                strokeWidth="1.8"
                opacity="0.6"
                transform="translate(14,14) scale(0.92)"
              />
            </pattern>
          </defs>
          <rect width="100%" height="100%" fill="url(#patron-eco)" />
        </svg>
        <div className="eco-hero-content">
          <span className="eco-hero-chip">{elemento.estado}</span>
          <div className="eco-hero-plaque-frame">
            <div className="eco-hero-plaque">
              <img src={elemento.logo} alt={`Logo ${elemento.nombre}`} className="eco-hero-logo" />
            </div>
          </div>
          <h1>{elemento.tagline}</h1>
          <GrecaDivider className="eco-hero-greca" />
          <p className="eco-hero-desc">{elemento.descripcion}</p>
          <div className="eco-hero-cta">
            <Link to={session ? '/hub' : '/acceso'} className="eco-btn eco-btn-primario">
              {session ? 'Ir al hub' : 'Ingresar al ecosistema'}
              <i className="pi pi-arrow-right" aria-hidden="true" />
            </Link>
            {elemento.slug === 'kipu' && (
              <Link to="/kipu/tupa" className="eco-btn eco-btn-secundario">
                Consultar TUPA público
              </Link>
            )}
            <Link to="/" className="eco-btn eco-btn-secundario">
              Conocer SaYana
            </Link>
          </div>
        </div>
      </section>

      <section className="eco-section">
        <h2>¿Qué resuelve {elemento.nombre}?</h2>
        <div className="eco-features">
          {elemento.funcionalidades.map((funcionalidad) => (
            <article className="eco-feature" key={funcionalidad.titulo}>
              <span className="eco-feature-icono">
                <i className={`pi ${funcionalidad.icono}`} aria-hidden="true" />
              </span>
              <h3>{funcionalidad.titulo}</h3>
              <p>{funcionalidad.texto}</p>
            </article>
          ))}
        </div>
      </section>

      <section className="eco-section eco-demo-seccion">
        <h2>Vista previa interactiva</h2>
        <p className="eco-section-sub">
          Una simulación de la experiencia: prueba los controles, todo ocurre en tu navegador.
        </p>
        <Demo />
      </section>

      {elemento.galeria && (
        <section className="eco-section">
          <h2>Así se ve hoy</h2>
          <p className="eco-section-sub">Capturas reales del hub.</p>
          <div className="eco-galeria">
            {elemento.galeria.map((imagen) => (
              <figure key={imagen.src}>
                <img src={imagen.src} alt={imagen.alt} loading="lazy" />
                <figcaption>{imagen.caption}</figcaption>
              </figure>
            ))}
          </div>
        </section>
      )}

      <section className="eco-section eco-integracion">
        <div className="eco-integracion-texto">
          <h2>En el ecosistema</h2>
          <p>{elemento.integracion}</p>
        </div>
        <div className="eco-otros">
          {otros.map((otro) => (
            <Link
              key={otro.slug}
              to={`/sayana${otro.slug === 'sayana' ? '' : `/${otro.slug}`}`}
              className="eco-otro"
              style={{ '--otro-color': otro.color }}
            >
              <Chacana className="eco-otro-chacana" color={otro.color} />
              <img src={otro.logo} alt={`Logo ${otro.nombre}`} />
              <span className="eco-otro-nombre">{otro.nombre}</span>
              <span className="eco-otro-sub">{otro.subtitulo}</span>
            </Link>
          ))}
        </div>
      </section>

      {elemento.slug === 'sayana' && (
        <section className="eco-section eco-faq-seccion">
          <h2>Preguntas frecuentes</h2>
          <p className="eco-section-sub">Lo esencial para empezar a usar el ecosistema.</p>
          <FaqAcordeon preguntas={FAQ_GENERAL} color="#7A1C24" />
        </section>
      )}

      <section className="eco-cta-band">
        <h2>Todo el ecosistema, con una sola cuenta</h2>
        <p>Ingresa con tu correo institucional o regístrate con DNI/RUC.</p>
        <Link to={session ? '/hub' : '/acceso'} className="eco-btn eco-btn-claro">
          {session ? 'Ir al hub' : 'Empezar ahora'}
        </Link>
      </section>

      <PublicFooter />
    </div>
  )
}

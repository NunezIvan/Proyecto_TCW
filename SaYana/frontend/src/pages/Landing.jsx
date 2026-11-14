import { Link, Navigate } from 'react-router-dom'
import { useAuth } from '../lib/auth.jsx'
import { ECOSISTEMA } from '../lib/ecosistema.js'
import Chacana, { CHACANA_PATH } from '../components/Chacana.jsx'
import GrecaDivider from '../components/GrecaDivider.jsx'
import FrameBorder from '../components/FrameBorder.jsx'
import PublicNav from '../components/PublicNav.jsx'
import PublicFooter from '../components/PublicFooter.jsx'

export default function Landing() {
  const { session } = useAuth()

  if (session) {
    return <Navigate to="/hub" replace />
  }

  return (
    <div className="landing">
      <PublicNav />

      <section className="landing-hero">
        <svg className="hero-pattern" aria-hidden="true" focusable="false">
          <defs>
            <pattern id="patron-chacana" width="120" height="120" patternUnits="userSpaceOnUse">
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
          <rect width="100%" height="100%" fill="url(#patron-chacana)" />
        </svg>

        <div className="landing-hero-content">
          <div className="hero-plaque-frame">
            <div className="hero-plaque">
              <img src="/brand/sayana-logo.png" alt="SaYana — eKoSysteM" className="hero-logo" />
            </div>
          </div>
          <p className="landing-hero-eyebrow">
            Universidad Nacional Mayor de San Marcos · Decana de América
          </p>
          <h1>El ecosistema digital de San Marcos</h1>
          <GrecaDivider className="hero-greca" />
          <p className="landing-hero-sub">
            Pagos, trámites, espacios e incidencias conectados en un solo lugar, con identidad
            única para la comunidad sanmarquina y el público externo.
          </p>
          <div className="landing-audience">
            <Link to="/acceso?tipo=interno" className="audience-panel">
              <FrameBorder overlay color="#D49B35" grosor={13} />
              <i className="pi pi-id-card" aria-hidden="true" />
              <span className="audience-title">Comunidad UNMSM</span>
              <span className="audience-text">
                Ingresa con tu correo institucional @unmsm.edu.pe
              </span>
              <span className="audience-cta">
                Ingresar <i className="pi pi-arrow-right" aria-hidden="true" />
              </span>
            </Link>
            <Link to="/acceso?tipo=externo" className="audience-panel">
              <FrameBorder overlay color="#D49B35" grosor={13} />
              <i className="pi pi-user-plus" aria-hidden="true" />
              <span className="audience-title">Público externo</span>
              <span className="audience-text">
                Regístrate o ingresa con tu DNI o RUC para usar los servicios
              </span>
              <span className="audience-cta">
                Continuar <i className="pi pi-arrow-right" aria-hidden="true" />
              </span>
            </Link>
          </div>
        </div>

        <div className="hero-ecosystem">
          <h2>Un ecosistema, cuatro aplicaciones</h2>
          <p className="hero-ecosystem-sub">
            Cada aplicación resuelve un proceso clave de la universidad. Entra a su página para
            conocerla a detalle.
          </p>
          <div className="hero-ecosystem-grid">
            {ECOSISTEMA.map((elemento) => (
              <Link
                to={`/sayana${elemento.slug === 'sayana' ? '' : `/${elemento.slug}`}`}
                className="eco-card"
                key={elemento.slug}
                style={{ '--eco-color': elemento.color }}
              >
                <FrameBorder overlay color={elemento.color} grosor={13} />
                <Chacana className="eco-chacana" color={elemento.color} />
                <img className="eco-logo" src={elemento.logo} alt={`Logo ${elemento.nombre}`} />
                <h3 className="eco-nombre">{elemento.nombre}</h3>
                <span className="eco-sub">{elemento.subtitulo}</span>
                <p className="eco-desc">{elemento.tagline}</p>
                <span className="eco-card-cta">
                  Conocer más <i className="pi pi-arrow-right" aria-hidden="true" />
                </span>
              </Link>
            ))}
          </div>
        </div>
      </section>

      <section className="landing-institucional">
        <GrecaDivider className="institucional-greca" />
        <div className="landing-institucional-brand">
          <img src="/brand/unmsm.webp" alt="Escudo de la UNMSM" />
          <p>
            <strong>Universidad Nacional Mayor de San Marcos</strong>
            <br />
            Decana de América, fundada en 1551
          </p>
        </div>
        <div className="landing-stats">
          <div className="landing-stat">
            <span className="landing-stat-value">4</span>
            <span className="landing-stat-label">aplicaciones integradas: Hub, Katu, Kipu y Kancha</span>
          </div>
          <div className="landing-stat">
            <span className="landing-stat-value">2</span>
            <span className="landing-stat-label">vías de identidad: correo institucional y DNI/RUC</span>
          </div>
          <div className="landing-stat">
            <span className="landing-stat-value">1</span>
            <span className="landing-stat-label">punto de entrada para toda la comunidad y el público externo</span>
          </div>
        </div>
      </section>

      <PublicFooter credito />
    </div>
  )
}

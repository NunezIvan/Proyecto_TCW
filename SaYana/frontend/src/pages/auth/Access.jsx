import { useState } from 'react'
import { Link, Navigate, useNavigate, useSearchParams } from 'react-router-dom'
import { Button } from 'primereact/button'
import { InputText } from 'primereact/inputtext'
import { Message } from 'primereact/message'
import { Password } from 'primereact/password'
import { apiFetch } from '../../lib/api.js'
import { useAuth } from '../../lib/auth.jsx'

const TABS = [
  { id: 'interno', label: 'Comunidad UNMSM', descripcion: 'Docentes, estudiantes y personal administrativo con correo institucional.' },
  { id: 'externo', label: 'Público externo', descripcion: 'Personas naturales y empresas que usan los servicios del ecosistema.' },
]

export default function Access() {
  const { session, signIn } = useAuth()
  const navigate = useNavigate()
  const [searchParams, setSearchParams] = useSearchParams()
  const tab = searchParams.get('tipo') === 'externo' ? 'externo' : 'interno'
  const [correo, setCorreo] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(false)

  if (session) {
    return <Navigate to="/hub" replace />
  }

  const cambiarTab = (siguiente) => {
    setError(null)
    setPassword('')
    setSearchParams({ tipo: siguiente })
  }

  const ejecutar = async (accion) => {
    setError(null)
    setCargando(true)
    try {
      await accion()
    } catch (err) {
      const detalles = err.details?.length ? ` (${err.details.join(' · ')})` : ''
      setError(`${err.message}${detalles}`)
    } finally {
      setCargando(false)
    }
  }

  const ingresar = (evento) => {
    evento.preventDefault()
    if (tab === 'interno' && !/^[^@\s]+@unmsm\.edu\.pe$/i.test(correo.trim())) {
      setError('Usa tu correo institucional @unmsm.edu.pe para la comunidad UNMSM.')
      return
    }
    ejecutar(async () => {
      const data = await apiFetch('/api/hub/auth/login', {
        metodo: 'POST',
        cuerpo: { correo: correo.trim(), password },
      })
      signIn(data)
      navigate('/hub')
    })
  }

  return (
    <div className="auth-page auth-page-split">
      <aside className="auth-brand-panel">
        <div className="auth-brand-panel-inner">
          <div className="auth-brand-head">
            <Link to="/" className="auth-brand-logo" aria-label="Volver a SaYana">
              <img src="/brand/sayana-logo.png" alt="SaYana — eKoSysteM" />
            </Link>
          </div>

          <div className="auth-brand-copy">
            <span className="auth-brand-eyebrow">UNMSM · Ecosistema digital</span>
            <h2>Bienvenido a <strong>SaYana</strong></h2>
            <p>Pagos, trámites, espacios e incidencias conectados en un solo lugar para la comunidad sanmarquina y el público externo.</p>
            <span className="auth-brand-rule" aria-hidden="true" />
            <small>Una identidad. Cuatro aplicaciones.</small>
          </div>

          <div className="auth-brand-grid" aria-hidden="true">
            <span /><span /><span /><span /><span /><span /><span /><span /><span />
          </div>

          <footer className="auth-brand-footer">
            <span>© 2026 SaYana</span>
            <span>Universidad Nacional Mayor de San Marcos</span>
          </footer>
        </div>
      </aside>

      <main className="auth-form-panel">
        <div className="auth-form-wrap">
          <div className="auth-mobile-brand">
            <Link to="/" aria-label="Volver a SaYana"><img src="/brand/sayana-logo.png" alt="SaYana — eKoSysteM" /></Link>
          </div>

          <div className="auth-heading">
            <span className="auth-eyebrow">Acceso al ecosistema</span>
            <h1>Bienvenido de nuevo</h1>
            <p>Selecciona tu tipo de cuenta para ingresar.</p>
          </div>

          <div className="auth-tabs" role="tablist" aria-label="Tipo de acceso">
            {TABS.map((item) => (
              <button
                key={item.id}
                type="button"
                role="tab"
                aria-selected={tab === item.id}
                className={`auth-tab ${tab === item.id ? 'activa' : ''}`}
                data-testid={`tab-${item.id}`}
                onClick={() => cambiarTab(item.id)}
              >
                <span>{item.label}</span>
              </button>
            ))}
          </div>

          <p className="auth-tab-descripcion">{TABS.find((item) => item.id === tab)?.descripcion}</p>

          {error && <Message severity="error" text={error} className="w-full" />}

          <form className="auth-form" onSubmit={ingresar}>
            <label htmlFor="correo">{tab === 'interno' ? 'Correo institucional' : 'Correo electrónico'}</label>
            <span className="auth-input-icon">
              <i className="pi pi-envelope" aria-hidden="true" />
              <InputText
                id="correo"
                type="email"
                value={correo}
                onChange={(e) => setCorreo(e.target.value)}
                placeholder={tab === 'interno' ? 'usuario@unmsm.edu.pe' : 'tucorreo@ejemplo.com'}
                autoComplete="username"
                required
              />
            </span>

            <label htmlFor="password">Contraseña</label>
            <Password
              inputId="password"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              feedback={false}
              toggleMask
              inputClassName="w-full"
              className="w-full"
              placeholder="Tu contraseña"
              autoComplete="current-password"
              required
            />

            <Button type="submit" label="Ingresar" icon="pi pi-arrow-right" iconPos="right" loading={cargando} />
          </form>

          {tab === 'externo' && (
            <div className="auth-register-links">
              <span>¿Aún no tienes cuenta?</span>
              <Link to="/registro/natural">Crear cuenta con DNI</Link>
              <Link to="/registro/legal">Registrar empresa con RUC</Link>
            </div>
          )}

          <p className="auth-legal">Al ingresar aceptas el uso responsable del ecosistema SaYana.</p>
        </div>
      </main>
    </div>
  )
}

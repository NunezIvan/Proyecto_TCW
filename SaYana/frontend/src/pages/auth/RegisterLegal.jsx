import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { InputText } from 'primereact/inputtext'
import { Message } from 'primereact/message'
import { Password } from 'primereact/password'
import { apiFetch } from '../../lib/api.js'
import { useAuth } from '../../lib/auth.jsx'

export default function RegisterLegal() {
  const { session, signIn } = useAuth()
  const navigate = useNavigate()
  const [datos, setDatos] = useState({
    ruc: '',
    razonSocial: '',
    representante: '',
    correo: '',
    password: '',
  })
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(false)

  if (session) {
    return <Navigate to="/hub" replace />
  }

  const cambiar = (campo) => (e) => setDatos((prev) => ({ ...prev, [campo]: e.target.value }))

  const registrar = async (evento) => {
    evento.preventDefault()
    setError(null)
    setCargando(true)
    try {
      const data = await apiFetch('/api/hub/auth/register/legal', {
        metodo: 'POST',
        cuerpo: datos,
      })
      signIn(data)
      navigate('/hub')
    } catch (err) {
      const detalles = err.details?.length ? ` (${err.details.join(' · ')})` : ''
      setError(`${err.message}${detalles}`)
    } finally {
      setCargando(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-container auth-container-angosto">
        <Link to="/" className="auth-logo">
          <img src="/brand/sayana-mark.svg" alt="Logo SaYana" />
          <span>SaYana</span>
        </Link>
        <form className="sayana-card auth-card" onSubmit={registrar}>
          <h2>Registrar persona jurídica</h2>
          <p>Registra tu empresa con RUC para gestionar servicios institucionales.</p>
          {error && <Message severity="error" text={error} className="w-full" />}
          <label htmlFor="ruc">RUC (inicia con 20)</label>
          <InputText id="ruc" value={datos.ruc} onChange={cambiar('ruc')} maxLength={11} required />
          <label htmlFor="razonSocial">Razón social</label>
          <InputText id="razonSocial" value={datos.razonSocial} onChange={cambiar('razonSocial')} required />
          <label htmlFor="representante">Representante legal</label>
          <InputText
            id="representante"
            value={datos.representante}
            onChange={cambiar('representante')}
            required
          />
          <label htmlFor="correo">Correo</label>
          <InputText id="correo" type="email" value={datos.correo} onChange={cambiar('correo')} required />
          <label htmlFor="password">Contraseña</label>
          <Password
            inputId="password"
            value={datos.password}
            onChange={cambiar('password')}
            toggleMask
            inputClassName="w-full"
            className="w-full"
            required
          />
          <Button type="submit" label="Registrar empresa" icon="pi pi-building" loading={cargando} />
          <div className="auth-links">
            <Link to="/acceso">Ya tengo cuenta</Link>
            <Link to="/registro/natural">Registro con DNI</Link>
          </div>
        </form>
      </div>
    </div>
  )
}

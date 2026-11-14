import { useState } from 'react'
import { Link, Navigate, useNavigate } from 'react-router-dom'
import { Button } from 'primereact/button'
import { InputText } from 'primereact/inputtext'
import { Message } from 'primereact/message'
import { Password } from 'primereact/password'
import { apiFetch } from '../../lib/api.js'
import { useAuth } from '../../lib/auth.jsx'

export default function RegisterNatural() {
  const { session, signIn } = useAuth()
  const navigate = useNavigate()
  const [datos, setDatos] = useState({
    dni: '',
    nombres: '',
    apellidos: '',
    correo: '',
    password: '',
    telefono: '',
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
      const data = await apiFetch('/api/hub/auth/register/natural', {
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
          <h2>Crear cuenta de persona natural</h2>
          <p>Regístrate con tu DNI para usar los servicios del ecosistema.</p>
          {error && <Message severity="error" text={error} className="w-full" />}
          <label htmlFor="dni">DNI</label>
          <InputText id="dni" value={datos.dni} onChange={cambiar('dni')} maxLength={8} required />
          <label htmlFor="nombres">Nombres</label>
          <InputText id="nombres" value={datos.nombres} onChange={cambiar('nombres')} required />
          <label htmlFor="apellidos">Apellidos</label>
          <InputText id="apellidos" value={datos.apellidos} onChange={cambiar('apellidos')} required />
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
          <label htmlFor="telefono">Teléfono (opcional)</label>
          <InputText id="telefono" value={datos.telefono} onChange={cambiar('telefono')} />
          <Button type="submit" label="Registrarme" icon="pi pi-user-plus" loading={cargando} />
          <div className="auth-links">
            <Link to="/acceso">Ya tengo cuenta</Link>
            <Link to="/registro/legal">Registrar empresa (RUC)</Link>
          </div>
        </form>
      </div>
    </div>
  )
}

import { useEffect, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Calendar } from 'primereact/calendar'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { Message } from 'primereact/message'
import { Password } from 'primereact/password'
import { Tag } from 'primereact/tag'
import { apiFetch } from '../lib/api.js'
import { useAuth } from '../lib/auth.jsx'
import { useTema } from '../lib/tema.jsx'
import { useAnimaciones } from '../lib/animaciones.js'
import Chacana from '../components/Chacana.jsx'

const PESTANAS = [
  { key: 'datos', label: 'Datos', icono: 'pi-id-card' },
  { key: 'seguridad', label: 'Seguridad', icono: 'pi-lock' },
  { key: 'preferencias', label: 'Preferencias', icono: 'pi-sliders-h' },
]

const SEXOS = [
  { label: 'Masculino', value: 'M' },
  { label: 'Femenino', value: 'F' },
]

const ESTADOS_CIVILES = ['Soltero', 'Casado', 'Viudo', 'Divorciado', 'Conviviente']

const fecha = (valor) => (valor ? new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' }) : '—')
const fechaCorta = (valor) => (valor ? new Date(valor).toLocaleDateString('es-PE') : '—')
const mostrar = (valor) => (valor === null || valor === undefined || valor === '' ? '—' : valor)

const aIso = (date) => {
  if (!date) {
    return null
  }
  const copia = new Date(date.getTime() - date.getTimezoneOffset() * 60000)
  return copia.toISOString().slice(0, 10)
}

export default function Perfil() {
  const { session } = useAuth()
  const { tema, setTema } = useTema()
  const { animaciones, setAnimaciones } = useAnimaciones()
  const [params, setParams] = useSearchParams()
  const [perfil, setPerfil] = useState(null)
  const [sesiones, setSesiones] = useState([])
  const [modo, setModo] = useState('ver')
  const [datos, setDatos] = useState({})
  const [pass, setPass] = useState({ passwordActual: '', passwordNueva: '', passwordConfirmacion: '' })
  const [error, setError] = useState(null)
  const [ok, setOk] = useState(null)
  const [guardando, setGuardando] = useState(false)

  const pestana = params.get('tab') || 'datos'

  const cargar = async () => {
    try {
      const data = await apiFetch('/api/hub/profile', { token: session.token })
      setPerfil(data)
      setDatos({
        nombres: data.nombres || '',
        apellidoPaterno: data.apellidoPaterno || '',
        apellidoMaterno: data.apellidoMaterno || '',
        razonSocial: data.razonSocial || '',
        representante: data.representante || '',
        correoPersonal: data.correoPersonal || '',
        celular: data.celular || '',
        telefonoFijo: data.telefonoFijo || '',
        sexo: data.sexo || null,
        estadoCivil: data.estadoCivil || null,
        fechaNacimiento: data.fechaNacimiento ? new Date(`${data.fechaNacimiento}T00:00:00`) : null,
        direccion: data.direccion || '',
        distrito: data.distrito || '',
        provincia: data.provincia || '',
        departamento: data.departamento || '',
        referencia: data.referencia || '',
      })
      setSesiones(await apiFetch('/api/hub/profile/sessions', { token: session.token }))
    } catch (err) {
      setError(err.message)
    }
  }

  useEffect(() => {
    cargar()
  }, [session.token])

  const cambiar = (campo) => (e) => setDatos((prev) => ({ ...prev, [campo]: e.target?.value ?? e.value }))

  const guardar = async (evento) => {
    evento.preventDefault()
    setError(null)
    setOk(null)
    setGuardando(true)
    try {
      const actualizado = await apiFetch('/api/hub/profile', {
        metodo: 'PUT',
        cuerpo: { ...datos, fechaNacimiento: aIso(datos.fechaNacimiento) },
        token: session.token,
      })
      setPerfil(actualizado)
      setModo('ver')
      setOk('Perfil actualizado')
    } catch (err) {
      setError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const cambiarPassword = async (evento) => {
    evento.preventDefault()
    setError(null)
    setOk(null)
    if (pass.passwordNueva.trim().length < 8) {
      setError('La contraseña nueva debe tener al menos 8 caracteres')
      return
    }
    if (pass.passwordNueva !== pass.passwordConfirmacion) {
      setError('Las contraseñas nuevas no coinciden')
      return
    }
    setGuardando(true)
    try {
      await apiFetch('/api/hub/profile/password', {
        metodo: 'PUT',
        cuerpo: { passwordActual: pass.passwordActual, passwordNueva: pass.passwordNueva },
        token: session.token,
      })
      setPass({ passwordActual: '', passwordNueva: '', passwordConfirmacion: '' })
      setOk('Contraseña actualizada')
    } catch (err) {
      setError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const revocar = async (id) => {
    await apiFetch(`/api/hub/profile/sessions/${id}`, { metodo: 'DELETE', token: session.token })
    setSesiones(await apiFetch('/api/hub/profile/sessions', { token: session.token }))
  }

  const revocarOtras = async () => {
    await apiFetch('/api/hub/profile/sessions', { metodo: 'DELETE', token: session.token })
    setSesiones(await apiFetch('/api/hub/profile/sessions', { token: session.token }))
  }

  const esJuridica = perfil?.tipoDocumento === 'RUC'

  const Campo = ({ etiqueta, valor }) => (
    <div className="perfil-campo">
      <span className="perfil-campo-etiqueta">{etiqueta}</span>
      <span className="perfil-campo-valor">{mostrar(valor)}</span>
    </div>
  )

  return (
    <div className="perfil">
      <header className="perfil-cabecera">
        <Chacana className="perfil-chacana" color="#D49B35" />
        <span className="perfil-avatar">
          {(perfil?.nombre || session.usuario?.nombre || '?')
            .split(' ')
            .map((p) => p[0])
            .slice(0, 2)
            .join('')
            .toUpperCase()}
        </span>
        <div>
          <h1>{perfil?.nombre || session.usuario?.nombre}</h1>
          <p>
            {perfil?.correo} · {perfil?.roles?.join(', ')}
          </p>
        </div>
      </header>

      <div className="perfil-pestanas" role="tablist">
        {PESTANAS.map((item) => (
          <button
            key={item.key}
            type="button"
            role="tab"
            aria-selected={pestana === item.key}
            className={`perfil-pestana ${pestana === item.key ? 'activa' : ''}`}
            onClick={() => setParams({ tab: item.key })}
          >
            <i className={`pi ${item.icono}`} aria-hidden="true" /> {item.label}
          </button>
        ))}
      </div>

      {error && <Message severity="error" text={error} className="w-full mb-3" />}
      {ok && <Message severity="success" text={ok} className="w-full mb-3" />}

      {pestana === 'datos' && modo === 'ver' && (
        <div className="sayana-card perfil-tarjeta">
          <div className="perfil-tarjeta-cabecera">
            <h2>Datos de la cuenta</h2>
            <Button label="Editar perfil" icon="pi pi-pencil" onClick={() => setModo('editar')} />
          </div>
          <h3 className="perfil-grupo">Documento</h3>
          <div className="perfil-campos">
            <Campo etiqueta="Tipo de Documento" valor={perfil?.tipoDocumento} />
            <Campo etiqueta="Número de Documento" valor={perfil?.numeroDocumento} />
          </div>
          <h3 className="perfil-grupo">{esJuridica ? 'Empresa' : 'Datos personales'}</h3>
          <div className="perfil-campos">
            {esJuridica ? (
              <>
                <Campo etiqueta="Razón Social" valor={perfil?.razonSocial} />
                <Campo etiqueta="Representante Legal" valor={perfil?.representante} />
              </>
            ) : (
              <>
                <Campo etiqueta="Nombres" valor={perfil?.nombres} />
                <Campo etiqueta="Apellido Paterno" valor={perfil?.apellidoPaterno} />
                <Campo etiqueta="Apellido Materno" valor={perfil?.apellidoMaterno} />
                <Campo etiqueta="Sexo" valor={perfil?.sexo} />
                <Campo etiqueta="Estado Civil" valor={perfil?.estadoCivil} />
                <Campo etiqueta="Fecha de Nacimiento" valor={fechaCorta(perfil?.fechaNacimiento)} />
              </>
            )}
          </div>
          <h3 className="perfil-grupo">Contacto</h3>
          <div className="perfil-campos">
            <Campo etiqueta="Correo Institucional" valor={perfil?.correo} />
            <Campo etiqueta="Correo Personal" valor={perfil?.correoPersonal} />
            <Campo etiqueta="Celular" valor={perfil?.celular} />
            <Campo etiqueta="Teléfono Fijo" valor={perfil?.telefonoFijo} />
          </div>
          <h3 className="perfil-grupo">Ubicación</h3>
          <div className="perfil-campos">
            <Campo etiqueta="Dirección" valor={perfil?.direccion} />
            <Campo etiqueta="Distrito" valor={perfil?.distrito} />
            <Campo etiqueta="Provincia" valor={perfil?.provincia} />
            <Campo etiqueta="Departamento" valor={perfil?.departamento} />
            <Campo etiqueta="Referencia" valor={perfil?.referencia} />
          </div>
        </div>
      )}

      {pestana === 'datos' && modo === 'editar' && (
        <form className="sayana-card perfil-tarjeta" onSubmit={guardar}>
          <div className="perfil-tarjeta-cabecera">
            <h2>Editar perfil</h2>
          </div>
          <div className="perfil-grid">
            <label>Tipo de Documento</label>
            <InputText value={perfil?.tipoDocumento || ''} disabled readOnly />
            <label>Número de Documento</label>
            <InputText value={perfil?.numeroDocumento || ''} disabled readOnly />
            {esJuridica ? (
              <>
                <label htmlFor="razonSocial">Razón Social</label>
                <InputText id="razonSocial" value={datos.razonSocial} onChange={cambiar('razonSocial')} />
                <label htmlFor="representante">Representante Legal</label>
                <InputText id="representante" value={datos.representante} onChange={cambiar('representante')} />
              </>
            ) : (
              <>
                <label htmlFor="nombres">Nombres</label>
                <InputText id="nombres" value={datos.nombres} onChange={cambiar('nombres')} />
                <label htmlFor="apellidoPaterno">Apellido Paterno</label>
                <InputText id="apellidoPaterno" value={datos.apellidoPaterno} onChange={cambiar('apellidoPaterno')} />
                <label htmlFor="apellidoMaterno">Apellido Materno</label>
                <InputText id="apellidoMaterno" value={datos.apellidoMaterno} onChange={cambiar('apellidoMaterno')} />
                <label htmlFor="sexo">Sexo</label>
                <Dropdown inputId="sexo" value={datos.sexo} options={SEXOS} onChange={cambiar('sexo')} showClear />
                <label htmlFor="estadoCivil">Estado Civil</label>
                <Dropdown
                  inputId="estadoCivil"
                  value={datos.estadoCivil}
                  options={ESTADOS_CIVILES}
                  onChange={cambiar('estadoCivil')}
                  showClear
                />
                <label htmlFor="fechaNacimiento">Fecha de Nacimiento</label>
                <Calendar
                  inputId="fechaNacimiento"
                  value={datos.fechaNacimiento}
                  onChange={cambiar('fechaNacimiento')}
                  dateFormat="dd/mm/yy"
                  showIcon
                  readOnlyInput
                />
              </>
            )}
            <label>Correo Institucional</label>
            <InputText value={perfil?.correo || ''} disabled readOnly />
            <label htmlFor="correoPersonal">Correo Personal</label>
            <InputText id="correoPersonal" type="email" value={datos.correoPersonal} onChange={cambiar('correoPersonal')} />
            <label htmlFor="celular">Celular</label>
            <InputText id="celular" value={datos.celular} onChange={cambiar('celular')} />
            <label htmlFor="telefonoFijo">Teléfono Fijo</label>
            <InputText id="telefonoFijo" value={datos.telefonoFijo} onChange={cambiar('telefonoFijo')} />
            {!esJuridica && (
              <>
                <label htmlFor="direccion">Dirección</label>
                <InputText id="direccion" value={datos.direccion} onChange={cambiar('direccion')} />
                <label htmlFor="distrito">Distrito</label>
                <InputText id="distrito" value={datos.distrito} onChange={cambiar('distrito')} />
                <label htmlFor="provincia">Provincia</label>
                <InputText id="provincia" value={datos.provincia} onChange={cambiar('provincia')} />
                <label htmlFor="departamento">Departamento</label>
                <InputText id="departamento" value={datos.departamento} onChange={cambiar('departamento')} />
                <label htmlFor="referencia">Referencia</label>
                <InputText id="referencia" value={datos.referencia} onChange={cambiar('referencia')} />
              </>
            )}
          </div>
          <div className="flex gap-2">
            <Button type="submit" label="Guardar cambios" icon="pi pi-save" loading={guardando} />
            <Button type="button" label="Cancelar" text onClick={() => setModo('ver')} />
          </div>
        </form>
      )}

      {pestana === 'seguridad' && (
        <div className="perfil-columnas">
          <form className="sayana-card perfil-tarjeta" onSubmit={cambiarPassword}>
            <h2>Cambiar contraseña</h2>
            <div className="perfil-grid">
              <label htmlFor="passwordActual">Contraseña actual</label>
              <Password inputId="passwordActual" value={pass.passwordActual} onChange={(e) => setPass((p) => ({ ...p, passwordActual: e.target.value }))} feedback={false} toggleMask inputClassName="w-full" className="w-full" />
              <label htmlFor="passwordNueva">Contraseña nueva</label>
              <Password inputId="passwordNueva" value={pass.passwordNueva} onChange={(e) => setPass((p) => ({ ...p, passwordNueva: e.target.value }))} toggleMask inputClassName="w-full" className="w-full" />
              <label htmlFor="passwordConfirmacion">Confirmar contraseña nueva</label>
              <Password inputId="passwordConfirmacion" value={pass.passwordConfirmacion} onChange={(e) => setPass((p) => ({ ...p, passwordConfirmacion: e.target.value }))} feedback={false} toggleMask inputClassName="w-full" className="w-full" />
            </div>
            <Button type="submit" label="Actualizar contraseña" icon="pi pi-key" loading={guardando} />
          </form>

          <div className="sayana-card perfil-tarjeta">
            <div className="perfil-tarjeta-cabecera">
              <h2>Dispositivos y sesiones</h2>
              <Button label="Cerrar las demás" icon="pi pi-power-off" text onClick={revocarOtras} />
            </div>
            <ul className="perfil-sesiones">
              {sesiones.map((s) => (
                <li key={s.id} className={s.revocada ? 'revocada' : ''}>
                  <i className={`pi ${s.dispositivo === 'Móvil' ? 'pi-mobile' : s.dispositivo === 'Tablet' ? 'pi-tablet' : 'pi-desktop'}`} aria-hidden="true" />
                  <div>
                    <strong>
                      {s.navegador} · {s.sistemaOperativo}
                      {s.actual && <Tag value="Este dispositivo" severity="success" className="ml-2" />}
                      {s.revocada && <Tag value="Cerrada" severity="danger" className="ml-2" />}
                    </strong>
                    <span>
                      {s.dispositivo} · {s.ubicacion} · IP {mostrar(s.ip)} · Última actividad {fecha(s.ultimoUso)}
                    </span>
                  </div>
                  {!s.actual && !s.revocada && (
                    <Button label="Cerrar" size="small" text severity="danger" onClick={() => revocar(s.id)} />
                  )}
                </li>
              ))}
              {sesiones.length === 0 && <li className="perfil-vacio">Sin sesiones registradas</li>}
            </ul>
          </div>
        </div>
      )}

      {pestana === 'preferencias' && (
        <div className="sayana-card perfil-tarjeta">
          <h2>Preferencias</h2>
          <p className="perfil-ayuda">Elige cómo quieres ver el ecosistema.</p>
          <div className="perfil-temas">
            <button type="button" className={`perfil-tema ${tema === 'claro' ? 'activa' : ''}`} onClick={() => setTema('claro')}>
              <i className="pi pi-sun" aria-hidden="true" /> Claro (marfil)
            </button>
            <button type="button" className={`perfil-tema ${tema === 'oscuro' ? 'activa' : ''}`} onClick={() => setTema('oscuro')}>
              <i className="pi pi-moon" aria-hidden="true" /> Oscuro (carbón guinda)
            </button>
          </div>
          <hr style={{ border: 0, borderTop: '1px solid var(--surface-border)', width: '100%', margin: '0.75rem 0' }} />
          <p className="perfil-ayuda">Animaciones del ecosistema (transiciones entre aplicaciones).</p>
          <div className="perfil-temas">
            <button type="button" className={`perfil-tema ${animaciones ? 'activa' : ''}`} onClick={() => setAnimaciones(true)} data-testid="animaciones-activadas">
              <i className="pi pi-sparkles" aria-hidden="true" /> Activadas
            </button>
            <button type="button" className={`perfil-tema ${!animaciones ? 'activa' : ''}`} onClick={() => setAnimaciones(false)}>
              <i className="pi pi-minus-circle" aria-hidden="true" /> Reducidas
            </button>
          </div>
        </div>
      )}
    </div>
  )
}

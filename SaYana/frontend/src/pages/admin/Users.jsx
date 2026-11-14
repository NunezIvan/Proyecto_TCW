import { useCallback, useEffect, useMemo, useState } from 'react'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Dialog } from 'primereact/dialog'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { Message } from 'primereact/message'
import { Tag } from 'primereact/tag'
import { apiFetch } from '../../lib/api.js'
import { useAuth } from '../../lib/auth.jsx'
import { usePermisos } from '../../lib/permisos.js'

const ROLES = ['SOLICITANTE', 'TECNICO', 'SUPERVISOR', 'ADMINISTRADOR']
const ROLES_GLOBALES = [
  { label: 'Sin rol global', value: 'SIN_ROL' },
  { label: 'SOLICITANTE', value: 'SOLICITANTE' },
  { label: 'ADMINISTRADOR', value: 'ADMINISTRADOR' },
]
const PERFILES = ['ESTUDIANTE', 'DOCENTE', 'INVESTIGADOR', 'ADMINISTRATIVO']
const TIPOS_DOCUMENTO = ['DNI', 'RUC', 'CE', 'PAS']

const DATOS_INICIALES = {
  tipoDocumento: 'DNI',
  numeroDocumento: '',
  nombres: '',
  apellidos: '',
  correo: '',
  password: '',
  rol: 'SIN_ROL',
  perfil: 'ESTUDIANTE',
  facultadCodigo: '',
  ambitos: [],
}

export default function Users() {
  const { session } = useAuth()
  const { global, facultadesAdministradas } = usePermisos()
  const [usuarios, setUsuarios] = useState([])
  const [facultades, setFacultades] = useState([])
  const [error, setError] = useState(null)
  const [errorDialogo, setErrorDialogo] = useState(null)
  const [modo, setModo] = useState(null)
  const [datos, setDatos] = useState(DATOS_INICIALES)
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => {
    try {
      const [listaUsuarios, listaFacultades] = await Promise.all([
        apiFetch('/api/hub/admin/users', { token: session.token }),
        apiFetch('/api/hub/facultades', { token: session.token }),
      ])
      setUsuarios(listaUsuarios)
      setFacultades(listaFacultades)
    } catch (err) {
      setError(err.message)
    }
  }, [session.token])

  useEffect(() => {
    cargar()
  }, [cargar])

  const opcionesFacultad = useMemo(() => {
    const lista = global
      ? facultades
      : facultades.filter((facultad) => facultadesAdministradas.includes(facultad.codigo))
    return lista.map((facultad) => ({ label: `${facultad.codigo} · ${facultad.nombre}`, value: facultad.codigo }))
  }, [facultades, global, facultadesAdministradas])

  const rolesAmbito = useMemo(
    () => (global ? ROLES : ROLES.filter((rol) => rol !== 'ADMINISTRADOR')),
    [global],
  )

  const abrirAlta = () => {
    setDatos({
      ...DATOS_INICIALES,
      facultadCodigo: global ? '' : facultadesAdministradas[0] || '',
    })
    setErrorDialogo(null)
    setModo('alta')
  }

  const abrirEdicion = (usuario) => {
    setDatos({
      id: usuario.id,
      tipoDocumento: usuario.tipoDocumento,
      numeroDocumento: usuario.numeroDocumento,
      nombres: usuario.nombre,
      apellidos: '',
      razonSocial: usuario.nombre,
      representante: '',
      correo: usuario.correo,
      rol: usuario.roles?.[0] || 'SIN_ROL',
      perfil: usuario.perfil,
      facultadCodigo: usuario.facultadCodigo || '',
      ambitos: (usuario.ambitos || []).flatMap((ambito) =>
        ambito.roles.map((rol) => ({ facultadCodigo: ambito.facultadCodigo, rol })),
      ),
    })
    setErrorDialogo(null)
    setModo('edicion')
  }

  const cambiar = (campo) => (e) => {
    const valor = e.target ? e.target.value : e.value
    setDatos((prev) => ({ ...prev, [campo]: valor }))
  }

  const cambiarAmbito = (indice, campo, valor) => {
    setDatos((prev) => ({
      ...prev,
      ambitos: prev.ambitos.map((ambito, i) => (i === indice ? { ...ambito, [campo]: valor } : ambito)),
    }))
  }

  const agregarAmbito = () => {
    setDatos((prev) => ({
      ...prev,
      ambitos: [
        ...prev.ambitos,
        { facultadCodigo: opcionesFacultad[0]?.value || '', rol: 'SOLICITANTE' },
      ],
    }))
  }

  const quitarAmbito = (indice) => {
    setDatos((prev) => ({ ...prev, ambitos: prev.ambitos.filter((_, i) => i !== indice) }))
  }

  const guardar = async () => {
    setGuardando(true)
    setErrorDialogo(null)
    try {
      const cuerpo = {
        tipoDocumento: datos.tipoDocumento,
        numeroDocumento: datos.numeroDocumento,
        nombres: datos.nombres,
        apellidos: datos.apellidos,
        razonSocial: datos.razonSocial,
        representante: datos.representante,
        correo: datos.correo,
        password: datos.password,
        rol: datos.rol === 'SIN_ROL' ? '' : datos.rol,
        perfil: datos.perfil,
        facultadCodigo: datos.facultadCodigo,
        ambitos: datos.ambitos,
      }
      if (modo === 'alta') {
        await apiFetch('/api/hub/admin/users', { metodo: 'POST', cuerpo, token: session.token })
      } else {
        await apiFetch(`/api/hub/admin/users/${datos.id}`, { metodo: 'PUT', cuerpo, token: session.token })
      }
      setModo(null)
      await cargar()
    } catch (err) {
      setErrorDialogo(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const cambiarEstado = async (usuario) => {
    setError(null)
    try {
      await apiFetch(`/api/hub/admin/users/${usuario.id}/estado`, {
        metodo: 'PATCH',
        cuerpo: { activo: !usuario.activo },
        token: session.token,
      })
      await cargar()
    } catch (err) {
      setError(err.message)
    }
  }

  const esJuridica = datos.tipoDocumento === 'RUC'

  return (
    <div className="sayana-card">
      <div className="flex align-items-center justify-content-between gap-3 flex-wrap">
        <h1 style={{ fontSize: '1.5rem' }}>Usuarios y roles</h1>
        <Button label="Nuevo usuario" icon="pi pi-user-plus" onClick={abrirAlta} />
      </div>
      <p style={{ color: 'var(--text-color-secondary)' }}>
        {global
          ? 'Alta, edición y activación de usuarios del ecosistema.'
          : 'Usuarios de la facultad donde tienes el rol de administrador.'}
      </p>
      {error && <Message severity="error" text={error} className="w-full mb-3" />}
      <DataTable value={usuarios} dataKey="id" paginator rows={10} emptyMessage="Sin usuarios">
        <Column field="nombre" header="Nombre" />
        <Column field="correo" header="Correo" />
        <Column header="Documento" body={(u) => `${u.tipoDocumento} ${u.numeroDocumento}`} />
        <Column
          header="Adscripción"
          body={(u) => u.facultadCodigo || '—'}
        />
        <Column
          header="Roles / ámbitos"
          body={(u) => (
            <span className="flex gap-1 flex-wrap">
              {(u.roles || []).map((rol) => (
                <Tag key={`global-${rol}`} value={rol} severity="info" />
              ))}
              {(u.ambitos || []).map((ambito) => (
                <Tag
                  key={ambito.facultadCodigo}
                  value={`${ambito.roles.join('/')} · ${ambito.facultadCodigo}`}
                  severity="success"
                />
              ))}
            </span>
          )}
        />
        <Column field="perfil" header="Perfil" body={(u) => u.perfil || '—'} />
        <Column
          header="Estado"
          body={(u) => (
            <Tag value={u.activo ? 'ACTIVO' : 'INACTIVO'} severity={u.activo ? 'success' : 'danger'} />
          )}
        />
        <Column
          header="Acciones"
          body={(u) => (
            <span className="flex gap-1">
              <Button
                icon="pi pi-pencil"
                text
                aria-label={`Editar ${u.correo}`}
                onClick={() => abrirEdicion(u)}
              />
              <Button
                icon={u.activo ? 'pi pi-ban' : 'pi pi-check'}
                text
                severity={u.activo ? 'danger' : 'success'}
                aria-label={`${u.activo ? 'Desactivar' : 'Activar'} ${u.correo}`}
                onClick={() => cambiarEstado(u)}
              />
            </span>
          )}
        />
      </DataTable>

      <Dialog
        header={modo === 'alta' ? 'Nuevo usuario' : 'Editar usuario'}
        visible={modo !== null}
        style={{ width: '560px' }}
        contentStyle={{ maxHeight: '70vh', overflowY: 'auto' }}
        onHide={() => setModo(null)}
        footer={
          <div className="flex justify-content-end gap-2">
            <Button label="Cancelar" text onClick={() => setModo(null)} />
            <Button label="Guardar" icon="pi pi-save" loading={guardando} onClick={guardar} />
          </div>
        }
      >
        <div className="flex flex-column gap-2">
          {errorDialogo && <Message severity="error" text={errorDialogo} className="w-full" />}
          {modo === 'alta' && (
            <>
              <label htmlFor="tipoDocumento">Tipo de documento</label>
              <Dropdown
                inputId="tipoDocumento"
                value={datos.tipoDocumento}
                options={TIPOS_DOCUMENTO}
                onChange={cambiar('tipoDocumento')}
              />
              <label htmlFor="numeroDocumento">Número de documento</label>
              <InputText id="numeroDocumento" value={datos.numeroDocumento} onChange={cambiar('numeroDocumento')} />
            </>
          )}
          {esJuridica ? (
            <>
              <label htmlFor="razonSocial">Razón social</label>
              <InputText id="razonSocial" value={datos.razonSocial || ''} onChange={cambiar('razonSocial')} />
              <label htmlFor="representante">Representante legal</label>
              <InputText id="representante" value={datos.representante || ''} onChange={cambiar('representante')} />
            </>
          ) : (
            <>
              <label htmlFor="nombres">Nombres</label>
              <InputText id="nombres" value={datos.nombres} onChange={cambiar('nombres')} />
              <label htmlFor="apellidos">Apellidos</label>
              <InputText id="apellidos" value={datos.apellidos} onChange={cambiar('apellidos')} />
            </>
          )}
          <label htmlFor="correo">Correo</label>
          <InputText id="correo" value={datos.correo} onChange={cambiar('correo')} />
          {modo === 'alta' && (
            <>
              <label htmlFor="password">Contraseña</label>
              <InputText id="password" value={datos.password} onChange={cambiar('password')} />
            </>
          )}
          <label htmlFor="facultadCodigo">Facultad de adscripción</label>
          <Dropdown
            inputId="facultadCodigo"
            value={datos.facultadCodigo}
            options={opcionesFacultad}
            filter
            showClear={global}
            disabled={!global}
            placeholder="Sin facultad"
            onChange={cambiar('facultadCodigo')}
          />
          {global && (
            <>
              <label htmlFor="rol">Rol global</label>
              <Dropdown
                inputId="rol"
                value={datos.rol}
                options={ROLES_GLOBALES}
                placeholder="Sin rol global"
                onChange={cambiar('rol')}
              />
            </>
          )}
          <label htmlFor="perfil">Perfil institucional</label>
          <Dropdown
            inputId="perfil"
            value={datos.perfil}
            options={PERFILES}
            showClear
            onChange={cambiar('perfil')}
          />
          <label>Ámbitos por facultad</label>
          <p className="m-0" style={{ fontSize: '0.78rem', color: 'var(--text-color-secondary)' }}>
            Rol que ejerce el usuario en cada facultad (puede ser distinta de su adscripción).
          </p>
          {datos.ambitos.map((ambito, indice) => (
            <div className="flex gap-2 align-items-center flex-wrap" key={`${ambito.facultadCodigo}-${indice}`}>
              <Dropdown
                value={ambito.facultadCodigo}
                options={opcionesFacultad}
                filter
                placeholder="Facultad"
                disabled={!global && opcionesFacultad.length <= 1}
                onChange={(e) => cambiarAmbito(indice, 'facultadCodigo', e.value)}
                style={{ flex: '1 1 180px', minWidth: 0 }}
              />
              <Dropdown
                value={ambito.rol}
                options={rolesAmbito}
                onChange={(e) => cambiarAmbito(indice, 'rol', e.value)}
                style={{ width: '150px' }}
              />
              <Button
                icon="pi pi-times"
                text
                rounded
                severity="danger"
                aria-label="Quitar ámbito"
                onClick={() => quitarAmbito(indice)}
              />
            </div>
          ))}
          <div>
            <Button label="Agregar ámbito" icon="pi pi-plus" text onClick={agregarAmbito} />
          </div>
        </div>
      </Dialog>
    </div>
  )
}

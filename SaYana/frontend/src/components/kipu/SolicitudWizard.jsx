import { useEffect, useState } from 'react'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { InputText } from 'primereact/inputtext'
import { Message } from 'primereact/message'
import { useAuth } from '../../lib/auth.jsx'
import { kipuApi } from '../../lib/kipu.js'

const PASOS = ['Datos del remitente', 'Requisitos', 'Resumen']

export default function SolicitudWizard({ tramite, visible, onHide, onCreado }) {
  const { session } = useAuth()
  const [paso, setPaso] = useState(0)
  const [perfil, setPerfil] = useState(null)
  const [celular, setCelular] = useState('')
  const [correo, setCorreo] = useState(session.usuario?.correo || '')
  const [archivos, setArchivos] = useState({})
  const [error, setError] = useState(null)
  const [enviando, setEnviando] = useState(false)

  useEffect(() => {
    if (!visible) {
      return
    }
    setPaso(0)
    setArchivos({})
    setError(null)
    kipuApi
      .perfil(session.token)
      .then((data) => {
        setPerfil(data)
        setCelular(data.celular || '')
        setCorreo(data.correo || '')
      })
      .catch(() => {})
  }, [visible, session.token])

  const elegirArchivo = (requisitoId, archivo) =>
    setArchivos((prev) => ({ ...prev, [requisitoId]: archivo || null }))

  const enviar = async () => {
    setEnviando(true)
    setError(null)
    try {
      const solicitud = await kipuApi.crearSolicitud(session.token, {
        tramiteId: tramite.id,
        celular,
        correo,
      })
      for (const [requisitoId, archivo] of Object.entries(archivos)) {
        const destino = solicitud.requisitos?.find(
          (item) => item.requisitoId === Number(requisitoId),
        )
        if (archivo && destino) {
          await kipuApi.subirRequisito(session.token, solicitud.id, destino.id, archivo)
        }
      }
      onCreado?.(solicitud)
    } catch (err) {
      setError(err.message)
    } finally {
      setEnviando(false)
    }
  }

  const datos = perfil
    ? {
        documento: `${perfil.tipoDocumento} ${perfil.numeroDocumento}`,
        nombre: perfil.nombre,
        facultad: session.usuario?.facultad || '—',
      }
    : {
        documento: '—',
        nombre: session.usuario?.nombre || '—',
        facultad: session.usuario?.facultad || '—',
      }
  const adjuntos = Object.values(archivos).filter(Boolean).length

  return (
    <Dialog
      blockScroll
      header={`Solicitud: ${tramite.nombre}`}
      visible={visible}
      style={{ width: '640px' }}
      contentStyle={{ maxHeight: '70vh', overflowY: 'auto' }}
      onHide={onHide}
      data-testid="kipu-wizard"
      footer={
        <div className="flex justify-content-between align-items-center gap-2">
          <span className="kipu-wizard-paso">
            Paso {paso + 1} de {PASOS.length}
          </span>
          <div className="flex gap-2">
            <Button label="Cancelar" text onClick={onHide} disabled={enviando} />
            {paso > 0 && (
              <Button
                label="Anterior"
                icon="pi pi-arrow-left"
                outlined
                onClick={() => setPaso((valor) => valor - 1)}
                disabled={enviando}
              />
            )}
            {paso < PASOS.length - 1 ? (
              <Button
                label="Siguiente"
                icon="pi pi-arrow-right"
                iconPos="right"
                onClick={() => setPaso((valor) => valor + 1)}
                disabled={paso === 0 && !correo.trim()}
                data-testid="kipu-wizard-siguiente"
              />
            ) : (
              <Button
                label="Enviar solicitud"
                icon="pi pi-send"
                loading={enviando}
                onClick={enviar}
                data-testid="kipu-wizard-enviar"
              />
            )}
          </div>
        </div>
      }
    >
      <div className="kipu-wizard-pasos">
        {PASOS.map((nombre, indice) => (
          <div
            key={nombre}
            className={`kipu-wizard-paso-item ${indice === paso ? 'activo' : ''} ${
              indice < paso ? 'hecho' : ''
            }`}
          >
            <span className="kipu-wizard-numero">
              {indice < paso ? <i className="pi pi-check" aria-hidden="true" /> : indice + 1}
            </span>
            <span>{nombre}</span>
          </div>
        ))}
      </div>

      {error && <Message severity="error" text={error} className="w-full mb-3" />}

      {paso === 0 && (
        <div className="kipu-wizard-grid">
          <div>
            <span className="kipu-label">Documento</span>
            <strong>{datos.documento}</strong>
          </div>
          <div>
            <span className="kipu-label">Nombre completo</span>
            <strong>{datos.nombre}</strong>
          </div>
          <div className="kipu-wizard-full">
            <span className="kipu-label">Facultad / dependencia del remitente</span>
            <strong>{datos.facultad}</strong>
          </div>
          <div>
            <span className="kipu-label">Celular (*)</span>
            <InputText
              value={celular}
              onChange={(e) => setCelular(e.target.value)}
              placeholder="999 999 999"
              className="w-full"
            />
          </div>
          <div>
            <span className="kipu-label">Correo electrónico (*)</span>
            <InputText
              value={correo}
              onChange={(e) => setCorreo(e.target.value)}
              placeholder="correo@unmsm.edu.pe"
              className="w-full"
            />
          </div>
        </div>
      )}

      {paso === 1 && (
        <div className="kipu-wizard-requisitos">
          <p className="m-0" style={{ color: 'var(--text-color-secondary)', fontSize: '0.85rem' }}>
            Adjunta un archivo (PDF, JPG o PNG, máx. 2 MB) por requisito. Puedes completarlos luego desde la
            solicitud.
          </p>
          {tramite.requisitos.map((requisito) => (
            <div className="kipu-wizard-requisito" key={requisito.id}>
              <div>
                <strong>{requisito.nombre}</strong>
                {requisito.descripcion && <span>{requisito.descripcion}</span>}
              </div>
              <input
                type="file"
                accept=".pdf,.jpg,.jpeg,.png"
                className="kipu-archivo"
                data-testid={`kipu-archivo-${requisito.id}`}
                onChange={(e) => elegirArchivo(requisito.id, e.target.files?.[0])}
              />
            </div>
          ))}
        </div>
      )}

      {paso === 2 && (
        <div className="kipu-wizard-resumen">
          <div className="kipu-wizard-grid">
            <div>
              <span className="kipu-label">Trámite</span>
              <strong>{tramite.nombre}</strong>
            </div>
            <div>
              <span className="kipu-label">Facultad / dependencia</span>
              <strong>{tramite.facultadNombre}</strong>
            </div>
            <div>
              <span className="kipu-label">Documentos adjuntos</span>
              <strong>
                {adjuntos} de {tramite.requisitos.length}
              </strong>
            </div>
          </div>
          {tramite.requierePago && (
            <Message
              severity="info"
              className="w-full mt-3"
              text="Realiza el pago del trámite en Katu antes de continuar si el trámite lo requiere."
            />
          )}
        </div>
      )}
    </Dialog>
  )
}

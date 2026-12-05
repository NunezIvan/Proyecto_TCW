import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { InputTextarea } from 'primereact/inputtextarea'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import { useAuth } from '../../lib/auth.jsx'
import { ESTADOS_KIPU, descargarBlob, fechaDia, kipuApi } from '../../lib/kipu.js'
import Resenas from '../../components/Resenas.jsx'
import { puedeReseñar } from '../../lib/resenas.js'

const fecha = (valor) =>
  new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' })

const REVISIONES = [
  { label: 'Aprobar', value: 'APROBADO' },
  { label: 'Observar', value: 'OBSERVADO' },
  { label: 'Rechazar', value: 'RECHAZADO' },
]

const ESTADOS_REQUISITO = {
  PENDIENTE: { label: 'Pendiente', severity: 'secondary' },
  VISTO: { label: 'Visto', severity: 'success' },
  OBSERVADO: { label: 'Observado', severity: 'warning' },
}

export default function SolicitudDetalle() {
  const { id } = useParams()
  const { session } = useAuth()
  const navigate = useNavigate()
  const [solicitud, setSolicitud] = useState(null)
  const [error, setError] = useState(null)
  const [accionError, setAccionError] = useState(null)
  const [revision, setRevision] = useState(null)
  const [preview, setPreview] = useState(null)
  const [observando, setObservando] = useState(null)
  const [observacionDoc, setObservacionDoc] = useState('')
  const [guardando, setGuardando] = useState(false)
  const [derivando, setDerivando] = useState(false)
  const [devolviendo, setDevolviendo] = useState(false)
  const [notaDialogo, setNotaDialogo] = useState(false)
  const [notaTexto, setNotaTexto] = useState('')
  const [notaDerivar, setNotaDerivar] = useState('')
  const [notaDevolver, setNotaDevolver] = useState('')
  const [asignando, setAsignando] = useState(false)
  const [personalUnidad, setPersonalUnidad] = useState([])
  const [asignadoId, setAsignadoId] = useState(null)
  const [versionesDe, setVersionesDe] = useState(null)
  const [resultadoNombre, setResultadoNombre] = useState('')
  const [resultadoDescripcion, setResultadoDescripcion] = useState('')
  const [subiendoResultado, setSubiendoResultado] = useState(false)

  const cargar = useCallback(async () => {
    setError(null)
    setAccionError(null)
    try {
      setSolicitud(await kipuApi.solicitud(session.token, id))
    } catch (err) {
      setError(err.message)
    }
  }, [session.token, id])

  useEffect(() => {
    cargar()
  }, [cargar])

  useEffect(() => {
    return () => {
      if (preview?.url) {
        URL.revokeObjectURL(preview.url)
      }
    }
  }, [preview])

  const vistos = solicitud?.requisitos?.filter((r) => r.estado === 'VISTO').length || 0
  const observados = solicitud?.requisitos?.filter((r) => r.estado === 'OBSERVADO').length || 0
  const pendientes = solicitud?.requisitos?.filter((r) => r.estado === 'PENDIENTE').length || 0
  const total = solicitud?.requisitos?.length || 0
  const todosVistos = total > 0 && vistos === total
  const puedeVerObservacion = solicitud?.puedeRevisar || solicitud?.estado === 'OBSERVADO'

  const resumenObservaciones = useMemo(
    () =>
      (solicitud?.requisitos || [])
        .filter((r) => r.estado === 'OBSERVADO')
        .map((r) => `${r.nombre}${r.observacion ? ` (${r.observacion})` : ''}`)
        .join('; '),
    [solicitud],
  )

  const subir = async (requisitoId, archivo) => {
    if (!archivo) {
      return
    }
    setAccionError(null)
    try {
      await kipuApi.subirRequisito(session.token, id, requisitoId, archivo)
      await cargar()
    } catch (err) {
      setAccionError(err.message)
    }
  }

  const descargar = async (requisito) => {
    try {
      const blob = await kipuApi.descargar(
        session.token,
        `/api/kipu/solicitudes/${id}/requisitos/${requisito.id}/archivo`,
      )
      descargarBlob(blob, requisito.archivoNombre)
    } catch (err) {
      setAccionError(err.message)
    }
  }

  const previsualizar = async (requisito) => {
    setAccionError(null)
    try {
      const blob = await kipuApi.descargar(
        session.token,
        `/api/kipu/solicitudes/${id}/requisitos/${requisito.id}/archivo`,
      )
      const nombre = (requisito.archivoNombre || '').toLowerCase()
      const tipo = nombre.endsWith('.pdf')
        ? 'application/pdf'
        : nombre.endsWith('.png')
          ? 'image/png'
          : 'image/jpeg'
      setPreview({
        requisito,
        tipo,
        nombre: requisito.archivoNombre || 'Documento',
        url: URL.createObjectURL(new Blob([blob], { type: tipo })),
      })
    } catch (err) {
      setAccionError(err.message)
    }
  }

  const revisarDocumento = async (requisito, estado, observacion) => {
    setGuardando(true)
    setAccionError(null)
    try {
      await kipuApi.revisarRequisito(session.token, id, requisito.id, { estado, observacion })
      await cargar()
      return true
    } catch (err) {
      setAccionError(err.message)
      return false
    } finally {
      setGuardando(false)
    }
  }

  const abrirObservacion = (requisito) => {
    setObservando(requisito)
    setObservacionDoc(requisito.observacion || '')
    setAccionError(null)
  }

  const guardarObservacion = async () => {
    if (!observacionDoc.trim()) {
      setAccionError('Escribe la observación del documento')
      return
    }
    if (await revisarDocumento(observando, 'OBSERVADO', observacionDoc.trim())) {
      setObservando(null)
      setObservacionDoc('')
    }
  }

  const pagar = async () => {
    setGuardando(true)
    setAccionError(null)
    try {
      const pago = await kipuApi.crearPago(session.token, id)
      navigate(`/katu/ticket/${pago.ordenCodigo}?volver=kipu&solicitud=${id}`)
    } catch (err) {
      setAccionError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const descargarVersion = async (requisito, version) => {
    try {
      const blob = await kipuApi.descargar(session.token, version.url)
      descargarBlob(blob, version.archivoNombre)
    } catch (err) {
      setAccionError(err.message)
    }
  }

  const descargarDocumento = async (documento) => {
    try {
      const blob = await kipuApi.descargar(session.token, documento.url)
      descargarBlob(blob, documento.archivoNombre)
    } catch (err) {
      setAccionError(err.message)
    }
  }

  const subirResultado = async (evento) => {
    const archivo = evento.target.files?.[0]
    evento.target.value = ''
    if (!archivo) {
      return
    }
    setSubiendoResultado(true)
    setAccionError(null)
    try {
      const actualizada = await kipuApi.subirDocumentoResultado(
        session.token,
        id,
        archivo,
        resultadoNombre,
        resultadoDescripcion,
      )
      setSolicitud(actualizada)
      setResultadoNombre('')
      setResultadoDescripcion('')
    } catch (err) {
      setAccionError(err.message)
    } finally {
      setSubiendoResultado(false)
    }
  }

  const eliminarResultado = async (documento) => {
    setSubiendoResultado(true)
    setAccionError(null)
    try {
      setSolicitud(await kipuApi.eliminarDocumentoResultado(session.token, id, documento.id))
    } catch (err) {
      setAccionError(err.message)
    } finally {
      setSubiendoResultado(false)
    }
  }

  const descargarResultado = async (documento) => {
    try {
      const blob = await kipuApi.descargar(session.token, documento.url)
      descargarBlob(blob, documento.archivoNombre)
    } catch (err) {
      setAccionError(err.message)
    }
  }

  const tomar = async () => {
    setGuardando(true)
    setAccionError(null)
    try {
      await kipuApi.tomar(session.token, id)
      await cargar()
    } catch (err) {
      setAccionError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const derivar = async () => {
    setGuardando(true)
    setAccionError(null)
    try {
      await kipuApi.derivar(session.token, id, solicitud.expediente.siguienteDependenciaId, notaDerivar)
      setDerivando(false)
      setNotaDerivar('')
      await cargar()
    } catch (err) {
      setAccionError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const devolver = async () => {
    if (!notaDevolver.trim()) {
      setAccionError('Indica el motivo de la devolución')
      return
    }
    setGuardando(true)
    setAccionError(null)
    try {
      await kipuApi.devolver(session.token, id, notaDevolver.trim())
      setDevolviendo(false)
      setNotaDevolver('')
      await cargar()
    } catch (err) {
      setAccionError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const abrirAsignacion = async () => {
    setAsignando(true)
    setAccionError(null)
    try {
      const lista = await kipuApi.adminPersonal(session.token, solicitud.expediente.dependenciaActualId)
      setPersonalUnidad(lista.filter((persona) => persona.asignado))
    } catch (err) {
      setAccionError(err.message)
    }
  }

  const asignarExpediente = async () => {
    if (!asignadoId) {
      setAccionError('Selecciona un responsable')
      return
    }
    setGuardando(true)
    setAccionError(null)
    try {
      await kipuApi.asignar(session.token, id, asignadoId)
      setAsignando(false)
      setAsignadoId(null)
      await cargar()
    } catch (err) {
      setAccionError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const guardarNota = async () => {
    if (!notaTexto.trim()) {
      setAccionError('Escribe la nota interna')
      return
    }
    setGuardando(true)
    setAccionError(null)
    try {
      await kipuApi.agregarNota(session.token, id, notaTexto.trim())
      setNotaDialogo(false)
      setNotaTexto('')
      await cargar()
    } catch (err) {
      setAccionError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const corregir = async () => {
    setGuardando(true)
    setAccionError(null)
    try {
      await kipuApi.corregir(session.token, id, {})
      await cargar()
    } catch (err) {
      setAccionError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  const abrirRevision = () => {
    const inicial = observados > 0 ? 'OBSERVADO' : todosVistos ? 'APROBADO' : null
    setRevision({
      estado: inicial,
      observacion: observados > 0 ? `Documentos observados: ${resumenObservaciones}` : '',
    })
    setAccionError(null)
  }

  const enviarRevision = async () => {
    if (!revision?.estado) {
      setAccionError('Selecciona un resultado')
      return
    }
    if (
      (revision.estado === 'OBSERVADO' || revision.estado === 'RECHAZADO') &&
      !(revision.observacion || '').trim()
    ) {
      setAccionError(
        revision.estado === 'OBSERVADO'
          ? 'Escribe la observación (por ejemplo, que no se adjuntó ningún documento)'
          : 'Indica el motivo del rechazo',
      )
      return
    }
    setGuardando(true)
    setAccionError(null)
    try {
      await kipuApi.revisar(session.token, id, revision)
      setRevision(null)
      await cargar()
    } catch (err) {
      setAccionError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  if (error) {
    return (
      <div className="kipu">
        <Message severity="error" text={error} className="w-full" />
      </div>
    )
  }
  if (!solicitud) {
    return (
      <div className="kipu flex justify-content-center py-6">
        <ProgressSpinner style={{ width: '42px', height: '42px' }} />
      </div>
    )
  }

  const estado = ESTADOS_KIPU[solicitud.estado] || { label: solicitud.estado, severity: 'info' }
  const esDeMiUnidad = (requisito) =>
    !requisito.dependenciaId || requisito.dependenciaId === solicitud.expediente?.dependenciaActualId
  const faltaResultado =
    solicitud.requiereDocumentoResultado && (solicitud.documentosResultado?.length || 0) === 0
  const opcionesRevision = REVISIONES.map((opcion) => ({
    ...opcion,
    disabled:
      opcion.value === 'APROBADO' &&
      (!todosVistos || faltaResultado || (solicitud.requierePago && solicitud.pagoEstado !== 'PAGADO')),
  }))

  return (
    <div className="kipu kipu-solicitud-pagina">
      <Link to={solicitud.puedeRevisar ? '/kipu/bandeja' : '/kipu/mis-tramites'} className="kipu-volver">
        <i className="pi pi-arrow-left" aria-hidden="true" /> Volver
      </Link>

      <div className="kipu-solicitud">
        <section className="sayana-card kipu-solicitud-main">
          <div className="kipu-detalle-cabecera">
            <div>
              <span className="kipu-eyebrow">Detalle de solicitud</span>
              <h1>{solicitud.codigo}</h1>
              <p className="m-0" style={{ color: 'var(--text-color-secondary)' }}>
                {solicitud.asunto}
              </p>
            </div>
            <Tag value={estado.label} severity={estado.severity} />
          </div>

          {solicitud.estado === 'OBSERVADO' && solicitud.observacion && (
            <Message severity="warn" className="w-full" text={`Observación: ${solicitud.observacion}`} />
          )}
          {accionError && <Message severity="error" text={accionError} className="w-full" />}

          {solicitud.requierePago && (
            <div
              className={`kipu-pago-estado ${
                solicitud.pagoEstado === 'PAGADO' || solicitud.pagoEstado === 'USADO'
                  ? 'pagado'
                  : solicitud.pagoEstado === 'REEMBOLSO_PENDIENTE' ||
                      solicitud.pagoEstado === 'REEMBOLSADO'
                    ? 'reembolso'
                    : 'pendiente'
              }`}
            >
              <i className="pi pi-wallet" aria-hidden="true" />
              <div>
                <strong>Tasa del trámite</strong>
                <span>
                  {solicitud.pagoEstado === 'PAGADO' &&
                    `Pago confirmado. Válido hasta ${fecha(solicitud.pagoVigenteHasta)}.`}
                  {solicitud.pagoEstado === 'USADO' &&
                    `Pago aplicado al trámite el ${fecha(solicitud.pagoUsadoEn)}.`}
                  {solicitud.pagoEstado === 'REEMBOLSO_PENDIENTE' &&
                    'La solicitud fue rechazada; el reembolso de la tasa está pendiente.'}
                  {solicitud.pagoEstado === 'REEMBOLSADO' &&
                    `Reembolso registrado el ${fecha(solicitud.pagoReembolsadoEn)}.`}
                  {(solicitud.pagoEstado === 'PENDIENTE' || solicitud.pagoEstado === 'VENCIDO') &&
                    'Pendiente de pago del solicitante en Katu.'}
                </span>
              </div>
              {solicitud.pagoEstado === 'PAGADO' && <Tag value="Pagado" severity="success" />}
              {solicitud.pagoEstado === 'USADO' && <Tag value="Usado" severity="success" />}
              {solicitud.pagoEstado === 'REEMBOLSO_PENDIENTE' && (
                <Tag value="Reembolso pendiente" severity="warning" />
              )}
              {solicitud.pagoEstado === 'REEMBOLSADO' && (
                <Tag value="Reembolsado" severity="info" />
              )}
              {(solicitud.pagoEstado === 'PENDIENTE' || solicitud.pagoEstado === 'VENCIDO') && (
                <Tag value="Pago pendiente" severity="warning" />
              )}
              {solicitud.puedePagar && (
                <Button
                  label="Pagar en Katu"
                  icon="pi pi-credit-card"
                  size="small"
                  loading={guardando}
                  onClick={pagar}
                  data-testid="kipu-pagar"
                />
              )}
              {solicitud.ordenCodigo && (
                <span className="kipu-ticket-accion">
                  <Button
                    icon="pi pi-ticket"
                    rounded
                    text
                    aria-label="Ver ticket"
                    onClick={() => navigate(`/katu/ticket/${solicitud.ordenCodigo}`)}
                    data-testid="kipu-ver-ticket"
                  />
                  <span>
                    Ticket 24 h
                    {solicitud.ordenExpiraEn ? ` · vence ${fecha(solicitud.ordenExpiraEn)}` : ''}
                  </span>
                </span>
              )}
              {solicitud.comprobanteId && (
                <Button
                  label="Ver comprobante"
                  icon="pi pi-receipt"
                  size="small"
                  text
                  onClick={() => navigate(`/katu/comprobante/${solicitud.comprobanteId}`)}
                  data-testid="kipu-ver-comprobante"
                />
              )}
            </div>
          )}

          {solicitud.documentos?.length > 0 && (
            <div className="kipu-documento-emitido" data-testid="kipu-documento-emitido">
              <i className="pi pi-file-pdf" aria-hidden="true" />
              <div>
                <strong>{solicitud.documentos[0].nombre}</strong>
                <span>
                  Código de verificación: {solicitud.documentos[0].codigoVerificacion}
                </span>
              </div>
              <Button
                label="Descargar"
                icon="pi pi-download"
                size="small"
                outlined
                onClick={() => descargarDocumento(solicitud.documentos[0])}
                data-testid="kipu-descargar-documento"
              />
            </div>
          )}

          {(solicitud.requiereDocumentoResultado || solicitud.documentosResultado?.length > 0) && (
            <div className="kipu-documento-emitido kipu-documentos-resultado" data-testid="kipu-documentos-resultado">
              <i className="pi pi-paperclip" aria-hidden="true" />
              <div className="w-full">
                <strong>{solicitud.nombreDocumentoResultado || 'Documentos resultantes'}</strong>
                <span>
                  {solicitud.requiereDocumentoResultado
                    ? 'Este trámite requiere adjuntar el documento resultante antes de aprobar.'
                    : 'Documentos adicionales del trámite.'}
                </span>
                {solicitud.documentosResultado?.length > 0 && (
                  <ul className="kipu-resultados-lista">
                    {solicitud.documentosResultado.map((documento) => (
                      <li key={documento.id}>
                        <div>
                          <strong>{documento.nombre}</strong>
                          <span>
                            {documento.descripcion || documento.archivoNombre}
                            {documento.subidoPorNombre ? ` · ${documento.subidoPorNombre}` : ''}
                          </span>
                        </div>
                        <span className="flex gap-1">
                          <Button
                            icon="pi pi-download"
                            rounded
                            text
                            aria-label={`Descargar ${documento.nombre}`}
                            onClick={() => descargarResultado(documento)}
                          />
                          {solicitud.puedeSubirDocumentoResultado && (
                            <Button
                              icon="pi pi-trash"
                              rounded
                              text
                              severity="danger"
                              aria-label={`Eliminar ${documento.nombre}`}
                              onClick={() => eliminarResultado(documento)}
                              disabled={subiendoResultado}
                            />
                          )}
                        </span>
                      </li>
                    ))}
                  </ul>
                )}
                {solicitud.puedeSubirDocumentoResultado && (
                  <div className="kipu-resultado-form">
                    <InputText
                      value={resultadoNombre}
                      onChange={(e) => setResultadoNombre(e.target.value)}
                      placeholder={solicitud.nombreDocumentoResultado || 'Nombre del documento'}
                      aria-label="Nombre del documento resultante"
                    />
                    <InputTextarea
                      value={resultadoDescripcion}
                      onChange={(e) => setResultadoDescripcion(e.target.value)}
                      placeholder="Descripción opcional"
                      rows={2}
                      aria-label="Descripción del documento resultante"
                    />
                    <label className="kipu-resultado-upload">
                      <i className="pi pi-upload" aria-hidden="true" />
                      {subiendoResultado ? 'Subiendo…' : 'Adjuntar PDF/JPG/PNG · máx. 2 MB'}
                      <input
                        type="file"
                        accept=".pdf,.jpg,.jpeg,.png"
                        onChange={subirResultado}
                        disabled={subiendoResultado}
                        data-testid="kipu-subir-documento-resultado"
                      />
                    </label>
                  </div>
                )}
              </div>
            </div>
          )}

          {puedeReseñar('SOLICITUD', solicitud.estado) && (
            <Resenas
              modulo="KIPU"
              tipo="SOLICITUD"
              referenciaId={solicitud.id}
              puedeEscribir={solicitud.propia}
            />
          )}

          <div className="kipu-revision-cabecera">
            <h3>Especificación de requisitos</h3>
            {(solicitud.puedeRevisar || vistos > 0 || observados > 0) && (
              <div className="kipu-revision-resumen" data-testid="kipu-revision-resumen">
                <span className="ok">{vistos} vistos</span>
                <span className="warn">{observados} observados</span>
                <span>{pendientes} pendientes</span>
              </div>
            )}
          </div>

          <div className="kipu-requisitos-tabla">
            {solicitud.requisitos.map((requisito) => (
              <div
                className={`kipu-requisito-fila estado-${requisito.estado.toLowerCase()}`}
                key={requisito.id}
              >
                <div className="kipu-requisito-info">
                  <strong>{requisito.nombre}</strong>
                  {requisito.dependenciaNombre && (
                    <span className="kipu-requisito-unidad">{requisito.dependenciaNombre}</span>
                  )}
                  {puedeVerObservacion && requisito.observacion && (
                    <span>Observación: {requisito.observacion}</span>
                  )}
                  {requisito.versiones?.length > 0 && (
                    <Button
                      label={`Historial (${requisito.versiones.length})`}
                      icon="pi pi-history"
                      size="small"
                      text
                      onClick={() => setVersionesDe(requisito)}
                      data-testid={`kipu-versiones-${requisito.id}`}
                    />
                  )}
                  {requisito.revisadoPorNombre && requisito.revisadoEn && (
                    <span className="kipu-requisito-revisor">
                      Revisado por {requisito.revisadoPorNombre} · {fecha(requisito.revisadoEn)}
                    </span>
                  )}
                </div>
                <Tag
                  value={ESTADOS_REQUISITO[requisito.estado]?.label || requisito.estado}
                  severity={ESTADOS_REQUISITO[requisito.estado]?.severity || 'secondary'}
                />
                <div className="kipu-requisito-acciones">
                  {requisito.tieneArchivo && (
                    <Button
                      icon="pi pi-eye"
                      label="Ver"
                      size="small"
                      text
                      onClick={() => previsualizar(requisito)}
                      aria-label={`Ver ${requisito.nombre}`}
                      data-testid={`kipu-ver-${requisito.id}`}
                    />
                  )}
                  {solicitud.puedeRevisar && esDeMiUnidad(requisito) && (
                    <>
                      {requisito.estado !== 'VISTO' && (
                        <Button
                          label="Visto"
                          icon="pi pi-check"
                          size="small"
                          outlined
                          loading={guardando}
                          disabled={!requisito.tieneArchivo}
                          title={!requisito.tieneArchivo ? 'Sin archivo adjunto: no se puede marcar visto' : undefined}
                          onClick={() => revisarDocumento(requisito, 'VISTO')}
                          data-testid={`kipu-visto-${requisito.id}`}
                        />
                      )}
                      {requisito.estado !== 'OBSERVADO' && (
                        <Button
                          label="Observar"
                          icon="pi pi-exclamation-circle"
                          size="small"
                          text
                          severity="warning"
                          onClick={() => abrirObservacion(requisito)}
                          data-testid={`kipu-observar-${requisito.id}`}
                        />
                      )}
                    </>
                  )}
                  {requisito.tieneArchivo && (
                    <Button
                      icon="pi pi-download"
                      size="small"
                      text
                      rounded
                      aria-label={`Descargar ${requisito.nombre}`}
                      onClick={() => descargar(requisito)}
                      data-testid={`kipu-descargar-${requisito.id}`}
                    />
                  )}
                  {solicitud.puedeRevisar && requisito.estado !== 'PENDIENTE' && (
                    <Button
                      icon="pi pi-undo"
                      size="small"
                      text
                      rounded
                      aria-label={`Desmarcar ${requisito.nombre}`}
                      onClick={() => revisarDocumento(requisito, 'PENDIENTE')}
                      data-testid={`kipu-desmarcar-${requisito.id}`}
                    />
                  )}
                  {solicitud.puedeCorregir && (
                    <label className="kipu-adjuntar">
                      <i className="pi pi-paperclip" aria-hidden="true" /> Adjuntar
                      <input
                        type="file"
                        accept=".pdf,.jpg,.jpeg,.png"
                        onChange={(e) => subir(requisito.id, e.target.files?.[0])}
                      />
                    </label>
                  )}
                </div>
              </div>
            ))}
          </div>

          <div className="kipu-solicitud-acciones">
            {solicitud.expediente?.puedeNota && (
              <Button
                label="Nota interna"
                icon="pi pi-comment"
                size="small"
                text
                onClick={() => {
                  setNotaDialogo(true)
                  setAccionError(null)
                }}
                data-testid="kipu-nota"
              />
            )}
            {solicitud.expediente?.puedeDevolver && (
              <Button
                label="Devolver"
                icon="pi pi-reply"
                size="small"
                text
                severity="warning"
                onClick={() => {
                  setDevolviendo(true)
                  setAccionError(null)
                }}
                data-testid="kipu-devolver"
              />
            )}
            {solicitud.expediente?.puedeAsignar && (
              <Button
                label="Asignar"
                icon="pi pi-user-edit"
                size="small"
                text
                onClick={abrirAsignacion}
                data-testid="kipu-asignar"
              />
            )}
            {solicitud.expediente?.puedeDerivar && (
              <Button
                label="Derivar"
                icon="pi pi-arrow-right"
                size="small"
                outlined
                onClick={() => {
                  setDerivando(true)
                  setAccionError(null)
                }}
                data-testid="kipu-derivar"
              />
            )}
            {solicitud.puedeRevisar && !solicitud.expediente?.asignadoA && (
              <Button
                label="Tomar"
                icon="pi pi-user-plus"
                size="small"
                text
                loading={guardando}
                onClick={tomar}
                data-testid="kipu-tomar"
              />
            )}
            {solicitud.puedeCorregir && (
              <Button
                label="Enviar corrección"
                icon="pi pi-send"
                loading={guardando}
                onClick={corregir}
                data-testid="kipu-corregir"
              />
            )}
            {solicitud.puedeRevisar && (
              <Button
                label="Revisar solicitud"
                icon="pi pi-check-square"
                onClick={abrirRevision}
                data-testid="kipu-revisar"
              />
            )}
          </div>
        </section>

        <aside className="kipu-detalle-aside">
          <div className="sayana-card kipu-info">
            <span className="kipu-info-titulo">Detalle</span>
            <dl>
              <div>
                <dt>Trámite</dt>
                <dd>{solicitud.tramiteNombre}</dd>
              </div>
              <div>
                <dt>Tipo</dt>
                <dd>{solicitud.tipo === 'TUPA' ? 'TUPA' : 'NO TUPA'}</dd>
              </div>
              <div>
                <dt>Facultad / dependencia</dt>
                <dd>{solicitud.facultadNombre}</dd>
              </div>
              <div>
                <dt>Fecha de solicitud</dt>
                <dd>{fecha(solicitud.creadoEn)}</dd>
              </div>
            </dl>
          </div>

          <div className="sayana-card kipu-info">
            <span className="kipu-info-titulo">Expediente</span>
            {solicitud.expediente?.ruta?.length > 0 && (
              <div className="kipu-ruta-stepper" data-testid="kipu-ruta-stepper">
                {solicitud.expediente.ruta.map((paso, indice) => (
                  <span
                    key={`${paso.dependenciaId}-${indice}`}
                    className={`kipu-ruta-paso ${
                      paso.dependenciaId === solicitud.expediente?.dependenciaActualId ? 'activo' : ''
                    }`}
                  >
                    <b>{indice + 1}</b> {paso.nombre}
                  </span>
                ))}
              </div>
            )}
            <dl>
              <div>
                <dt>Unidad actual</dt>
                <dd>{solicitud.expediente?.dependenciaActualNombre || 'Sin unidad'}</dd>
              </div>
              <div>
                <dt>Responsable</dt>
                <dd>{solicitud.expediente?.asignadoNombre || 'Sin asignar'}</dd>
              </div>
              <div>
                <dt>Plazo</dt>
                <dd className={solicitud.expediente?.vencida ? 'kipu-sla-vencido' : ''}>
                  {solicitud.expediente?.fechaLimite ? fechaDia(solicitud.expediente.fechaLimite) : '—'}
                </dd>
              </div>
            </dl>
            {solicitud.expediente?.movimientos?.length > 0 && (
              <ol className="kipu-timeline kipu-movimientos">
                {solicitud.expediente.movimientos.map((movimiento) => (
                  <li key={movimiento.id}>
                    <span className={`kipu-timeline-punto ${movimiento.accion.toLowerCase()}`} />
                    <div>
                      <strong>
                        {movimiento.accion}
                        {movimiento.destino ? ` → ${movimiento.destino}` : ''}
                      </strong>
                      <span>
                        {movimiento.actor || 'Sistema'} · {fecha(movimiento.creadoEn)}
                      </span>
                      {movimiento.nota && <span>{movimiento.nota}</span>}
                    </div>
                  </li>
                ))}
              </ol>
            )}
            {solicitud.expediente?.notas?.length > 0 && (
              <div className="kipu-notas">
                <span className="kipu-notas-titulo">Notas internas</span>
                {solicitud.expediente.notas.map((nota) => (
                  <p key={nota.id}>
                    <strong>{nota.actor}:</strong> {nota.texto}
                  </p>
                ))}
              </div>
            )}
          </div>

          <div className="sayana-card kipu-info">
            <span className="kipu-info-titulo">Seguimiento</span>
            <ol className="kipu-timeline">
              {solicitud.eventos.map((evento, indice) => (
                <li key={`${evento.estado}-${indice}`}>
                  <span className={`kipu-timeline-punto ${evento.estado.toLowerCase()}`} />
                  <div>
                    <strong>{evento.descripcion}</strong>
                    <span>{fecha(evento.creadoEn)}</span>
                  </div>
                </li>
              ))}
            </ol>
          </div>
        </aside>
      </div>

      <Dialog
        header={`Revisar solicitud ${solicitud.codigo}`}
        visible={revision !== null}
        style={{ width: '480px' }}
        onHide={() => setRevision(null)}
        footer={
          <div className="flex justify-content-end gap-2">
            <Button label="Cancelar" text onClick={() => setRevision(null)} />
            <Button
              label="Guardar"
              icon="pi pi-check"
              loading={guardando}
              disabled={!revision?.estado}
              onClick={enviarRevision}
              data-testid="kipu-revision-guardar"
            />
          </div>
        }
      >
        {accionError && <Message severity="error" text={accionError} className="w-full mb-3" />}
        <div className="flex flex-column gap-2">
          <label htmlFor="revision-estado">Resultado</label>
          <Dropdown
            inputId="revision-estado"
            value={revision?.estado}
            options={opcionesRevision}
            optionDisabled={(opcion) => opcion.disabled}
            onChange={(e) => setRevision((prev) => ({ ...prev, estado: e.value }))}
            placeholder="Selecciona un resultado"
          />
          {solicitud.requierePago && solicitud.pagoEstado !== 'PAGADO' && (
            <small style={{ color: 'var(--text-color-secondary)' }}>
              La tasa del trámite aún no está pagada: no se puede aprobar.
            </small>
          )}
          {!todosVistos && (
            <small style={{ color: 'var(--text-color-secondary)' }}>
              Faltan {pendientes} documento{pendientes === 1 ? '' : 's'} por revisar: no se puede aprobar.
            </small>
          )}
          {faltaResultado && (
            <small style={{ color: 'var(--text-color-secondary)' }}>
              Adjunta el documento resultante “{solicitud.nombreDocumentoResultado || 'documento'}” antes de aprobar.
            </small>
          )}
          {observados === 0 && (
            <small style={{ color: 'var(--text-color-secondary)' }}>
              Sin documentos observados: si observas la solicitud, escribe el motivo (por ejemplo, que no se
              adjuntó ningún documento).
            </small>
          )}
          <label htmlFor="revision-observacion">Observación</label>
          <InputTextarea
            id="revision-observacion"
            className="w-full kipu-observacion-texto"
            rows={3}
            value={revision?.observacion || ''}
            onChange={(e) => setRevision((prev) => ({ ...prev, observacion: e.target.value }))}
          />
        </div>
      </Dialog>

      <Dialog
        header={`Observar ${observando?.nombre || 'documento'}`}
        visible={observando !== null}
        style={{ width: 'min(520px, 94vw)' }}
        onHide={() => setObservando(null)}
        footer={
          <div className="flex justify-content-end gap-2">
            <Button label="Cancelar" text onClick={() => setObservando(null)} />
            <Button
              label="Guardar observación"
              icon="pi pi-exclamation-circle"
              severity="warning"
              loading={guardando}
              onClick={guardarObservacion}
              data-testid="kipu-observacion-guardar"
            />
          </div>
        }
      >
        {accionError && <Message severity="error" text={accionError} className="w-full mb-3" />}
        <InputTextarea
          className="w-full kipu-observacion-texto"
          rows={4}
          value={observacionDoc}
          onChange={(e) => setObservacionDoc(e.target.value)}
          placeholder="Indica qué debe corregir el solicitante en este documento…"
          data-testid="kipu-observacion-texto"
        />
      </Dialog>

      <Dialog
        header={preview?.nombre}
        visible={preview !== null}
        style={{ width: 'min(920px, 94vw)' }}
        onHide={() => setPreview(null)}
        dismissableMask
      >
        {preview && (
          <>
            <div className="kipu-documento-preview" data-testid="kipu-preview-documento">
              {preview.tipo === 'application/pdf' ? (
                <iframe title="Vista previa del documento" src={preview.url} />
              ) : (
                <img src={preview.url} alt={preview.nombre} />
              )}
            </div>
            <div className="flex justify-content-end gap-2 mt-3 flex-wrap">
              <Button label="Descargar" icon="pi pi-download" text onClick={() => descargar(preview.requisito)} />
              {solicitud.puedeRevisar && preview.requisito.estado !== 'VISTO' && (
                <Button
                  label="Marcar visto"
                  icon="pi pi-check"
                  onClick={async () => {
                    if (await revisarDocumento(preview.requisito, 'VISTO')) {
                      setPreview(null)
                    }
                  }}
                />
              )}
              {solicitud.puedeRevisar && (
                <Button
                  label="Observar"
                  icon="pi pi-exclamation-circle"
                  severity="warning"
                  outlined
                  onClick={() => {
                    const requisito = preview.requisito
                    setPreview(null)
                    abrirObservacion(requisito)
                  }}
                />
              )}
            </div>
          </>
        )}
      </Dialog>

      <Dialog
        header="Derivar expediente"
        visible={derivando}
        style={{ width: 'min(500px, 94vw)' }}
        onHide={() => setDerivando(false)}
        footer={
          <div className="flex justify-content-end gap-2">
            <Button label="Cancelar" text onClick={() => setDerivando(false)} />
            <Button
              label="Derivar"
              icon="pi pi-arrow-right"
              loading={guardando}
              onClick={derivar}
              data-testid="kipu-derivar-confirmar"
            />
          </div>
        }
      >
        {accionError && <Message severity="error" text={accionError} className="w-full mb-3" />}
        <p style={{ marginTop: 0 }}>
          Se enviará a <strong>{solicitud.expediente?.siguienteDependenciaNombre}</strong>.
        </p>
        <InputTextarea
          rows={3}
          className="w-full"
          value={notaDerivar}
          onChange={(e) => setNotaDerivar(e.target.value)}
          placeholder="Nota de derivación (opcional)"
        />
      </Dialog>

      <Dialog
        header="Devolver expediente"
        visible={devolviendo}
        style={{ width: 'min(500px, 94vw)' }}
        onHide={() => setDevolviendo(false)}
        footer={
          <div className="flex justify-content-end gap-2">
            <Button label="Cancelar" text onClick={() => setDevolviendo(false)} />
            <Button
              label="Devolver"
              icon="pi pi-reply"
              severity="warning"
              loading={guardando}
              onClick={devolver}
              data-testid="kipu-devolver-confirmar"
            />
          </div>
        }
      >
        {accionError && <Message severity="error" text={accionError} className="w-full mb-3" />}
        <InputTextarea
          rows={3}
          className="w-full"
          value={notaDevolver}
          onChange={(e) => setNotaDevolver(e.target.value)}
          placeholder="Motivo de la devolución"
        />
      </Dialog>

      <Dialog
        header={`Historial · ${versionesDe?.nombre || 'documento'}`}
        visible={versionesDe !== null}
        style={{ width: 'min(560px, 94vw)' }}
        onHide={() => setVersionesDe(null)}
      >
        <ul className="kipu-versiones">
          {(versionesDe?.versiones || []).map((version) => (
            <li key={version.id}>
              <div>
                <strong>{version.archivoNombre}</strong>
                <span>
                  {version.subidoPorNombre || 'Sistema'} · {fecha(version.creadoEn)}
                </span>
              </div>
              <Button
                label="Descargar"
                icon="pi pi-download"
                size="small"
                text
                onClick={() => descargarVersion(versionesDe, version)}
              />
            </li>
          ))}
        </ul>
      </Dialog>

      <Dialog
        header="Asignar expediente"
        visible={asignando}
        style={{ width: 'min(500px, 94vw)' }}
        onHide={() => setAsignando(false)}
        footer={
          <div className="flex justify-content-end gap-2">
            <Button label="Cancelar" text onClick={() => setAsignando(false)} />
            <Button
              label="Asignar"
              icon="pi pi-user-edit"
              loading={guardando}
              onClick={asignarExpediente}
              data-testid="kipu-asignar-confirmar"
            />
          </div>
        }
      >
        {accionError && <Message severity="error" text={accionError} className="w-full mb-3" />}
        <Dropdown
          value={asignadoId}
          options={personalUnidad}
          optionLabel="nombre"
          optionValue="id"
          placeholder="Selecciona un responsable de la unidad"
          onChange={(e) => setAsignadoId(e.value)}
          className="w-full"
        />
      </Dialog>

      <Dialog
        header="Nueva nota interna"
        visible={notaDialogo}
        style={{ width: 'min(500px, 94vw)' }}
        onHide={() => setNotaDialogo(false)}
        footer={
          <div className="flex justify-content-end gap-2">
            <Button label="Cancelar" text onClick={() => setNotaDialogo(false)} />
            <Button
              label="Guardar nota"
              icon="pi pi-comment"
              loading={guardando}
              onClick={guardarNota}
              data-testid="kipu-nota-confirmar"
            />
          </div>
        }
      >
        {accionError && <Message severity="error" text={accionError} className="w-full mb-3" />}
        <InputTextarea
          rows={3}
          className="w-full"
          value={notaTexto}
          onChange={(e) => setNotaTexto(e.target.value)}
          placeholder="Nota visible solo para el staff de la facultad"
          data-testid="kipu-nota-texto"
        />
      </Dialog>
    </div>
  )
}

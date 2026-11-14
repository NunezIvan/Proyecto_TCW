import { useEffect, useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import SolicitudWizard from '../../components/kipu/SolicitudWizard.jsx'
import { useAuth } from '../../lib/auth.jsx'
import { ESTADOS_KIPU, descargarBlob, fechaDia, kipuApi } from '../../lib/kipu.js'
import { usePermisos } from '../../lib/permisos.js'
import { useVista } from '../../lib/vista.jsx'

export default function TramiteDetalle() {
  const { id } = useParams()
  const { session } = useAuth()
  const { facultad } = useVista()
  const { puedeSolicitarKipu } = usePermisos()
  const navigate = useNavigate()
  const [detalle, setDetalle] = useState(null)
  const [tab, setTab] = useState('solicitar')
  const [wizard, setWizard] = useState(false)
  const [error, setError] = useState(null)

  useEffect(() => {
    setDetalle(null)
    setError(null)
    kipuApi
      .tramite(session.token, id, facultad?.codigo)
      .then(setDetalle)
      .catch((err) => setError(err.message))
  }, [session.token, id, facultad?.codigo])

  const descargarPlantilla = async (plantilla) => {
    try {
      const blob = await kipuApi.descargar(session.token, plantilla.url)
      descargarBlob(blob, plantilla.archivoNombre)
    } catch (err) {
      setError(err.message)
    }
  }

  if (error) {
    return (
      <div className="kipu">
        <Message severity="error" text={error} className="w-full" />
      </div>
    )
  }
  if (!detalle) {
    return (
      <div className="kipu flex justify-content-center py-6">
        <ProgressSpinner style={{ width: '42px', height: '42px' }} />
      </div>
    )
  }

  return (
    <div className="kipu kipu-detalle-pagina">
      <Link to="/kipu" className="kipu-volver">
        <i className="pi pi-arrow-left" aria-hidden="true" /> Volver al catálogo
      </Link>

      <div className="kipu-detalle">
        <aside className="kipu-detalle-aside">
          <div className="sayana-card kipu-info">
            <span className="kipu-info-titulo">Detalle</span>
            <dl>
              <div>
                <dt>Tipo de trámite</dt>
                <dd>
                  <Tag value={detalle.tipo === 'TUPA' ? 'TUPA' : 'NO TUPA'} severity="info" />
                </dd>
              </div>
              <div>
                <dt>Estado</dt>
                <dd>
                  <Tag
                    value={detalle.disponible ? 'DISPONIBLE' : 'NO DISPONIBLE'}
                    severity={detalle.disponible ? 'success' : 'warning'}
                  />
                </dd>
              </div>
              <div>
                <dt>Facultad / dependencia</dt>
                <dd>{detalle.facultadNombre}</dd>
              </div>
            </dl>
          </div>

          <div className="sayana-card kipu-info">
            <span className="kipu-info-titulo">Cronograma</span>
            <p className="kipu-cronograma">
              {fechaDia(detalle.cronogramaInicio)} - {fechaDia(detalle.cronogramaFin)}
            </p>
            <Tag
              value={detalle.disponible ? 'PROGRAMADO' : 'FUERA DE PLAZO'}
              severity={detalle.disponible ? 'info' : 'warning'}
            />
          </div>
        </aside>

        <section className="sayana-card kipu-detalle-main">
          <div className="kipu-detalle-cabecera">
            <div>
              <span className="kipu-eyebrow">{detalle.categoriaNombre}</span>
              <h1>{detalle.nombre}</h1>
              <p>{detalle.descripcion}</p>
            </div>
            <Button
              label="Solicitar"
              icon="pi pi-plus"
              disabled={!detalle.disponible || !puedeSolicitarKipu}
              onClick={() => setWizard(true)}
              data-testid="kipu-solicitar"
            />
          </div>

          <div className="wallet-tabs kipu-tabs" role="tablist">
            <button
              type="button"
              role="tab"
              aria-selected={tab === 'solicitar'}
              className={`wallet-tab ${tab === 'solicitar' ? 'activa' : ''}`}
              onClick={() => setTab('solicitar')}
            >
              Realizar solicitud
            </button>
            <button
              type="button"
              role="tab"
              aria-selected={tab === 'solicitudes'}
              className={`wallet-tab ${tab === 'solicitudes' ? 'activa' : ''}`}
              onClick={() => setTab('solicitudes')}
            >
              Mis solicitudes
            </button>
          </div>

          {tab === 'solicitar' ? (
            <div className="kipu-solicitar">
              <h3>Requisitos</h3>
              {detalle.requisitos.length === 0 ? (
                <p className="kipu-vacio">Este trámite no exige requisitos.</p>
              ) : (
                <ul className="kipu-requisitos">
                  {detalle.requisitos.map((requisito) => (
                    <li key={requisito.id}>
                      <i className="pi pi-check-circle" aria-hidden="true" />
                      <span>{requisito.nombre}</span>
                      {requisito.obligatorio && <span className="kipu-obligatorio">Obligatorio</span>}
                    </li>
                  ))}
                </ul>
              )}

              {detalle.plantillas.length > 0 && (
                <>
                  <h3>Plantillas de documentos</h3>
                  <ul className="kipu-plantillas">
                    {detalle.plantillas.map((plantilla) => (
                      <li key={plantilla.id}>
                        <div>
                          <strong>{plantilla.nombre}</strong>
                          {plantilla.descripcion && <span>{plantilla.descripcion}</span>}
                        </div>
                        <Button
                          label="Descargar"
                          icon="pi pi-download"
                          size="small"
                          text
                          onClick={() => descargarPlantilla(plantilla)}
                        />
                      </li>
                    ))}
                  </ul>
                </>
              )}

              {detalle.requierePago && (
                <div className="kipu-pago">
                  <i className="pi pi-wallet" aria-hidden="true" />
                  <span>
                    Realiza el pago del trámite en Katu antes de continuar (informativo en esta versión).
                  </span>
                  {detalle.katuServicioId && (
                    <Link to={`/katu/servicio/${detalle.katuServicioId}`} className="kipu-pago-enlace">
                      Pagar en Katu <i className="pi pi-external-link" aria-hidden="true" />
                    </Link>
                  )}
                </div>
              )}
            </div>
          ) : detalle.misSolicitudes.length === 0 ? (
            <p className="kipu-vacio">Aún no tienes solicitudes para este trámite.</p>
          ) : (
            <ul className="kipu-solicitudes-lista">
              {detalle.misSolicitudes.map((solicitud) => (
                <li key={solicitud.id}>
                  <div>
                    <strong>{solicitud.codigo}</strong>
                    <span>{fechaDia(solicitud.creadoEn)}</span>
                  </div>
                  <Tag
                    value={ESTADOS_KIPU[solicitud.estado]?.label || solicitud.estado}
                    severity={ESTADOS_KIPU[solicitud.estado]?.severity || 'info'}
                  />
                  <Button
                    label="Ver seguimiento"
                    size="small"
                    text
                    onClick={() => navigate(`/kipu/solicitud/${solicitud.id}`)}
                  />
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>

      {wizard && (
        <SolicitudWizard
          tramite={detalle}
          visible={wizard}
          onHide={() => setWizard(false)}
          onCreado={async (solicitud) => {
            setWizard(false)
            if (solicitud.requierePago && solicitud.pagoEstado === 'PENDIENTE') {
              try {
                const pago = await kipuApi.crearPago(session.token, solicitud.id)
                navigate(`/katu/ticket/${pago.ordenCodigo}?volver=kipu&solicitud=${solicitud.id}`)
                return
              } catch (err) {
                setError(err.message)
              }
            }
            navigate(`/kipu/solicitud/${solicitud.id}`)
          }}
        />
      )}
    </div>
  )
}

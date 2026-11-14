import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { ProgressSpinner } from 'primereact/progressspinner'
import { BASE } from '../../lib/api.js'

const fecha = (valor) =>
  valor ? new Date(valor).toLocaleString('es-PE', { dateStyle: 'long', timeStyle: 'short' }) : ''

export default function VerificarDocumento() {
  const { codigo } = useParams()
  const [estado, setEstado] = useState({ cargando: true, data: null, error: null })

  useEffect(() => {
    let activo = true
    fetch(`${BASE}/api/kipu/verificar/${encodeURIComponent(codigo)}`)
      .then(async (res) => {
        const data = await res.json()
        if (!res.ok) {
          throw new Error(data?.error?.message || 'No se pudo verificar el documento')
        }
        return data
      })
      .then((data) => {
        if (activo) setEstado({ cargando: false, data, error: null })
      })
      .catch((error) => {
        if (activo) setEstado({ cargando: false, data: null, error: error.message })
      })
    return () => {
      activo = false
    }
  }, [codigo])

  return (
    <main className="verificar-documento">
      <section className="verificar-card">
        <div className="verificar-marca">
          <img src="/brand/kipu.svg" alt="" aria-hidden="true" />
          <div>
            <strong>SaYana · Kipu</strong>
            <span>Verificación de documentos</span>
          </div>
        </div>

        {estado.cargando && (
          <div className="verificar-cargando">
            <ProgressSpinner style={{ width: '38px', height: '38px' }} />
            <span>Verificando el código…</span>
          </div>
        )}

        {!estado.cargando && (estado.error || !estado.data?.valido) && (
          <div className="verificar-resultado invalido" data-testid="verificar-invalido">
            <i className="pi pi-times-circle" aria-hidden="true" />
            <h1>Código no válido</h1>
            <p>
              No encontramos un documento emitido con el código <strong>{codigo}</strong>. Revisa que
              hayas escaneado el QR correctamente.
            </p>
          </div>
        )}

        {!estado.cargando && estado.data?.valido && (
          <div className="verificar-resultado valido" data-testid="verificar-valido">
            <i className="pi pi-verified" aria-hidden="true" />
            <h1>Documento válido</h1>
            <p>Este documento fue emitido por SaYana Kipu y su código está registrado.</p>
            <dl>
              <div>
                <dt>Código</dt>
                <dd>{estado.data.codigo}</dd>
              </div>
              <div>
                <dt>Solicitud</dt>
                <dd>{estado.data.solicitudCodigo}</dd>
              </div>
              <div>
                <dt>Trámite</dt>
                <dd>{estado.data.tramite}</dd>
              </div>
              <div>
                <dt>Facultad / dependencia</dt>
                <dd>{estado.data.facultad}</dd>
              </div>
              <div>
                <dt>Solicitante</dt>
                <dd>{estado.data.solicitante}</dd>
              </div>
              <div>
                <dt>Emitido</dt>
                <dd>{fecha(estado.data.emitidoEn)}</dd>
              </div>
            </dl>
          </div>
        )}

        <Link to="/" className="verificar-volver">
          <i className="pi pi-arrow-left" aria-hidden="true" /> Ir a SaYana
        </Link>
      </section>
    </main>
  )
}

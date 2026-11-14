import { useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { Dropdown } from 'primereact/dropdown'
import { InputText } from 'primereact/inputtext'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import { BASE } from '../../lib/api.js'
import { descargarBlob, fechaDia } from '../../lib/kipu.js'

const texto = (valor) => (valor == null ? '' : String(valor))

export default function PublicoTupa() {
  const [tramites, setTramites] = useState([])
  const [cargando, setCargando] = useState(true)
  const [error, setError] = useState(null)
  const [q, setQ] = useState('')
  const [facultad, setFacultad] = useState(null)
  const [detalle, setDetalle] = useState(null)

  useEffect(() => {
    let activo = true
    setCargando(true)
    fetch(`${BASE}/api/kipu/publico/tramites`)
      .then(async (res) => {
        if (!res.ok) throw new Error('No se pudo cargar el TUPA')
        return res.json()
      })
      .then((data) => {
        if (activo) setTramites(data)
      })
      .catch((err) => {
        if (activo) setError(err.message)
      })
      .finally(() => {
        if (activo) setCargando(false)
      })
    return () => {
      activo = false
    }
  }, [])

  const facultades = useMemo(() => {
    const mapa = new Map()
    tramites.forEach((item) => mapa.set(item.facultadCodigo, item.facultadNombre))
    return [...mapa.entries()].map(([codigo, nombre]) => ({ label: nombre, value: codigo }))
  }, [tramites])

  const visibles = useMemo(() => {
    const buscado = q.trim().toLowerCase()
    return tramites.filter((item) => {
      if (facultad && item.facultadCodigo !== facultad) return false
      if (!buscado) return true
      return `${item.nombre} ${item.codigo} ${item.descripcion}`.toLowerCase().includes(buscado)
    })
  }, [tramites, q, facultad])

  const descargar = async (plantilla) => {
    try {
      const res = await fetch(`${BASE}${plantilla.url}`)
      if (!res.ok) throw new Error('No se pudo descargar')
      descargarBlob(await res.blob(), plantilla.archivoNombre)
    } catch (err) {
      setError(err.message)
    }
  }

  return (
    <main className="tupa-publico">
      <header className="tupa-cabecera">
        <div className="tupa-marca">
          <img src="/brand/kipu.svg" alt="" aria-hidden="true" />
          <div>
            <strong>SaYana · Kipu</strong>
            <span>TUPA público de trámites</span>
          </div>
        </div>
        <Link to="/" className="tupa-volver">
          <i className="pi pi-arrow-left" aria-hidden="true" /> Ir a SaYana
        </Link>
      </header>

      <section className="tupa-hero">
        <span className="tupa-eyebrow">Consulta abierta</span>
        <h1>Trámites y requisitos</h1>
        <p>
          Consulta el catálogo de trámites por facultad, sus requisitos, cronograma y formatos
          descargables sin iniciar sesión.
        </p>
        <div className="tupa-filtros">
          <span className="tupa-buscar">
            <i className="pi pi-search" aria-hidden="true" />
            <InputText value={q} onChange={(e) => setQ(e.target.value)} placeholder="Buscar trámite…" />
          </span>
          <Dropdown
            value={facultad}
            options={facultades}
            onChange={(e) => setFacultad(e.value)}
            placeholder="Todas las facultades"
            showClear
          />
        </div>
      </section>

      {error && <Message severity="error" text={error} className="w-full" />}
      {cargando && (
        <div className="tupa-cargando">
          <ProgressSpinner style={{ width: '38px', height: '38px' }} />
        </div>
      )}

      {!cargando && visibles.length === 0 && (
        <p className="tupa-vacio">No encontramos trámites con esos filtros.</p>
      )}

      <div className="tupa-grid">
        {visibles.map((tramite) => (
          <article className="tupa-card" key={tramite.id}>
            <div className="tupa-card-top">
              <span className="tupa-codigo">{tramite.codigo}</span>
              <Tag value={tramite.tipo === 'TUPA' ? 'TUPA' : 'NO TUPA'} severity={tramite.tipo === 'TUPA' ? 'info' : 'secondary'} />
            </div>
            <h2>{tramite.nombre}</h2>
            <p>{tramite.descripcion}</p>
            <span className="tupa-facultad">{tramite.facultadNombre}</span>
            <div className="tupa-card-pie">
              <span>{tramite.requisitos?.length || 0} requisitos</span>
              <span>{tramite.plantillas?.length || 0} plantillas</span>
              <Button label="Ver detalle" size="small" text onClick={() => setDetalle(tramite)} />
            </div>
          </article>
        ))}
      </div>

      <Dialog
        header={detalle?.nombre}
        visible={detalle !== null}
        style={{ width: 'min(720px, 94vw)' }}
        onHide={() => setDetalle(null)}
      >
        {detalle && (
          <div className="tupa-detalle">
            <p>{detalle.descripcion}</p>
            <div className="tupa-detalle-meta">
              <span>{detalle.facultadNombre}</span>
              <span>{detalle.categoriaNombre}</span>
              <span>
                {fechaDia(detalle.cronogramaInicio)} - {fechaDia(detalle.cronogramaFin)}
              </span>
            </div>
            <h3>Requisitos</h3>
            <ul>
              {(detalle.requisitos || []).map((requisito) => (
                <li key={requisito.id}>
                  <strong>{requisito.nombre}</strong>
                  {requisito.descripcion && <span>{requisito.descripcion}</span>}
                  {requisito.obligatorio && <em>Obligatorio</em>}
                </li>
              ))}
            </ul>
            {detalle.plantillas?.length > 0 && (
              <>
                <h3>Plantillas de documentos</h3>
                <ul className="tupa-plantillas">
                  {detalle.plantillas.map((plantilla) => (
                    <li key={plantilla.id}>
                      <div>
                        <strong>{plantilla.nombre}</strong>
                        {plantilla.descripcion && <span>{texto(plantilla.descripcion)}</span>}
                      </div>
                      <Button label="Descargar" icon="pi pi-download" size="small" text onClick={() => descargar(plantilla)} />
                    </li>
                  ))}
                </ul>
              </>
            )}
            <Link to="/acceso" className="tupa-cta">
              Iniciar sesión para solicitar
            </Link>
          </div>
        )}
      </Dialog>
    </main>
  )
}

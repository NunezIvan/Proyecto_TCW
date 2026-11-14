import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { Button } from 'primereact/button'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { useAuth } from '../../lib/auth.jsx'
import { katuApi } from '../../lib/katu.js'
import PdfPreview from '../../components/PdfPreview.jsx'
import { sonSoles } from '../../lib/numeroALetras.js'

const fecha = (valor) =>
  valor
    ? new Date(valor).toLocaleString('es-PE', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' })
    : '—'

const monto = (valor) => Number(valor || 0).toFixed(2)

export default function Comprobante() {
  const { id } = useParams()
  const { session } = useAuth()
  const [comprobante, setComprobante] = useState(null)
  const [error, setError] = useState(null)
  const [descargando, setDescargando] = useState(false)
  const [preview, setPreview] = useState(false)

  useEffect(() => {
    katuApi
      .comprobante(session.token, id)
      .then(setComprobante)
      .catch((err) => setError(err.message))
  }, [session.token, id])

  const descargar = async () => {
    setDescargando(true)
    try {
      const blob = await katuApi.descargarComprobante(session.token, id)
      const url = URL.createObjectURL(blob)
      const enlace = document.createElement('a')
      enlace.href = url
      enlace.download = `comprobante-${comprobante.serie}-${comprobante.numero}.pdf`
      enlace.click()
      URL.revokeObjectURL(url)
    } catch (err) {
      setError(err.message)
    } finally {
      setDescargando(false)
    }
  }

  if (error) {
    return (
      <div className="katu">
        <Message severity="error" text={error} className="w-full" />
      </div>
    )
  }
  if (!comprobante) {
    return (
      <div className="katu katu-cargando">
        <ProgressSpinner style={{ width: '40px', height: '40px' }} />
      </div>
    )
  }

  return (
    <div className="katu">
      <div className="katu-comprobante-acciones">
        <Link to="/katu/mis-compras" className="katu-volver">
          <i className="pi pi-arrow-left" aria-hidden="true" /> Mis compras
        </Link>
        <div className="flex gap-2">
          <Button
            label="Vista previa"
            icon="pi pi-eye"
            outlined
            data-testid="comprobante-preview"
            onClick={() => setPreview(true)}
          />
          <Button label="Descargar PDF" icon="pi pi-download" loading={descargando} onClick={descargar} />
        </div>
      </div>

      <div className="boleta">
        <div className="boleta-cabecera">
          <div className="boleta-empresa">
            <strong>UNIVERSIDAD NACIONAL MAYOR DE SAN MARCOS</strong>
            <span>CAL. GERMAN AMEZAGA NRO. 375 OTROS LIMA - LIMA - LIMA</span>
            <strong>FACULTAD DE ING. DE SISTEMAS E INFORMATICA</strong>
            <span>AV. VENEZUELA NRO. SN INT. 0061 (AV.VENEZUELA CDRA.34)</span>
          </div>
          <div className="boleta-ruc">
            <span>R.U.C. N° 20148092282</span>
            <strong>{comprobante.tipo === 'FACTURA' ? 'FACTURA' : 'BOLETA DE VENTA ELECTRÓNICA'}</strong>
            <strong>
              {comprobante.serie} - {comprobante.numero}
            </strong>
          </div>
        </div>

        <div className="boleta-cliente">
          <div>
            <span>Cliente:</span>
            <strong>{comprobante.clienteNombre}</strong>
            <span>
              {comprobante.docTipo} {comprobante.docNumero}
              {comprobante.razonSocial ? ` · ${comprobante.razonSocial}` : ''}
            </span>
          </div>
          <div>
            <p>
              Fecha de emisión: <strong>{fecha(comprobante.emitidoEn)}</strong>
            </p>
            <p>
              Moneda: <strong>SOLES</strong>
            </p>
            <p>
              Unidad: <strong>{comprobante.unidad}</strong>
            </p>
          </div>
        </div>

        <table className="boleta-items">
          <thead>
            <tr>
              <th>Medida</th>
              <th>Cant.</th>
              <th>Descripción</th>
              <th>Precio Unitario</th>
              <th>Importe de venta</th>
            </tr>
          </thead>
          <tbody>
            {comprobante.items.map((item, indice) => (
              <tr key={indice}>
                <td>{item.medida}</td>
                <td>{item.cantidad}</td>
                <td>{item.descripcion}</td>
                <td>{monto(item.precioUnitario)}</td>
                <td>{monto(item.importe)}</td>
              </tr>
            ))}
          </tbody>
        </table>

        <p className="boleta-observacion">Observación: {comprobante.observacion}</p>

        <div className="boleta-pie">
          <div className="boleta-qr">
            <i className="pi pi-qrcode" aria-hidden="true" />
            <span>Verifica en sayana.unmsm.edu.pe</span>
          </div>
          <table className="boleta-totales">
            <tbody>
              <tr>
                <td>OPERACIONES GRAVADAS</td>
                <td>{monto(0)}</td>
              </tr>
              <tr>
                <td>OPERACIONES EXONERADAS</td>
                <td>{monto(comprobante.subtotal)}</td>
              </tr>
              <tr>
                <td>OPERACIONES INAFECTAS</td>
                <td>{monto(0)}</td>
              </tr>
              <tr>
                <td>SUBTOTAL VENTAS</td>
                <td>{monto(comprobante.subtotal)}</td>
              </tr>
              <tr>
                <td>I.G.V. (18%)</td>
                <td>{monto(comprobante.igv)}</td>
              </tr>
              <tr className="total">
                <td>IMPORTE TOTAL:</td>
                <td>{monto(comprobante.total)}</td>
              </tr>
            </tbody>
          </table>
        </div>

        <p className="boleta-son">SON: {sonSoles(comprobante.total)}</p>
      </div>

      <PdfPreview
        visible={preview}
        onHide={() => setPreview(false)}
        titulo={`Comprobante ${comprobante.serie}-${comprobante.numero}`}
        nombreArchivo={`comprobante-${comprobante.serie}-${comprobante.numero}.pdf`}
        cargarPdf={() => katuApi.descargarComprobante(session.token, id)}
      />
    </div>
  )
}

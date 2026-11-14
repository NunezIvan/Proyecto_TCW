import { useCallback, useEffect, useState } from 'react'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'
import { Tag } from 'primereact/tag'
import { apiFetch, BASE } from '../lib/api.js'
import PdfPreview from '../components/PdfPreview.jsx'
import { useAuth } from '../lib/auth.jsx'

const fecha = (valor) => new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' })

export default function Wallet() {
  const { session } = useAuth()
  const [items, setItems] = useState(null)
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [preview, setPreview] = useState(null)

  useEffect(() => {
    const cargar = async () => {
      try {
        setItems(await apiFetch('/api/hub/wallet', { token: session.token }))
      } catch (err) {
        setError(err.message)
      } finally {
        setCargando(false)
      }
    }
    cargar()
  }, [session.token])

  const bajarPdf = useCallback(
    async (comprobante) => {
      const res = await fetch(`${BASE}/api/hub/wallet/${comprobante.id}/descargar`, {
        headers: { Authorization: `Bearer ${session.token}` },
      })
      if (!res.ok) {
        throw new Error('No se pudo obtener el comprobante')
      }
      return res.blob()
    },
    [session.token],
  )

  const descargar = async (comprobante) => {
    try {
      const blob = await bajarPdf(comprobante)
      const url = URL.createObjectURL(blob)
      const enlace = document.createElement('a')
      enlace.href = url
      enlace.download = `comprobante-${comprobante.tipo.toLowerCase()}-${comprobante.serie}-${comprobante.numero}.pdf`
      enlace.click()
      URL.revokeObjectURL(url)
    } catch (err) {
      setError(err.message)
    }
  }

  const cargarPreview = useCallback(async () => {
    if (!preview) {
      throw new Error('No hay comprobante para previsualizar')
    }
    return bajarPdf(preview)
  }, [preview, bajarPdf])

  return (
    <div className="sayana-card">
      <div className="flex align-items-center gap-2 flex-wrap">
        <h1 style={{ fontSize: '1.5rem', margin: 0 }}>Mis comprobantes Katu</h1>
        <Tag value="Katu" severity="success" />
      </div>
      <p style={{ color: 'var(--text-color-secondary)' }}>
        Boletas y facturas emitidas por tus pagos en Katu.
      </p>
      {cargando && <ProgressSpinner style={{ width: '42px', height: '42px' }} />}
      {error && <Message severity="error" text={error} className="w-full" />}

      {items && items.length === 0 && (
        <div className="wallet-vacia" data-testid="wallet-vacia">
          <i className="pi pi-inbox" aria-hidden="true" />
          <p className="m-0">Aún no tienes comprobantes de Katu.</p>
          <p className="m-0" style={{ fontSize: '0.85rem' }}>
            Cuando realices un pago en Katu, tu boleta o factura aparecerá aquí.
          </p>
        </div>
      )}

      {items && items.length > 0 && (
        <DataTable value={items} dataKey="id" paginator rows={8} emptyMessage="Sin comprobantes">
          <Column field="tipo" header="Tipo" />
          <Column header="Número" body={(c) => `${c.serie}-${c.numero}`} />
          <Column field="concepto" header="Concepto" />
          <Column header="Monto" body={(c) => `${c.moneda} ${Number(c.monto).toFixed(2)}`} />
          <Column
            field="estado"
            header="Estado"
            body={(c) => (
              <Tag value={c.estado} severity={c.estado === 'EMITIDO' ? 'success' : 'danger'} />
            )}
          />
          <Column header="Fecha" body={(c) => fecha(c.emitidoEn)} />
          <Column
            header=""
            body={(c) => (
              <span className="flex gap-1">
                <Button
                  icon="pi pi-eye"
                  text
                  aria-label={`Ver comprobante ${c.serie}-${c.numero}`}
                  data-testid={`wallet-ver-${c.id}`}
                  onClick={() => setPreview(c)}
                />
                <Button
                  icon="pi pi-download"
                  text
                  aria-label={`Descargar comprobante ${c.serie}-${c.numero}`}
                  onClick={() => descargar(c)}
                />
              </span>
            )}
          />
        </DataTable>
      )}

      <PdfPreview
        visible={preview !== null}
        onHide={() => setPreview(null)}
        titulo={preview ? `Comprobante ${preview.serie}-${preview.numero}` : 'Comprobante'}
        nombreArchivo={
          preview ? `comprobante-${preview.serie}-${preview.numero}.pdf` : 'comprobante.pdf'
        }
        cargarPdf={cargarPreview}
      />
    </div>
  )
}

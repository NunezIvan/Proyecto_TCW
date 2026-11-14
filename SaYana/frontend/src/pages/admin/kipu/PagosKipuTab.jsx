import { useCallback, useEffect, useState } from 'react'
import { Button } from 'primereact/button'
import { Column } from 'primereact/column'
import { DataTable } from 'primereact/datatable'
import { Dialog } from 'primereact/dialog'
import { InputTextarea } from 'primereact/inputtextarea'
import { Message } from 'primereact/message'
import { Tag } from 'primereact/tag'
import { useAuth } from '../../../lib/auth.jsx'
import { kipuApi } from '../../../lib/kipu.js'

const fecha = (valor) =>
  valor ? new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' }) : '—'

const ESTADOS = {
  NO_REQUIERE: { label: 'No requiere', severity: 'secondary' },
  PENDIENTE: { label: 'Pendiente', severity: 'warning' },
  PAGADO: { label: 'Pagado', severity: 'success' },
  USADO: { label: 'Usado', severity: 'success' },
  VENCIDO: { label: 'Vencido', severity: 'danger' },
  REEMBOLSO_PENDIENTE: { label: 'Reembolso pendiente', severity: 'warning' },
  REEMBOLSADO: { label: 'Reembolsado', severity: 'info' },
}

export default function PagosKipuTab({ puedeEditar }) {
  const { session } = useAuth()
  const [items, setItems] = useState([])
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(true)
  const [reembolso, setReembolso] = useState(null)
  const [nota, setNota] = useState('')
  const [guardando, setGuardando] = useState(false)

  const cargar = useCallback(async () => {
    setCargando(true)
    setError(null)
    try {
      setItems(await kipuApi.adminPagos(session.token))
    } catch (err) {
      setError(err.message)
    } finally {
      setCargando(false)
    }
  }, [session.token])

  useEffect(() => {
    cargar()
  }, [cargar])

  const abrirReembolso = (pago) => {
    setReembolso(pago)
    setNota('')
    setError(null)
  }

  const registrarReembolso = async () => {
    setGuardando(true)
    setError(null)
    try {
      await kipuApi.adminReembolsar(session.token, reembolso.solicitudId, { nota: nota.trim() })
      setReembolso(null)
      await cargar()
    } catch (err) {
      setError(err.message)
    } finally {
      setGuardando(false)
    }
  }

  return (
    <div data-testid="kipu-pagos-tab">
      <div className="katu-admin-encabezado">
        <h2 style={{ fontSize: '1.25rem', margin: '0 0 0.25rem' }}>Pagos de trámites</h2>
        <p style={{ color: 'var(--text-color-secondary)', margin: 0 }}>
          Órdenes de Katu vinculadas a solicitudes de Kipu, con vigencia, uso y reembolsos.
        </p>
      </div>

      {error && <Message severity="error" text={error} className="w-full mb-3" />}

      <DataTable value={items} loading={cargando} dataKey="solicitudId" paginator rows={10} emptyMessage="No hay pagos registrados.">
        <Column header="Solicitud" body={(row) => <strong>{row.solicitudCodigo}</strong>} />
        <Column header="Solicitante" field="solicitante" />
        <Column header="Trámite" field="tramite" />
        <Column
          header="Estado"
          body={(row) => (
            <Tag
              value={ESTADOS[row.pagoEstado]?.label || row.pagoEstado}
              severity={ESTADOS[row.pagoEstado]?.severity || 'info'}
            />
          )}
        />
        <Column header="Total" body={(row) => `S/ ${Number(row.total || 0).toFixed(2)}`} />
        <Column header="Vigente hasta" body={(row) => fecha(row.vigenteHasta)} />
        <Column header="Pagado" body={(row) => fecha(row.pagadoEn)} />
        <Column
          header="Acciones"
          body={(row) =>
            puedeEditar && row.pagoEstado === 'REEMBOLSO_PENDIENTE' ? (
              <Button
                label="Marcar reembolsado"
                icon="pi pi-replay"
                size="small"
                outlined
                onClick={() => abrirReembolso(row)}
                data-testid={`kipu-reembolsar-${row.solicitudId}`}
              />
            ) : null
          }
        />
      </DataTable>

      <Dialog
        header="Registrar reembolso"
        visible={reembolso !== null}
        style={{ width: 'min(480px, 94vw)' }}
        onHide={() => setReembolso(null)}
        footer={
          <div className="flex justify-content-end gap-2">
            <Button label="Cancelar" text onClick={() => setReembolso(null)} />
            <Button
              label="Confirmar reembolso"
              icon="pi pi-replay"
              loading={guardando}
              onClick={registrarReembolso}
              data-testid="kipu-reembolso-confirmar"
            />
          </div>
        }
      >
        <p style={{ marginTop: 0 }}>
          Solicitud <strong>{reembolso?.solicitudCodigo}</strong> · S/ {Number(reembolso?.total || 0).toFixed(2)}
        </p>
        <InputTextarea
          rows={3}
          className="w-full"
          value={nota}
          onChange={(e) => setNota(e.target.value)}
          placeholder="Nota u operación de reembolso (opcional)"
        />
      </Dialog>
    </div>
  )
}

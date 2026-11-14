import { useEffect, useRef, useState } from 'react'
import { Button } from 'primereact/button'
import { Dialog } from 'primereact/dialog'
import { Message } from 'primereact/message'
import { ProgressSpinner } from 'primereact/progressspinner'

export default function PdfPreview({ visible, onHide, titulo, nombreArchivo, cargarPdf }) {
  const [url, setUrl] = useState(null)
  const [error, setError] = useState(null)
  const [cargando, setCargando] = useState(false)
  const cargarRef = useRef(cargarPdf)

  useEffect(() => {
    cargarRef.current = cargarPdf
  }, [cargarPdf])

  useEffect(() => {
    if (!visible) {
      return
    }
    let activo = true
    let objectUrl = null
    setCargando(true)
    setError(null)
    setUrl(null)
    cargarRef
      .current()
      .then((blob) => {
        if (!activo) {
          return
        }
        objectUrl = URL.createObjectURL(blob)
        setUrl(objectUrl)
      })
      .catch((err) => {
        if (activo) {
          setError(err.message)
        }
      })
      .finally(() => {
        if (activo) {
          setCargando(false)
        }
      })
    return () => {
      activo = false
      if (objectUrl) {
        URL.revokeObjectURL(objectUrl)
      }
    }
  }, [visible])

  const descargar = () => {
    if (!url) {
      return
    }
    const enlace = document.createElement('a')
    enlace.href = url
    enlace.download = nombreArchivo || 'documento.pdf'
    enlace.click()
  }

  return (
    <Dialog
      header={titulo || 'Vista previa'}
      visible={visible}
      onHide={onHide}
      blockScroll
      style={{ width: 'min(960px, 92vw)' }}
      contentStyle={{ display: 'flex', flexDirection: 'column', padding: 0, height: '72vh', overflow: 'hidden' }}
      footer={
        <div className="flex justify-content-end gap-2">
          <Button label="Cerrar" text onClick={onHide} />
          <Button label="Descargar" icon="pi pi-download" disabled={!url} onClick={descargar} />
        </div>
      }
      data-testid="pdf-preview"
    >
      {cargando && (
        <div className="pdf-preview-estado">
          <ProgressSpinner style={{ width: '40px', height: '40px' }} />
        </div>
      )}
      {error && <Message severity="error" text={error} className="m-3" />}
      {url && <iframe className="pdf-preview-frame" src={url} title={titulo || 'Vista previa del PDF'} />}
    </Dialog>
  )
}

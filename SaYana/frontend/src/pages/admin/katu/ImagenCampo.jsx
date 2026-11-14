import { useRef, useState } from 'react'
import { Button } from 'primereact/button'
import { katuAdminApi } from '../../../lib/katuAdmin.js'
import { urlImagen } from '../../../lib/katu.js'

export default function ImagenCampo({ token, valor, onChange, onError }) {
  const entrada = useRef(null)
  const [subiendo, setSubiendo] = useState(false)
  const vista = urlImagen(valor)

  const subir = async (evento) => {
    const archivo = evento.target.files?.[0]
    if (!archivo) {
      return
    }
    setSubiendo(true)
    try {
      const data = await katuAdminApi.subirImagen(token, archivo)
      onChange(data.imagen)
    } catch (err) {
      onError?.(err.message)
    } finally {
      setSubiendo(false)
      if (entrada.current) {
        entrada.current.value = ''
      }
    }
  }

  return (
    <div className="katu-imagen-campo">
      <div className="katu-imagen-preview">
        {vista ? <img src={vista} alt="Vista previa" /> : <i className="pi pi-image" aria-hidden="true" />}
      </div>
      <div className="katu-imagen-acciones">
        <input
          ref={entrada}
          type="file"
          accept="image/png,image/jpeg,image/webp"
          hidden
          onChange={subir}
        />
        <Button
          type="button"
          label={valor ? 'Cambiar imagen' : 'Subir imagen'}
          icon="pi pi-upload"
          outlined
          loading={subiendo}
          onClick={() => entrada.current?.click()}
        />
        {valor && (
          <Button
            type="button"
            label="Quitar"
            icon="pi pi-trash"
            text
            severity="danger"
            onClick={() => onChange(null)}
          />
        )}
        <small className="katu-imagen-ayuda">JPG, PNG o WebP · máx. 2 MB</small>
      </div>
    </div>
  )
}

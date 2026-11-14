export const SUBSISTEMA_LABEL = {
  KATU: 'Katu',
  KIPU: 'Kipu',
  KANCHA: 'Kancha',
}

export const fechaHora = (valor) =>
  new Date(valor).toLocaleString('es-PE', { dateStyle: 'medium', timeStyle: 'short' })

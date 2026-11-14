export const APPS = [
  {
    key: 'hub',
    nombre: 'SaYana Hub',
    color: '#7A1C24',
    ruta: '/hub',
    roles: ['SOLICITANTE', 'TECNICO', 'SUPERVISOR', 'ADMINISTRADOR'],
    descripcion: 'Identidad única, notificaciones y comprobantes del ecosistema.',
    logo: '/brand/sayana-mark.svg',
    logoCompleto: '/brand/sayana-logo.png',
  },
  {
    key: 'katu',
    nombre: 'SaYana Katu',
    color: '#0D9F6E',
    ruta: '/katu',
    roles: ['SOLICITANTE', 'TECNICO', 'SUPERVISOR', 'ADMINISTRADOR'],
    descripcion: 'Pagos, tasas y comercio: tarifario TUPA, carrito y comprobantes.',
    logo: '/brand/katu.svg',
    logoCompleto: '/brand/katu-logo.png',
  },
  {
    key: 'kipu',
    nombre: 'SaYana Kipu',
    color: '#1D70D6',
    ruta: '/kipu',
    roles: ['SOLICITANTE', 'TECNICO', 'SUPERVISOR', 'ADMINISTRADOR'],
    descripcion: 'Trámites y mesa de partes: expedientes, estados y seguimiento.',
    logo: '/brand/kipu.svg',
    logoCompleto: '/brand/kipu-logo.png',
  },
  {
    key: 'kancha',
    nombre: 'SaYana Kancha',
    color: '#4338CA',
    ruta: '/kancha',
    roles: ['SOLICITANTE', 'TECNICO', 'SUPERVISOR', 'ADMINISTRADOR'],
    descripcion: 'Espacios e incidencias: reservas, tickets y atención en tiempo real.',
    logo: '/brand/kancha.svg',
    logoCompleto: '/brand/kancha-logo.png',
  },
]

export function appsPermitidas(rolesUsuario = []) {
  return APPS.filter((app) => app.roles.some((rol) => rolesUsuario.includes(rol)))
}

export function appPorRuta(ruta) {
  return APPS.find((app) => ruta.startsWith(app.ruta)) || APPS[0]
}

export const MODULE_MENUS = {
  katu: {
    key: 'katu',
    nombre: 'Katu',
    color: '#0D9F6E',
    logo: '/brand/katu.svg',
    items: [
      { label: 'Para ti', to: '/katu', exact: true },
      { label: 'Trámites', to: '/katu/tramites' },
      { label: 'Packs', to: '/katu/packs' },
    ],
    carrito: { to: '/katu/carrito' },
  },
  kancha: {
    key: 'kancha',
    nombre: 'Kancha',
    color: '#4338CA',
    logo: '/brand/kancha.svg',
    items: [
      { label: 'Inicio', to: '/kancha', exact: true },
      { label: 'Espacios', to: '/kancha/espacios' },
      { label: 'Mis reservas', to: '/kancha/reservas' },
      { label: 'Incidencias', to: '/kancha/incidencias' },
      { label: 'Bandeja', to: '/kancha/bandeja', cap: 'puedeAtenderKancha' },
    ],
  },
  kipu: {
    key: 'kipu',
    nombre: 'Kipu',
    color: '#1D70D6',
    logo: '/brand/kipu.svg',
    items: [
      { label: 'Trámites en línea', to: '/kipu', exact: true },
      { label: 'Mis trámites', to: '/kipu/mis-tramites' },
      { label: 'Bandeja', to: '/kipu/bandeja', cap: 'puedeAtenderKipu' },
    ],
  },
}

export function menuDeRuta(pathname) {
  if (pathname === '/kipu' || pathname.startsWith('/kipu/')) {
    return MODULE_MENUS.kipu
  }
  if (pathname === '/kancha' || pathname.startsWith('/kancha/')) {
    return MODULE_MENUS.kancha
  }
  return (
    Object.values(MODULE_MENUS).find(
      (menu) => pathname === '/katu' || pathname.startsWith('/katu/'),
    ) || null
  )
}

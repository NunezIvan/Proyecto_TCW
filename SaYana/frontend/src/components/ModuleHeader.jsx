import { useEffect, useMemo, useRef, useState } from 'react'
import { Link, NavLink, useLocation, useSearchParams } from 'react-router-dom'
import { Dropdown } from 'primereact/dropdown'
import { menuDeRuta } from '../lib/moduleMenu.js'
import { useCarrito } from '../lib/carrito.jsx'
import { ORDENES_KATU, useKatuFiltro } from '../lib/katuFiltro.jsx'
import MiniCarrito from './katu/MiniCarrito.jsx'
import { usePermisos } from '../lib/permisos.js'

const SECCIONES = {
  '/katu': 'Para ti',
  '/katu/tramites': 'Trámites',
  '/katu/packs': 'Packs',
}

export default function ModuleHeader() {
  const { pathname } = useLocation()
  const [searchParams] = useSearchParams()
  const { cantidad } = useCarrito()
  const permisos = usePermisos()
  const { puedeComprar } = permisos
  const { q, setQ, categoria, setCategoria, orden, setOrden, categorias } = useKatuFiltro()
  const [miniCarrito, setMiniCarrito] = useState(false)
  const [fijado, setFijado] = useState(false)
  const [buscarAbierto, setBuscarAbierto] = useState(false)
  const [puedeIzq, setPuedeIzq] = useState(false)
  const [puedeDer, setPuedeDer] = useState(false)
  const wrapRef = useRef(null)
  const buscarRef = useRef(null)
  const pillsRef = useRef(null)
  const menu = menuDeRuta(pathname)
  const titulo = SECCIONES[pathname]
  const volverABandejaKancha = /^\/kancha\/(reservas|incidencias)\/[^/]+$/.test(pathname)
    && searchParams.get('volver') === 'bandeja'

  useEffect(() => {
    if (!miniCarrito) {
      return
    }
    const fuera = (evento) => {
      if (wrapRef.current && !wrapRef.current.contains(evento.target)) {
        setMiniCarrito(false)
        setFijado(false)
      }
    }
    document.addEventListener('mousedown', fuera)
    return () => document.removeEventListener('mousedown', fuera)
  }, [miniCarrito])

  useEffect(() => {
    if (buscarAbierto) {
      buscarRef.current?.focus()
    }
  }, [buscarAbierto])

  useEffect(() => {
    const el = pillsRef.current
    if (!el) {
      return
    }
    const actualizar = () => {
      setPuedeIzq(el.scrollLeft > 4)
      setPuedeDer(el.scrollLeft + el.clientWidth < el.scrollWidth - 4)
    }
    actualizar()
    el.addEventListener('scroll', actualizar)
    const observador = new ResizeObserver(actualizar)
    observador.observe(el)
    return () => {
      el.removeEventListener('scroll', actualizar)
      observador.disconnect()
    }
  }, [categorias, pathname])

  const opcionesCategoria = useMemo(
    () => [{ label: 'Todos', value: '' }, ...categorias.map((c) => ({ label: c.nombre, value: c.slug }))],
    [categorias],
  )

  if (!menu) {
    return null
  }

  const esKatu = menu.key === 'katu'
  const esSeccion = Boolean(titulo)
  const conCategorias = pathname !== '/katu/packs'

  const desplazarCategorias = (direccion) => {
    const el = pillsRef.current
    if (el) {
      el.scrollBy({ left: direccion * el.clientWidth * 0.8, behavior: 'smooth' })
    }
  }

  const alternarCarrito = () => {
    if (miniCarrito && fijado) {
      setMiniCarrito(false)
      setFijado(false)
    } else {
      setMiniCarrito(true)
      setFijado(true)
    }
  }

  return (
    <div className="module-header" style={{ '--mod-color': menu.color }}>
      <div className="module-header-fila">
        <Link to={menu.items[0].to} className="module-header-marca">
          <img src={menu.logo} alt="" aria-hidden="true" />
          <span>{menu.nombre}</span>
        </Link>

        <div className="module-header-menu">
          {menu.items.filter((item) => !item.cap || permisos[item.cap]).map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.exact}
              className={({ isActive }) => {
                const activo = volverABandejaKancha ? item.to === '/kancha/bandeja' : isActive
                return `module-header-item ${activo ? 'activa' : ''}`
              }}
            >
              {item.label}
            </NavLink>
          ))}

          {esKatu && esSeccion && (
            <div className={`module-header-buscar ${buscarAbierto ? 'abierto' : ''}`}>
              <input
                ref={buscarRef}
                type="text"
                className="p-inputtext module-header-buscar-input"
                value={q}
                onChange={(e) => setQ(e.target.value)}
                placeholder="Buscar en Katu…"
                data-testid="katu-buscador"
                onKeyDown={(e) => {
                  if (e.key === 'Escape') {
                    setQ('')
                    setBuscarAbierto(false)
                  }
                }}
              />
              <button
                type="button"
                className="module-header-buscar-btn"
                aria-label="Buscar en Katu"
                aria-expanded={buscarAbierto}
                onClick={() => setBuscarAbierto((valor) => !valor)}
              >
                <i className="pi pi-search" aria-hidden="true" />
              </button>
            </div>
          )}
        </div>

        <div className="module-header-right">
          {menu.carrito && puedeComprar && (
            <div
              className="mini-carrito-wrap"
              ref={wrapRef}
              onMouseEnter={() => setMiniCarrito(true)}
              onMouseLeave={() => {
                if (!fijado) {
                  setMiniCarrito(false)
                }
              }}
            >
              <button
                type="button"
                className="module-header-cart"
                aria-label="Ver carrito de compras"
                aria-expanded={miniCarrito}
                onClick={alternarCarrito}
              >
                <i className="pi pi-shopping-cart" aria-hidden="true" />
                {cantidad > 0 && <span className="module-header-badge">{cantidad}</span>}
              </button>
              {miniCarrito && (
                <MiniCarrito
                  onCerrar={() => {
                    setMiniCarrito(false)
                    setFijado(false)
                  }}
                />
              )}
            </div>
          )}
        </div>
      </div>

      {esKatu && esSeccion && (
        <div className="katu-filtros-barra">
          {conCategorias && (
            <div className="katu-carrusel">
              {puedeIzq && (
                <button
                  type="button"
                  className="katu-carrusel-flecha"
                  aria-label="Categorías anteriores"
                  onClick={() => desplazarCategorias(-1)}
                >
                  <i className="pi pi-angle-left" aria-hidden="true" />
                </button>
              )}
              <div className="katu-filtros-pills" ref={pillsRef}>
                {opcionesCategoria.map((opcion) => (
                  <button
                    key={opcion.value || 'todos'}
                    type="button"
                    className={`katu-pill ${categoria === opcion.value ? 'activa' : ''}`}
                    onClick={() => setCategoria(opcion.value)}
                  >
                    {opcion.label}
                  </button>
                ))}
              </div>
              {puedeDer && (
                <button
                  type="button"
                  className="katu-carrusel-flecha"
                  aria-label="Más categorías"
                  onClick={() => desplazarCategorias(1)}
                >
                  <i className="pi pi-angle-right" aria-hidden="true" />
                </button>
              )}
            </div>
          )}

          <div className="katu-filtros-orden">
            <span className="katu-filtros-orden-label">
              <i className="pi pi-filter" aria-hidden="true" /> Ordenar por
            </span>
            <Dropdown
              value={orden}
              options={ORDENES_KATU}
              onChange={(e) => setOrden(e.value)}
              className="katu-orden"
            />
          </div>
        </div>
      )}
    </div>
  )
}

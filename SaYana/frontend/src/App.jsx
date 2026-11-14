import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom'
import { AuthProvider } from './lib/auth.jsx'
import { TemaProvider } from './lib/tema.jsx'
import { NotificacionesProvider } from './lib/notificaciones.jsx'
import { CarritoProvider } from './lib/carrito.jsx'
import { ModuleTransitionProvider } from './lib/transition.jsx'
import ProtectedRoute from './routes/ProtectedRoute.jsx'
import RequiereCapacidad from './routes/RequiereCapacidad.jsx'
import AppLayout from './layout/AppLayout.jsx'
import ScrollToTop from './components/ScrollToTop.jsx'
import Landing from './pages/Landing.jsx'
import Ecosistema from './pages/Ecosistema.jsx'
import Access from './pages/auth/Access.jsx'
import RegisterNatural from './pages/auth/RegisterNatural.jsx'
import RegisterLegal from './pages/auth/RegisterLegal.jsx'
import Logout from './pages/auth/Logout.jsx'
import HubHome from './pages/HubHome.jsx'
import ModulePlaceholder from './pages/ModulePlaceholder.jsx'
import Wallet from './pages/Wallet.jsx'
import Notificaciones from './pages/Notificaciones.jsx'
import Perfil from './pages/Perfil.jsx'
import KatuParaTi from './pages/katu/ParaTi.jsx'
import KatuTramites from './pages/katu/Tramites.jsx'
import KatuPacks from './pages/katu/Packs.jsx'
import KatuServicioDetalle from './pages/katu/ServicioDetalle.jsx'
import KatuPackDetalle from './pages/katu/PackDetalle.jsx'
import KatuCarrito from './pages/katu/Carrito.jsx'
import KatuTicket from './pages/katu/Ticket.jsx'
import KatuMisCompras from './pages/katu/MisCompras.jsx'
import KatuComprobante from './pages/katu/Comprobante.jsx'
import Users from './pages/admin/Users.jsx'
import TiposDocumento from './pages/admin/TiposDocumento.jsx'
import Roles from './pages/admin/Roles.jsx'
import Dashboard from './pages/admin/Dashboard.jsx'
import Facultades from './pages/admin/Facultades.jsx'
import KipuCatalogo from './pages/kipu/Catalogo.jsx'
import KipuTramiteDetalle from './pages/kipu/TramiteDetalle.jsx'
import KipuMisTramites from './pages/kipu/MisTramites.jsx'
import KipuSolicitudDetalle from './pages/kipu/SolicitudDetalle.jsx'
import KipuBandeja from './pages/kipu/Bandeja.jsx'
import KipuVerificarDocumento from './pages/kipu/VerificarDocumento.jsx'
import KipuPublicoTupa from './pages/kipu/PublicoTupa.jsx'
import KanchaHome from './pages/kancha/KanchaHome.jsx'
import KanchaEspacios from './pages/kancha/Espacios.jsx'
import KanchaReservas from './pages/kancha/MisReservas.jsx'
import KanchaIncidencias from './pages/kancha/Incidencias.jsx'
import KanchaBandeja from './pages/kancha/Bandeja.jsx'
import KanchaReservaDetalle from './pages/kancha/ReservaDetalle.jsx'
import KanchaIncidenciaDetalle from './pages/kancha/IncidenciaDetalle.jsx'
import Mantenimiento from './pages/admin/Mantenimiento.jsx'
import './theme/katu.css'
import './theme/kipu.css'
import './theme/kancha.css'

export default function App() {
  return (
    <AuthProvider>
      <CarritoProvider>
        <NotificacionesProvider>
          <TemaProvider>
            <BrowserRouter>
              <ScrollToTop />
              <ModuleTransitionProvider>
                <Routes>
                  <Route path="/" element={<Landing />} />
                  <Route path="/sayana" element={<Ecosistema />} />
                  <Route path="/sayana/:slug" element={<Ecosistema />} />
                  <Route path="/acceso" element={<Access />} />
                  <Route path="/registro/natural" element={<RegisterNatural />} />
                  <Route path="/registro/legal" element={<RegisterLegal />} />
                  <Route path="/salir" element={<Logout />} />
                  <Route path="/kipu/verificar/:codigo" element={<KipuVerificarDocumento />} />
                  <Route path="/kipu/tupa" element={<KipuPublicoTupa />} />
                  <Route element={<ProtectedRoute />}>
                    <Route element={<AppLayout />}>
                      <Route path="/hub" element={<HubHome />} />
                      <Route path="/wallet" element={<Wallet />} />
                      <Route path="/notificaciones" element={<Notificaciones />} />
                      <Route path="/perfil" element={<Perfil />} />
                      <Route element={<RequiereCapacidad capacidad="puedeGestionarUsuarios" />}>
                        <Route path="/admin/usuarios" element={<Users />} />
                      </Route>
                      <Route element={<RequiereCapacidad capacidad="global" />}>
                        <Route path="/admin/tipos-documento" element={<TiposDocumento />} />
                        <Route path="/admin/roles" element={<Roles />} />
                        <Route path="/admin/facultades" element={<Facultades />} />
                        <Route path="/admin/catalogos" element={<Navigate to="/admin/tipos-documento" replace />} />
                      </Route>
                      <Route element={<RequiereCapacidad capacidad="puedeMantener" />}>
                        <Route path="/admin/mantenimiento" element={<Mantenimiento />} />
                        <Route
                          path="/admin/katu"
                          element={<Navigate to="/admin/mantenimiento?subsistema=katu" replace />}
                        />
                      </Route>
                      <Route element={<RequiereCapacidad capacidad="puedeDashboard" />}>
                        <Route path="/admin/dashboard" element={<Dashboard />} />
                      </Route>
                      <Route path="/katu" element={<KatuParaTi />} />
                      <Route path="/katu/tramites" element={<KatuTramites />} />
                      <Route path="/katu/packs" element={<KatuPacks />} />
                      <Route path="/katu/packs/:id" element={<KatuPackDetalle />} />
                      <Route path="/katu/servicio/:id" element={<KatuServicioDetalle />} />
                      <Route path="/katu/pack/:id" element={<KatuPackDetalle />} />
                      <Route path="/katu/comprobante/:id" element={<KatuComprobante />} />
                      <Route element={<RequiereCapacidad capacidad="puedeComprar" />}>
                        <Route path="/katu/carrito" element={<KatuCarrito />} />
                        <Route path="/katu/ticket/:codigo" element={<KatuTicket />} />
                        <Route path="/katu/mis-compras" element={<KatuMisCompras />} />
                      </Route>
                      <Route path="/kipu" element={<KipuCatalogo />} />
                      <Route path="/kipu/tramites/:id" element={<KipuTramiteDetalle />} />
                      <Route path="/kipu/mis-tramites" element={<KipuMisTramites />} />
                      <Route path="/kipu/solicitud/:id" element={<KipuSolicitudDetalle />} />
                      <Route element={<RequiereCapacidad capacidad="puedeAtenderKipu" />}>
                        <Route path="/kipu/bandeja" element={<KipuBandeja />} />
                      </Route>
                      <Route path="/kancha" element={<KanchaHome />} />
                      <Route path="/kancha/espacios" element={<KanchaEspacios />} />
                      <Route path="/kancha/reservas" element={<KanchaReservas />} />
                      <Route path="/kancha/reservas/:id" element={<KanchaReservaDetalle />} />
                      <Route path="/kancha/incidencias" element={<KanchaIncidencias />} />
                      <Route path="/kancha/incidencias/:id" element={<KanchaIncidenciaDetalle />} />
                      <Route element={<RequiereCapacidad capacidad="puedeAtenderKancha" />}>
                        <Route path="/kancha/bandeja" element={<KanchaBandeja />} />
                      </Route>
                    </Route>
                  </Route>
                  <Route path="*" element={<Navigate to="/" replace />} />
                </Routes>
              </ModuleTransitionProvider>
            </BrowserRouter>
          </TemaProvider>
        </NotificacionesProvider>
      </CarritoProvider>
    </AuthProvider>
  )
}

package pe.edu.unmsm.sayana.katu.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.domain.Comprobante;
import pe.edu.unmsm.sayana.hubidentity.domain.ComprobanteItem;
import pe.edu.unmsm.sayana.hubidentity.domain.Persona;
import pe.edu.unmsm.sayana.hubidentity.domain.TipoPersona;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.repository.ComprobanteItemRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.ComprobanteRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.hubidentity.service.ComprobantePdfService;
import pe.edu.unmsm.sayana.hubidentity.service.NotificacionService;
import pe.edu.unmsm.sayana.katu.domain.Carrito;
import pe.edu.unmsm.sayana.katu.domain.CarritoItem;
import pe.edu.unmsm.sayana.katu.domain.Orden;
import pe.edu.unmsm.sayana.katu.domain.OrdenItem;
import pe.edu.unmsm.sayana.katu.domain.Pago;
import pe.edu.unmsm.sayana.katu.domain.SerieKatu;
import pe.edu.unmsm.sayana.katu.domain.ServicioKatu;
import pe.edu.unmsm.sayana.katu.dto.ComprobanteDetalleResponse;
import pe.edu.unmsm.sayana.katu.dto.CrearOrdenRequest;
import pe.edu.unmsm.sayana.katu.dto.OrdenResponse;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitud;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitudEvento;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudEventoRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRepository;
import pe.edu.unmsm.sayana.katu.repository.OrdenRepository;
import pe.edu.unmsm.sayana.katu.repository.PagoRepository;
import pe.edu.unmsm.sayana.katu.repository.SerieKatuRepository;
import pe.edu.unmsm.sayana.katu.repository.ServicioKatuRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;

@Service
@RequiredArgsConstructor
public class OrdenService {

    private static final List<String> METODOS = List.of("YAPE", "PLIN", "TARJETA");
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final OrdenRepository ordenRepository;
    private final PagoRepository pagoRepository;
    private final SerieKatuRepository serieRepository;
    private final CarritoService carritoService;
    private final UsuarioRepository usuarioRepository;
    private final ComprobanteRepository comprobanteRepository;
    private final ComprobanteItemRepository comprobanteItemRepository;
    private final ComprobantePdfService comprobantePdfService;
    private final NotificacionService notificacionService;
    private final ServicioKatuRepository servicioRepository;
    private final KatuCatalogoService catalogoService;
    private final KipuSolicitudRepository solicitudKipuRepository;
    private final KipuSolicitudEventoRepository eventoKipuRepository;
    private final PagoVencimientoService pagoVencimientoService;

    @Value("${sayana.pago.vigencia-uso-dias:30}")
    private long vigenciaUsoDias;

    @Transactional
    public OrdenResponse crear(Long usuarioId, CrearOrdenRequest request) {
        Usuario usuario = usuario(usuarioId);
        Carrito carrito = carritoService.carritoEntidad(usuarioId);
        if (carrito.getItems().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "CARRITO_VACIO", "Tu carrito está vacío");
        }

        String tipo = request.tipoComprobante().trim().toUpperCase(Locale.ROOT);
        if (!tipo.equals("BOLETA") && !tipo.equals("FACTURA")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "TIPO_COMPROBANTE_INVALIDO", "Elige boleta o factura");
        }
        String docTipo = tipo.equals("FACTURA") ? "RUC" : "DNI";
        String docNumero = request.docNumero() == null ? "" : request.docNumero().replaceAll("\\D", "");
        if (tipo.equals("FACTURA")) {
            if (docNumero.length() != 11) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "DOC_INVALIDO", "El RUC debe tener 11 dígitos");
            }
            if (request.razonSocial() == null || request.razonSocial().isBlank()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "RAZON_SOCIAL_REQUERIDA", "Ingresa la razón social");
            }
        } else if (docNumero.length() != 8) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "DOC_INVALIDO", "El DNI debe tener 8 dígitos");
        }

        Orden orden = new Orden();
        orden.setUsuario(usuario);
        orden.setTipoComprobante(tipo);
        orden.setDocTipo(docTipo);
        orden.setDocNumero(docNumero);
        orden.setClienteNombre(clienteNombre(usuario));
        orden.setRazonSocial(tipo.equals("FACTURA") ? request.razonSocial().trim() : null);
        orden.setCodigo(codigo());
        orden.setObservacion("PAGO KATU: " + orden.getCodigo());
        orden.setCreadoEn(LocalDateTime.now());
        orden.setExpiraEn(LocalDateTime.now().plusHours(24));
        orden.setEstado("PENDIENTE");

        BigDecimal subtotal = BigDecimal.ZERO;
        for (CarritoItem item : carrito.getItems()) {
            OrdenItem detalle = new OrdenItem();
            detalle.setOrden(orden);
            detalle.setServicio(item.getServicio());
            detalle.setDescripcion(descripcion(item));
            detalle.setMedida("UNIDAD");
            detalle.setCantidad(item.getCantidad());
            detalle.setPrecioUnitario(item.getPrecioUnitario());
            BigDecimal importe = item.getPrecioUnitario().multiply(BigDecimal.valueOf(item.getCantidad()));
            detalle.setImporte(importe);
            subtotal = subtotal.add(importe);
            orden.getItems().add(detalle);
        }
        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        orden.setSubtotal(subtotal);
        orden.setIgv(BigDecimal.ZERO);
        orden.setTotal(subtotal);
        ordenRepository.save(orden);
        carritoService.vaciarEntidad(carrito);
        return aRespuesta(orden, null);
    }

    @Transactional
    public OrdenResponse crearDesdeKipu(Long usuarioId, Long solicitudId, Long servicioId) {
        KipuSolicitud solicitud = solicitudKipuRepository.findById(solicitudId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SOLICITUD_NO_ENCONTRADA",
                        "La solicitud no existe"));
        if (!solicitud.getUsuarioId().equals(usuarioId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "SIN_PERMISO", "No tienes acceso a esta solicitud");
        }
        if (solicitud.getOrdenId() != null) {
            Orden existente = ordenRepository.findById(solicitud.getOrdenId()).orElse(null);
            if (existente != null) {
                boolean vencida = "VENCIDA".equals(existente.getEstado())
                        || ("PENDIENTE".equals(existente.getEstado())
                                && existente.getExpiraEn().isBefore(LocalDateTime.now()));
                if (!vencida) {
                    return aRespuesta(existente, comprobanteId(existente, usuarioId));
                }
                existente.setEstado("VENCIDA");
                ordenRepository.save(existente);
            }
        }
        Usuario usuario = usuario(usuarioId);
        ServicioKatu servicio = servicioRepository.findById(servicioId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SERVICIO_NO_ENCONTRADO",
                        "El servicio de la tasa no existe"));
        Persona persona = usuario.getPersona();
        boolean juridica = persona != null && persona.getTipo() == TipoPersona.JURIDICA;
        String docNumero = persona == null || persona.getNumeroDocumento() == null
                ? ""
                : persona.getNumeroDocumento().replaceAll("\\D", "");
        if (juridica && docNumero.length() != 11) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "DOC_INVALIDO",
                    "El usuario necesita un RUC válido para la factura");
        }
        if (!juridica && docNumero.length() != 8) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "DOC_INVALIDO",
                    "El usuario necesita un DNI válido para la boleta");
        }
        BigDecimal precio = catalogoService.precioPara(servicio, usuario, solicitud.getFacultadCodigo());
        if (precio == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "TASA_NO_DISPONIBLE",
                    "La tasa del trámite no está disponible");
        }

        Orden orden = new Orden();
        orden.setUsuario(usuario);
        orden.setTipoComprobante(juridica ? "FACTURA" : "BOLETA");
        orden.setDocTipo(juridica ? "RUC" : "DNI");
        orden.setDocNumero(docNumero);
        orden.setClienteNombre(clienteNombre(usuario));
        orden.setRazonSocial(juridica && persona != null ? persona.getRazonSocial() : null);
        orden.setCodigo(codigo());
        orden.setObservacion("PAGO KIPU: " + solicitud.getCodigo());
        orden.setReferenciaTipo("KIPU_SOLICITUD");
        orden.setReferenciaId(solicitudId);
        orden.setCreadoEn(LocalDateTime.now());
        orden.setExpiraEn(LocalDateTime.now().plusHours(24));
        orden.setEstado("PENDIENTE");
        orden.setSubtotal(precio.setScale(2, RoundingMode.HALF_UP));
        orden.setIgv(BigDecimal.ZERO);
        orden.setTotal(precio.setScale(2, RoundingMode.HALF_UP));

        OrdenItem item = new OrdenItem();
        item.setOrden(orden);
        item.setServicio(servicio);
        item.setDescripcion(servicio.getNombre());
        item.setMedida("UNIDAD");
        item.setCantidad(1);
        item.setPrecioUnitario(precio);
        item.setImporte(precio);
        orden.getItems().add(item);

        ordenRepository.save(orden);
        return aRespuesta(orden, null);
    }

    @Transactional
    public void validarPagoVigente(KipuSolicitud solicitud) {
        if (!"PAGADO".equals(solicitud.getPagoEstado())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PAGO_PENDIENTE",
                    "La tasa del trámite aún no está pagada");
        }
        Orden orden = solicitud.getOrdenId() == null ? null
                : ordenRepository.findById(solicitud.getOrdenId()).orElse(null);
        if (orden == null || !"PAGADA".equals(orden.getEstado())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PAGO_PENDIENTE",
                    "La tasa del trámite aún no está pagada");
        }
        if (orden.getVigenteHasta() != null && orden.getVigenteHasta().isBefore(LocalDateTime.now())) {
            pagoVencimientoService.vencer(solicitud.getId(), orden.getId(), null);
            throw new ApiException(HttpStatus.BAD_REQUEST, "PAGO_VENCIDO",
                    "El pago de la tasa venció; genera una nueva orden");
        }
    }

    @Transactional
    public void aplicarPagoKipu(KipuSolicitud solicitud) {
        if (!"PAGADO".equals(solicitud.getPagoEstado())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PAGO_PENDIENTE",
                    "La tasa del trámite aún no está pagada");
        }
        Orden orden = solicitud.getOrdenId() == null ? null
                : ordenRepository.findById(solicitud.getOrdenId()).orElse(null);
        if (orden == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PAGO_PENDIENTE",
                    "La tasa del trámite aún no está pagada");
        }
        if ("USADA".equals(orden.getEstado())) {
            solicitud.setPagoEstado("USADO");
            solicitudKipuRepository.save(solicitud);
            return;
        }
        if (!"PAGADA".equals(orden.getEstado())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PAGO_PENDIENTE",
                    "La tasa del trámite aún no está pagada");
        }
        if (orden.getVigenteHasta() != null && orden.getVigenteHasta().isBefore(LocalDateTime.now())) {
            pagoVencimientoService.vencer(solicitud.getId(), orden.getId(), null);
            throw new ApiException(HttpStatus.BAD_REQUEST, "PAGO_VENCIDO",
                    "El pago de la tasa venció; genera una nueva orden");
        }
        orden.setEstado("USADA");
        orden.setUsadoEn(LocalDateTime.now());
        ordenRepository.save(orden);
        solicitud.setPagoEstado("USADO");
        solicitudKipuRepository.save(solicitud);

        KipuSolicitudEvento evento = new KipuSolicitudEvento();
        evento.setSolicitudId(solicitud.getId());
        evento.setEstado("PAGO");
        evento.setDescripcion("Pago aplicado al trámite: " + orden.getCodigo());
        evento.setActorId(solicitud.getUsuarioId());
        eventoKipuRepository.save(evento);
        notificacionService.registrarEvento(solicitud.getUsuarioId(), "KIPU", "PAGO_APLICADO",
                "El pago de la tasa de tu solicitud " + solicitud.getCodigo() + " fue aplicado.",
                "SOLICITUD", solicitud.getId());
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> listar(Long usuarioId) {
        return ordenRepository.findByUsuarioIdOrderByCreadoEnDesc(usuarioId).stream()
                .map(orden -> aRespuesta(orden, comprobanteId(orden, usuarioId)))
                .toList();
    }

    @Transactional(readOnly = true)
    public OrdenResponse obtener(Long usuarioId, String codigo) {
        Orden orden = ordenRepository.findByCodigoAndUsuarioId(codigo, usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ORDEN_NO_ENCONTRADA", "La orden no existe"));
        return aRespuesta(orden, comprobanteId(orden, usuarioId));
    }

    @Transactional
    public OrdenResponse pagar(Long usuarioId, String codigo, String metodo) {
        Orden orden = ordenRepository.findByCodigoAndUsuarioId(codigo, usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ORDEN_NO_ENCONTRADA", "La orden no existe"));
        if ("PAGADA".equals(orden.getEstado())) {
            return aRespuesta(orden, comprobanteId(orden, usuarioId));
        }
        if (!"PENDIENTE".equals(orden.getEstado())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ORDEN_NO_PAGABLE", "La orden no está pendiente de pago");
        }
        if (orden.getExpiraEn().isBefore(LocalDateTime.now())) {
            orden.setEstado("VENCIDA");
            ordenRepository.save(orden);
            throw new ApiException(HttpStatus.BAD_REQUEST, "ORDEN_VENCIDA", "El ticket expiró; genera uno nuevo");
        }
        String metodoLimpio = metodo == null || metodo.isBlank() ? "TARJETA" : metodo.trim().toUpperCase(Locale.ROOT);
        if (!METODOS.contains(metodoLimpio)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "METODO_INVALIDO", "Método de pago no válido");
        }

        Pago pago = new Pago();
        pago.setOrdenId(orden.getId());
        pago.setMetodo(metodoLimpio);
        pago.setReferencia(referencia(metodoLimpio));
        pago.setPagadoEn(LocalDateTime.now());
        pagoRepository.save(pago);

        orden.setEstado("PAGADA");
        orden.setPagadoEn(LocalDateTime.now());
        orden.setVigenteHasta(LocalDateTime.now().plusDays(vigenciaUsoDias));
        ordenRepository.save(orden);

        Comprobante comprobante = emitirComprobante(orden);
        notificacionService.registrarEvento(usuarioId, "KATU", "PAGO",
                "Pago confirmado: " + comprobante.getTipo() + " " + comprobante.getSerie() + "-"
                        + comprobante.getNumero() + " por S/ "
                        + orden.getTotal().setScale(2, RoundingMode.HALF_UP).toPlainString() + ".",
                "COMPROBANTE", comprobante.getId());
        solicitudKipuRepository.findByOrdenId(orden.getId()).ifPresent(solicitud -> {
            solicitud.setPagoEstado("PAGADO");
            solicitud.setComprobanteId(comprobante.getId());
            solicitudKipuRepository.save(solicitud);
            KipuSolicitudEvento evento = new KipuSolicitudEvento();
            evento.setSolicitudId(solicitud.getId());
            evento.setEstado("PAGO");
            evento.setDescripcion("Pago de tasa confirmado: " + orden.getCodigo());
            evento.setActorId(usuarioId);
            eventoKipuRepository.save(evento);
            notificacionService.registrarEvento(solicitud.getUsuarioId(), "KIPU", "PAGO",
                    "El pago de la tasa de tu solicitud " + solicitud.getCodigo() + " fue confirmado.",
                    "SOLICITUD", solicitud.getId());
            for (Long staffId : usuarioRepository.idsStaffFacultad(solicitud.getFacultadCodigo())) {
                if (!staffId.equals(solicitud.getUsuarioId())) {
                    notificacionService.registrarEvento(staffId, "KIPU", "SOLICITUD_PAGADA",
                            "La solicitud " + solicitud.getCodigo() + " ya está pagada y lista para atención.",
                            "SOLICITUD", solicitud.getId());
                }
            }
        });
        return aRespuesta(orden, comprobante.getId());
    }

    @Transactional(readOnly = true)
    public ComprobanteDetalleResponse comprobanteDetalle(Long usuarioId, Long comprobanteId) {
        Comprobante comprobante = comprobante(usuarioId, comprobanteId);
        List<ComprobanteDetalleResponse.ItemComprobanteResponse> items = comprobanteItemRepository
                .findByComprobanteIdOrderByIdAsc(comprobanteId).stream()
                .map(item -> new ComprobanteDetalleResponse.ItemComprobanteResponse(
                        item.getMedida(), item.getCantidad(), item.getDescripcion(),
                        item.getPrecioUnitario(), item.getImporte()))
                .toList();
        return new ComprobanteDetalleResponse(
                comprobante.getId(), comprobante.getTipo(), comprobante.getSerie(), comprobante.getNumero(),
                comprobante.getClienteNombre(), comprobante.getDocTipo(), comprobante.getDocNumero(),
                comprobante.getRazonSocial(), comprobante.getObservacion(), comprobante.getUnidad(),
                comprobante.getSubtotal(), comprobante.getIgv(), comprobante.getTotal(), comprobante.getMoneda(),
                comprobante.getEstado(), comprobante.getEmitidoEn(), items);
    }

    @Transactional(readOnly = true)
    public byte[] comprobantePdf(Long usuarioId, Long comprobanteId) {
        Comprobante comprobante = comprobante(usuarioId, comprobanteId);
        List<ComprobanteItem> items = comprobanteItemRepository.findByComprobanteIdOrderByIdAsc(comprobanteId);
        return comprobantePdfService.generar(comprobante, items);
    }

    private Comprobante comprobante(Long usuarioId, Long comprobanteId) {
        return comprobanteRepository.findByIdAndUsuarioId(comprobanteId, usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "COMPROBANTE_NO_ENCONTRADO",
                        "El comprobante no existe"));
    }

    private Comprobante emitirComprobante(Orden orden) {
        String tipo = orden.getTipoComprobante();
        String serie = tipo.equals("FACTURA") ? "F061" : "B061";
        SerieKatu contador = serieRepository.findByTipoAndSerie(tipo, serie)
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "SERIE_NO_CONFIGURADA",
                        "La serie del comprobante no está configurada"));
        int siguiente = contador.getUltimoNumero() + 1;
        contador.setUltimoNumero(siguiente);
        serieRepository.save(contador);

        Comprobante comprobante = new Comprobante();
        comprobante.setUsuario(orden.getUsuario());
        comprobante.setOrdenId(orden.getId());
        comprobante.setTipo(tipo);
        comprobante.setSerie(serie);
        comprobante.setNumero(String.format("%09d", siguiente));
        comprobante.setConcepto("Compra Katu " + orden.getCodigo());
        comprobante.setSubsistema("KATU");
        comprobante.setMonto(orden.getTotal());
        comprobante.setMoneda(orden.getMoneda());
        comprobante.setEstado("EMITIDO");
        comprobante.setEmitidoEn(LocalDateTime.now());
        comprobante.setClienteNombre(orden.getClienteNombre());
        comprobante.setDocTipo(orden.getDocTipo());
        comprobante.setDocNumero(orden.getDocNumero());
        comprobante.setRazonSocial(orden.getRazonSocial());
        comprobante.setObservacion(orden.getObservacion());
        comprobante.setSubtotal(orden.getSubtotal());
        comprobante.setIgv(orden.getIgv());
        comprobante.setTotal(orden.getTotal());
        comprobante.setUnidad(unidad(orden.getUsuario()));
        comprobanteRepository.save(comprobante);

        for (OrdenItem item : orden.getItems()) {
            ComprobanteItem detalle = new ComprobanteItem();
            detalle.setComprobanteId(comprobante.getId());
            detalle.setMedida(item.getMedida());
            detalle.setCantidad(item.getCantidad());
            detalle.setDescripcion(item.getDescripcion());
            detalle.setPrecioUnitario(item.getPrecioUnitario());
            detalle.setImporte(item.getImporte());
            comprobanteItemRepository.save(detalle);
        }
        return comprobante;
    }

    private Long comprobanteId(Orden orden, Long usuarioId) {
        if (!"PAGADA".equals(orden.getEstado())) {
            return null;
        }
        return comprobanteRepository.findByOrdenIdAndUsuarioId(orden.getId(), usuarioId)
                .map(Comprobante::getId)
                .orElse(null);
    }

    private Usuario usuario(Long usuarioId) {
        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USUARIO_NO_ENCONTRADO", "El usuario no existe"));
    }

    private String descripcion(CarritoItem item) {
        if (item.getServicio() != null) {
            return item.getServicio().getNombre();
        }
        return "Pack: " + item.getPack().getNombre();
    }

    private String clienteNombre(Usuario usuario) {
        Persona persona = usuario.getPersona();
        if (persona.getRazonSocial() != null && !persona.getRazonSocial().isBlank()) {
            return persona.getRazonSocial();
        }
        return String.join(" ",
                        texto(persona.getNombres()),
                        texto(persona.getApellidoPaterno()),
                        texto(persona.getApellidoMaterno()))
                .replaceAll("\\s+", " ").trim();
    }

    private String unidad(Usuario usuario) {
        return usuario.getFacultad() == null || usuario.getFacultad().isBlank()
                ? "PUBLICO GENERAL"
                : usuario.getFacultad();
    }

    private String texto(String valor) {
        return valor == null ? "" : valor;
    }

    private String codigo() {
        for (int intento = 0; intento < 10; intento++) {
            StringBuilder codigo = new StringBuilder("P");
            for (int i = 0; i < 7; i++) {
                codigo.append(ALFABETO.charAt(RANDOM.nextInt(ALFABETO.length())));
            }
            codigo.append('-').append(ALFABETO.charAt(RANDOM.nextInt(ALFABETO.length())))
                    .append(ALFABETO.charAt(RANDOM.nextInt(ALFABETO.length())));
            if (!ordenRepository.existsByCodigo(codigo.toString())) {
                return codigo.toString();
            }
        }
        return "P" + System.nanoTime() % 10000000L + "-00";
    }

    private String referencia(String metodo) {
        return metodo.substring(0, 2) + "-" + Long.toString(Math.abs(RANDOM.nextLong()) % 1_000_000_000L);
    }

    private OrdenResponse aRespuesta(Orden orden, Long comprobanteId) {
        List<OrdenResponse.ItemOrdenResponse> items = orden.getItems().stream()
                .map(item -> new OrdenResponse.ItemOrdenResponse(
                        item.getDescripcion(), item.getMedida(), item.getCantidad(),
                        item.getPrecioUnitario(), item.getImporte()))
                .toList();
        return new OrdenResponse(
                orden.getId(), orden.getCodigo(), orden.getEstado(), orden.getTipoComprobante(),
                orden.getDocTipo(), orden.getDocNumero(), orden.getClienteNombre(), orden.getRazonSocial(),
                orden.getSubtotal(), orden.getIgv(), orden.getTotal(), orden.getMoneda(), orden.getObservacion(),
                orden.getCreadoEn(), orden.getExpiraEn(), orden.getPagadoEn(), orden.getVigenteHasta(),
                orden.getUsadoEn(), orden.getReembolsadoEn(), comprobanteId,
                orden.getReferenciaTipo(), orden.getReferenciaId(), items);
    }
}

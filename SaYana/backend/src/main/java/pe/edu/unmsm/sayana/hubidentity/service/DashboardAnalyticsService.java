package pe.edu.unmsm.sayana.hubidentity.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.domain.Facultad;
import pe.edu.unmsm.sayana.hubidentity.domain.PerfilInstitucional;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardAnalyticsResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardAnalyticsResponse.General;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardAnalyticsResponse.Kancha;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardAnalyticsResponse.Katu;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardAnalyticsResponse.Kipu;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardAnalyticsResponse.MetodoPago;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardAnalyticsResponse.Ranking;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardAnalyticsResponse.SerieDia;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardAnalyticsResponse.SerieMonto;
import pe.edu.unmsm.sayana.hubidentity.repository.ComprobanteRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.FacultadRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.NotificacionRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.PersonaRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.SesionRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.kancha.domain.KanchaCategoriaIncidencia;
import pe.edu.unmsm.sayana.kancha.domain.KanchaEspacio;
import pe.edu.unmsm.sayana.kancha.domain.KanchaIncidencia;
import pe.edu.unmsm.sayana.kancha.domain.KanchaReserva;
import pe.edu.unmsm.sayana.kancha.repository.KanchaCategoriaIncidenciaRepository;
import pe.edu.unmsm.sayana.kancha.repository.KanchaEspacioRepository;
import pe.edu.unmsm.sayana.kancha.repository.KanchaIncidenciaRepository;
import pe.edu.unmsm.sayana.kancha.repository.KanchaReservaRepository;
import pe.edu.unmsm.sayana.katu.domain.Orden;
import pe.edu.unmsm.sayana.katu.domain.OrdenItem;
import pe.edu.unmsm.sayana.katu.domain.Pago;
import pe.edu.unmsm.sayana.katu.repository.OrdenRepository;
import pe.edu.unmsm.sayana.katu.repository.PagoRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitud;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramite;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramiteRepository;
import pe.edu.unmsm.sayana.shared.resenas.domain.Resena;
import pe.edu.unmsm.sayana.shared.resenas.repository.ResenaRepository;
import pe.edu.unmsm.sayana.shared.security.PermisoService;

@Service
@RequiredArgsConstructor
public class DashboardAnalyticsService {

    private static final Set<String> ORDEN_PAGADA = Set.of("PAGADA", "USADA");
    private static final Set<String> INCIDENCIA_ABIERTA = Set.of("REPORTADO", "ASIGNADO", "EN_ATENCION");
    private static final Set<String> INCIDENCIA_RESUELTA = Set.of("RESUELTO", "CERRADO");
    private static final Set<String> SOLICITUD_PENDIENTE = Set.of("REGISTRADO", "EN_REVISION", "CORREGIDO", "DERIVADO");
    private static final Set<String> SOLICITUD_CERRADA = Set.of("APROBADO", "RECHAZADO");

    private final UsuarioRepository usuarioRepository;
    private final PersonaRepository personaRepository;
    private final SesionRepository sesionRepository;
    private final NotificacionRepository notificacionRepository;
    private final ComprobanteRepository comprobanteRepository;
    private final FacultadRepository facultadRepository;
    private final OrdenRepository ordenRepository;
    private final PagoRepository pagoRepository;
    private final KipuSolicitudRepository solicitudRepository;
    private final KipuTramiteRepository tramiteRepository;
    private final KanchaEspacioRepository espacioRepository;
    private final KanchaReservaRepository reservaRepository;
    private final KanchaIncidenciaRepository incidenciaRepository;
    private final KanchaCategoriaIncidenciaRepository categoriaRepository;
    private final ResenaRepository resenaRepository;
    private final PermisoService permisoService;

    @Transactional(readOnly = true)
    public DashboardAnalyticsResponse resumen(Long actorId, LocalDate desde, LocalDate hasta,
                                               String facultadSolicitada) {
        String facultad = permisoService.facultadEfectiva(actorId, facultadSolicitada);
        LocalDateTime inicio = desde.atStartOfDay();
        LocalDateTime fin = hasta.plusDays(1).atStartOfDay();
        String facultadNombre = facultad == null ? "Todas las facultades"
                : facultadRepository.findByCodigo(facultad).map(Facultad::getNombre).orElse(facultad);

        return new DashboardAnalyticsResponse(desde, hasta, facultad, facultadNombre,
                general(facultad, inicio, fin), katu(facultad, inicio, fin),
                kipu(facultad, inicio, fin), kancha(facultad, inicio, fin));
    }

    private General general(String facultad, LocalDateTime inicio, LocalDateTime fin) {
        long total = facultad == null ? usuarioRepository.count()
                : usuarioRepository.countByUnidepCodigo(facultad);
        long activos = facultad == null ? usuarioRepository.countByActivoTrue()
                : usuarioRepository.countByUnidepCodigoAndActivoTrue(facultad);
        long naturales = facultad == null ? personaRepository.countByTipo(
                pe.edu.unmsm.sayana.hubidentity.domain.TipoPersona.NATURAL) : 0;
        long juridicas = facultad == null ? personaRepository.countByTipo(
                pe.edu.unmsm.sayana.hubidentity.domain.TipoPersona.JURIDICA) : 0;
        Map<String, Long> porPerfil = new LinkedHashMap<>();
        for (PerfilInstitucional perfil : PerfilInstitucional.values()) {
            porPerfil.put(perfil.name(), 0L);
        }
        List<Object[]> perfiles = facultad == null ? usuarioRepository.contarPorPerfil()
                : usuarioRepository.contarPorPerfilPorFacultad(facultad);
        for (Object[] fila : perfiles) {
            porPerfil.put(((PerfilInstitucional) fila[0]).name(), (Long) fila[1]);
        }
        if (facultad != null) {
            for (Object[] fila : usuarioRepository.contarPersonasPorTipoPorFacultad(facultad)) {
                if (fila[0] == pe.edu.unmsm.sayana.hubidentity.domain.TipoPersona.NATURAL) {
                    naturales = (Long) fila[1];
                } else if (fila[0] == pe.edu.unmsm.sayana.hubidentity.domain.TipoPersona.JURIDICA) {
                    juridicas = (Long) fila[1];
                }
            }
        }
        long nuevos = usuarioRepository.findAll().stream()
                .filter(u -> facultad == null || facultad.equals(u.getUnidepCodigo()))
                .filter(u -> dentro(u.getCreadoEn(), inicio, fin))
                .count();
        long sesiones = facultad == null ? sesionRepository.countByEmitidoEnBetween(inicio, fin)
                : sesionRepository.countByFacultadEntre(facultad, inicio, fin);
        long notificaciones = facultad == null
                ? notificacionRepository.countByCreadoEnBetween(inicio, fin)
                : notificacionRepository.countByFacultadEntre(facultad, inicio, fin);
        long comprobantes = facultad == null
                ? comprobanteRepository.countByEmitidoEnBetween(inicio, fin)
                : comprobanteRepository.countByFacultadEntre(facultad, inicio, fin);
        BigDecimal monto = facultad == null
                ? comprobanteRepository.sumarMontoEntre(inicio, fin)
                : comprobanteRepository.sumarMontoEntreFacultad(facultad, inicio, fin);
        return new General(total, activos, nuevos, naturales, juridicas, sesiones, notificaciones,
                comprobantes, monto == null ? BigDecimal.ZERO : monto, porPerfil);
    }

    private Katu katu(String facultad, LocalDateTime inicio, LocalDateTime fin) {
        List<Orden> ordenes = ordenRepository.findAll().stream()
                .filter(o -> facultad == null || facultad.equals(o.getUsuario().getUnidepCodigo()))
                .filter(o -> dentro(o.getCreadoEn(), inicio, fin))
                .toList();
        List<Orden> pagadas = ordenes.stream().filter(o -> ORDEN_PAGADA.contains(o.getEstado())).toList();
        long pendientes = ordenes.stream().filter(o -> "PENDIENTE".equals(o.getEstado())).count();
        long vencidas = ordenes.stream().filter(o -> "VENCIDA".equals(o.getEstado())).count();
        long reembolsos = ordenes.stream()
                .filter(o -> Set.of("REEMBOLSO_PENDIENTE", "REEMBOLSADA").contains(o.getEstado())).count();
        BigDecimal ingresos = pagadas.stream().map(Orden::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal ticket = pagadas.isEmpty() ? BigDecimal.ZERO
                : ingresos.divide(BigDecimal.valueOf(pagadas.size()), 2, RoundingMode.HALF_UP);
        double tasa = ordenes.isEmpty() ? 0 : redondear(pagadas.size() * 100.0 / ordenes.size());

        Map<String, Long> porEstado = contar(ordenes, Orden::getEstado);
        Map<Long, Orden> ordenPorId = ordenes.stream().collect(Collectors.toMap(Orden::getId, Function.identity()));
        Map<String, Long> metodoCantidad = new LinkedHashMap<>();
        Map<String, BigDecimal> metodoMonto = new HashMap<>();
        for (Pago pago : pagoRepository.findAll()) {
            Orden orden = ordenPorId.get(pago.getOrdenId());
            if (orden == null || !ORDEN_PAGADA.contains(orden.getEstado())
                    || !dentro(pago.getPagadoEn(), inicio, fin)) {
                continue;
            }
            metodoCantidad.merge(pago.getMetodo(), 1L, Long::sum);
            metodoMonto.merge(pago.getMetodo(), orden.getTotal(), BigDecimal::add);
        }
        List<MetodoPago> porMetodo = metodoCantidad.entrySet().stream()
                .map(e -> new MetodoPago(e.getKey(), e.getValue(),
                        metodoMonto.getOrDefault(e.getKey(), BigDecimal.ZERO)))
                .sorted(Comparator.comparingLong(MetodoPago::cantidad).reversed())
                .toList();

        Map<String, long[]> servicios = new LinkedHashMap<>();
        Map<String, BigDecimal> montosServicio = new HashMap<>();
        for (Orden orden : pagadas) {
            for (OrdenItem item : orden.getItems()) {
                String nombre = item.getDescripcion() == null ? "Sin servicio" : item.getDescripcion();
                long[] cantidad = servicios.computeIfAbsent(nombre, k -> new long[1]);
                cantidad[0] += item.getCantidad();
                montosServicio.merge(nombre, item.getImporte(), BigDecimal::add);
            }
        }
        List<Ranking> topServicios = servicios.entrySet().stream()
                .map(e -> new Ranking(e.getKey(), e.getValue()[0], montosServicio.getOrDefault(e.getKey(), BigDecimal.ZERO)))
                .sorted(Comparator.comparingLong(Ranking::cantidad).reversed())
                .limit(6).toList();

        List<LocalDate> dias = dias(inicio.toLocalDate(), fin.toLocalDate().minusDays(1));
        Map<LocalDate, BigDecimal> porDia = new HashMap<>();
        for (Orden orden : pagadas) {
            LocalDateTime referencia = orden.getPagadoEn() == null ? orden.getCreadoEn() : orden.getPagadoEn();
            if (referencia != null && !referencia.toLocalDate().isBefore(inicio.toLocalDate())
                    && referencia.toLocalDate().isBefore(fin.toLocalDate())) {
                porDia.merge(referencia.toLocalDate(), orden.getTotal(), BigDecimal::add);
            }
        }
        List<SerieMonto> serie = dias.stream()
                .map(d -> new SerieMonto(d, porDia.getOrDefault(d, BigDecimal.ZERO))).toList();

        return new Katu(ordenes.size(), pagadas.size(), pendientes, vencidas, reembolsos,
                ingresos, ticket, tasa, porEstado, porMetodo, topServicios, serie);
    }

    private Kipu kipu(String facultad, LocalDateTime inicio, LocalDateTime fin) {
        List<KipuSolicitud> solicitudes = facultad == null
                ? solicitudRepository.findByCreadoEnBetween(inicio, fin)
                : solicitudRepository.findByFacultadCodigoAndCreadoEnBetween(facultad, inicio, fin);
        long pendientes = solicitudes.stream().filter(s -> SOLICITUD_PENDIENTE.contains(s.getEstado())).count();
        long observadas = solicitudes.stream().filter(s -> "OBSERVADO".equals(s.getEstado())).count();
        long aprobadas = solicitudes.stream().filter(s -> "APROBADO".equals(s.getEstado())).count();
        long rechazadas = solicitudes.stream().filter(s -> "RECHAZADO".equals(s.getEstado())).count();
        long vencidas = solicitudes.stream()
                .filter(s -> s.getFechaLimite() != null && s.getFechaLimite().isBefore(LocalDate.now()))
                .filter(s -> SOLICITUD_PENDIENTE.contains(s.getEstado())).count();
        List<KipuSolicitud> cerradas = solicitudes.stream()
                .filter(s -> SOLICITUD_CERRADA.contains(s.getEstado())).toList();
        double promedio = cerradas.stream()
                .filter(s -> s.getCreadoEn() != null && s.getActualizadoEn() != null)
                .mapToLong(s -> Duration.between(s.getCreadoEn(), s.getActualizadoEn()).toMinutes())
                .average().orElse(0);
        double tasaAprobacion = aprobadas + rechazadas == 0 ? 0
                : redondear(aprobadas * 100.0 / (aprobadas + rechazadas));
        long enPlazo = cerradas.stream()
                .filter(s -> s.getFechaLimite() != null && s.getActualizadoEn() != null)
                .filter(s -> !s.getActualizadoEn().toLocalDate().isAfter(s.getFechaLimite())).count();
        double sla = cerradas.isEmpty() ? 0 : redondear(enPlazo * 100.0 / cerradas.size());
        long pagos = solicitudes.stream()
                .filter(s -> Set.of("PAGADO", "USADO").contains(s.getPagoEstado())).count();

        Map<String, Long> porEstado = contar(solicitudes, KipuSolicitud::getEstado);
        Map<Long, String> tramites = tramiteRepository.findAll().stream()
                .collect(Collectors.toMap(KipuTramite::getId, KipuTramite::getNombre));
        Map<String, long[]> agrupado = new LinkedHashMap<>();
        for (KipuSolicitud solicitud : solicitudes) {
            String nombre = tramites.getOrDefault(solicitud.getTramiteId(), "Trámite " + solicitud.getTramiteId());
            agrupado.computeIfAbsent(nombre, k -> new long[1])[0]++;
        }
        List<Ranking> topTramites = agrupado.entrySet().stream()
                .map(e -> new Ranking(e.getKey(), e.getValue()[0], BigDecimal.ZERO))
                .sorted(Comparator.comparingLong(Ranking::cantidad).reversed())
                .limit(6).toList();
        List<LocalDate> dias = dias(inicio.toLocalDate(), fin.toLocalDate().minusDays(1));
        Map<LocalDate, Long> porDia = new HashMap<>();
        for (KipuSolicitud solicitud : solicitudes) {
            if (solicitud.getCreadoEn() != null) {
                porDia.merge(solicitud.getCreadoEn().toLocalDate(), 1L, Long::sum);
            }
        }
        List<SerieDia> serie = dias.stream().map(d -> new SerieDia(d, porDia.getOrDefault(d, 0L))).toList();

        List<Resena> resenasKipu = resenasDe("KIPU", facultad, inicio, fin);
        return new Kipu(solicitudes.size(), pendientes, observadas, aprobadas, rechazadas, vencidas,
                redondear(promedio / 1440.0), tasaAprobacion, sla, pagos,
                resenasKipu.size(), promedioResenas(resenasKipu), distribucionResenas(resenasKipu),
                porEstado, topTramites, serie);
    }

    private Kancha kancha(String facultad, LocalDateTime inicio, LocalDateTime fin) {
        List<KanchaEspacio> espacios = espacioRepository.findAll().stream()
                .filter(e -> facultad == null || facultad.equals(e.getFacultadCodigo())).toList();
        List<KanchaReserva> reservas = reservaRepository.findAll().stream()
                .filter(r -> facultad == null || facultad.equals(r.getFacultadCodigo()))
                .filter(r -> dentro(r.getCreadoEn(), inicio, fin)).toList();
        List<KanchaIncidencia> incidencias = incidenciaRepository.findAll().stream()
                .filter(i -> facultad == null || facultad.equals(i.getFacultadCodigo()))
                .filter(i -> dentro(i.getCreadoEn(), inicio, fin)).toList();
        Map<Long, String> espacioNombre = espacios.stream()
                .collect(Collectors.toMap(KanchaEspacio::getId, KanchaEspacio::getNombre));
        Map<Long, String> categoriaNombre = categoriaRepository.findAll().stream()
                .collect(Collectors.toMap(KanchaCategoriaIncidencia::getId, KanchaCategoriaIncidencia::getNombre));

        long aprobadas = reservas.stream().filter(r -> "APROBADA".equals(r.getEstado())).count();
        long pendientes = reservas.stream().filter(r -> "PENDIENTE".equals(r.getEstado())).count();
        long rechazadas = reservas.stream().filter(r -> "RECHAZADA".equals(r.getEstado())).count();
        long canceladas = reservas.stream().filter(r -> "CANCELADA".equals(r.getEstado())).count();
        long horas = Math.round(reservas.stream().filter(r -> "APROBADA".equals(r.getEstado()))
                .mapToLong(r -> Math.max(0, Duration.between(r.getInicio(), r.getFin()).toMinutes()))
                .sum() / 60.0);
        BigDecimal ingresos = reservas.stream().filter(r -> "APROBADA".equals(r.getEstado()))
                .map(KanchaReserva::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        long diasRango = Math.max(1, ChronoUnit.DAYS.between(inicio.toLocalDate(), fin.toLocalDate()) + 1);
        long capacidadHoras = espacios.stream().filter(KanchaEspacio::isActivo).count() * diasRango * 8;
        double ocupacion = capacidadHoras == 0 ? 0 : redondear(Math.min(100, horas * 100.0 / capacidadHoras));

        long abiertas = incidencias.stream().filter(i -> INCIDENCIA_ABIERTA.contains(i.getEstado())).count();
        long resueltas = incidencias.stream().filter(i -> INCIDENCIA_RESUELTA.contains(i.getEstado())).count();
        long vencidas = incidencias.stream()
                .filter(i -> INCIDENCIA_ABIERTA.contains(i.getEstado()))
                .filter(i -> i.getFechaLimite() != null && i.getFechaLimite().isBefore(LocalDate.now())).count();
        List<KanchaIncidencia> cerradas = incidencias.stream()
                .filter(i -> INCIDENCIA_RESUELTA.contains(i.getEstado())).toList();
        double promedio = cerradas.stream()
                .filter(i -> i.getCreadoEn() != null && i.getActualizadoEn() != null)
                .mapToLong(i -> Duration.between(i.getCreadoEn(), i.getActualizadoEn()).toMinutes())
                .average().orElse(0);
        long enPlazo = cerradas.stream()
                .filter(i -> i.getFechaLimite() != null && i.getActualizadoEn() != null)
                .filter(i -> !i.getActualizadoEn().toLocalDate().isAfter(i.getFechaLimite())).count();
        double sla = cerradas.isEmpty() ? 0 : redondear(enPlazo * 100.0 / cerradas.size());

        Map<String, Long> reservasPorEstado = contar(reservas, KanchaReserva::getEstado);
        Map<String, Long> incidenciasPorEstado = contar(incidencias, KanchaIncidencia::getEstado);
        Map<String, long[]> espaciosTop = new LinkedHashMap<>();
        Map<String, BigDecimal> montoEspacio = new HashMap<>();
        for (KanchaReserva reserva : reservas) {
            if (!"APROBADA".equals(reserva.getEstado())) {
                continue;
            }
            String nombre = espacioNombre.getOrDefault(reserva.getEspacioId(), "Espacio " + reserva.getEspacioId());
            espaciosTop.computeIfAbsent(nombre, k -> new long[1])[0]++;
            montoEspacio.merge(nombre, reserva.getTotal(), BigDecimal::add);
        }
        List<Ranking> topEspacios = espaciosTop.entrySet().stream()
                .map(e -> new Ranking(e.getKey(), e.getValue()[0], montoEspacio.getOrDefault(e.getKey(), BigDecimal.ZERO)))
                .sorted(Comparator.comparingLong(Ranking::cantidad).reversed())
                .limit(6).toList();
        Map<String, long[]> categorias = new LinkedHashMap<>();
        for (KanchaIncidencia incidencia : incidencias) {
            String nombre = categoriaNombre.getOrDefault(incidencia.getCategoriaId(), "Otros");
            categorias.computeIfAbsent(nombre, k -> new long[1])[0]++;
        }
        List<Ranking> categoriasTop = categorias.entrySet().stream()
                .map(e -> new Ranking(e.getKey(), e.getValue()[0], BigDecimal.ZERO))
                .sorted(Comparator.comparingLong(Ranking::cantidad).reversed())
                .limit(6).toList();
        List<LocalDate> dias = dias(inicio.toLocalDate(), fin.toLocalDate().minusDays(1));
        Map<LocalDate, Long> reservasDia = new HashMap<>();
        Map<LocalDate, Long> incidenciasDia = new HashMap<>();
        for (KanchaReserva reserva : reservas) {
            if (reserva.getCreadoEn() != null) {
                reservasDia.merge(reserva.getCreadoEn().toLocalDate(), 1L, Long::sum);
            }
        }
        for (KanchaIncidencia incidencia : incidencias) {
            if (incidencia.getCreadoEn() != null) {
                incidenciasDia.merge(incidencia.getCreadoEn().toLocalDate(), 1L, Long::sum);
            }
        }
        List<SerieDia> serieReservas = dias.stream().map(d -> new SerieDia(d, reservasDia.getOrDefault(d, 0L))).toList();
        List<SerieDia> serieIncidencias = dias.stream().map(d -> new SerieDia(d, incidenciasDia.getOrDefault(d, 0L))).toList();

        List<Resena> resenasKancha = resenasDe("KANCHA", facultad, inicio, fin);
        return new Kancha(espacios.size(), espacios.stream().filter(KanchaEspacio::isActivo).count(),
                reservas.size(), pendientes, aprobadas, rechazadas, canceladas, incidencias.size(),
                abiertas, resueltas, vencidas, redondear(promedio / 1440.0), sla, horas, ingresos,
                ocupacion, resenasKancha.size(), promedioResenas(resenasKancha),
                distribucionResenas(resenasKancha), reservasPorEstado, incidenciasPorEstado, topEspacios,
                categoriasTop, serieReservas, serieIncidencias);
    }

    private List<Resena> resenasDe(String modulo, String facultad, LocalDateTime inicio, LocalDateTime fin) {
        List<Resena> lista = resenaRepository
                .findByModuloAndCreadoEnBetweenOrderByCreadoEnDesc(modulo, inicio, fin);
        if (facultad == null) {
            return lista;
        }
        return lista.stream().filter(r -> facultad.equals(facultadReferencia(r))).toList();
    }

    private String facultadReferencia(Resena resena) {
        return switch (resena.getTipo()) {
            case "SOLICITUD" -> solicitudRepository.findById(resena.getReferenciaId())
                    .map(KipuSolicitud::getFacultadCodigo).orElse(null);
            case "RESERVA" -> reservaRepository.findById(resena.getReferenciaId())
                    .map(KanchaReserva::getFacultadCodigo).orElse(null);
            case "INCIDENCIA" -> incidenciaRepository.findById(resena.getReferenciaId())
                    .map(KanchaIncidencia::getFacultadCodigo).orElse(null);
            default -> null;
        };
    }

    private double promedioResenas(List<Resena> resenas) {
        return resenas.isEmpty() ? 0
                : redondear(resenas.stream().mapToInt(Resena::getCalificacion).average().orElse(0));
    }

    private Map<Integer, Long> distribucionResenas(List<Resena> resenas) {
        Map<Integer, Long> distribucion = new LinkedHashMap<>();
        for (int i = 1; i <= 5; i++) {
            distribucion.put(i, 0L);
        }
        for (Resena resena : resenas) {
            distribucion.merge(resena.getCalificacion(), 1L, Long::sum);
        }
        return distribucion;
    }

    private <T> Map<String, Long> contar(List<T> items, Function<T, String> estado) {
        Map<String, Long> salida = new LinkedHashMap<>();
        for (T item : items) {
            String clave = estado.apply(item);
            salida.merge(clave == null ? "SIN_ESTADO" : clave.toUpperCase(Locale.ROOT), 1L, Long::sum);
        }
        return salida;
    }

    private List<LocalDate> dias(LocalDate desde, LocalDate hasta) {
        List<LocalDate> dias = new ArrayList<>();
        for (LocalDate fecha = desde; !fecha.isAfter(hasta); fecha = fecha.plusDays(1)) {
            dias.add(fecha);
        }
        return dias;
    }

    private boolean dentro(LocalDateTime fecha, LocalDateTime inicio, LocalDateTime fin) {
        return fecha != null && !fecha.isBefore(inicio) && fecha.isBefore(fin);
    }

    private double redondear(double valor) {
        return Math.round(valor * 10.0) / 10.0;
    }
}

package pe.edu.unmsm.sayana.katu.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.domain.Facultad;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.repository.FacultadRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.katu.domain.CategoriaKatu;
import pe.edu.unmsm.sayana.katu.domain.PackKatu;
import pe.edu.unmsm.sayana.katu.domain.PrecioFacultad;
import pe.edu.unmsm.sayana.katu.domain.ServicioKatu;
import pe.edu.unmsm.sayana.katu.dto.CategoriaResponse;
import pe.edu.unmsm.sayana.katu.dto.PackResponse;
import pe.edu.unmsm.sayana.katu.dto.PaginaResponse;
import pe.edu.unmsm.sayana.katu.dto.ParaTiResponse;
import pe.edu.unmsm.sayana.katu.dto.ServicioResponse;
import pe.edu.unmsm.sayana.katu.repository.CategoriaKatuRepository;
import pe.edu.unmsm.sayana.katu.repository.OrdenItemRepository;
import pe.edu.unmsm.sayana.katu.repository.PackItemRepository;
import pe.edu.unmsm.sayana.katu.repository.PackKatuRepository;
import pe.edu.unmsm.sayana.katu.repository.PrecioFacultadRepository;
import pe.edu.unmsm.sayana.katu.repository.ServicioKatuRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;
import pe.edu.unmsm.sayana.shared.security.PermisoService;

@Service
@RequiredArgsConstructor
public class KatuCatalogoService {

    private final CategoriaKatuRepository categoriaRepository;
    private final ServicioKatuRepository servicioRepository;
    private final PrecioFacultadRepository precioRepository;
    private final PackKatuRepository packRepository;
    private final PackItemRepository packItemRepository;
    private final OrdenItemRepository ordenItemRepository;
    private final UsuarioRepository usuarioRepository;
    private final FacultadRepository facultadRepository;
    private final PermisoService permisoService;

    private record Par(ServicioKatu servicio, BigDecimal precio) {
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> categorias() {
        return categoriaRepository.findAllByOrderByOrdenAsc().stream()
                .map(this::aCategoria)
                .toList();
    }

    @Transactional(readOnly = true)
    public PaginaResponse<ServicioResponse> catalogo(Long usuarioId, String q, String categoria, String tipo,
            String orden, int pagina, int tamano, String facultadCodigo) {
        Usuario usuario = usuario(usuarioId);
        String efectiva = permisoService.facultadEfectiva(usuarioId, facultadCodigo);
        List<Par> pares = new ArrayList<>();
        for (ServicioKatu servicio : servicioRepository.findByActivoTrueOrderByNombreAsc()) {
            if (q != null && !q.isBlank() && !contiene(servicio, q)) {
                continue;
            }
            if (categoria != null && !categoria.isBlank()
                    && (servicio.getCategoria() == null || !categoria.equalsIgnoreCase(servicio.getCategoria().getSlug()))) {
                continue;
            }
            if (tipo != null && !tipo.isBlank() && !tipo.equalsIgnoreCase(servicio.getTipo())) {
                continue;
            }
            pares.add(new Par(servicio, precio(servicio, usuario, efectiva)));
        }

        if ("precio_asc".equalsIgnoreCase(orden)) {
            pares.sort(Comparator.comparing(Par::precio));
        } else if ("precio_desc".equalsIgnoreCase(orden)) {
            pares.sort(Comparator.comparing(Par::precio).reversed());
        } else {
            pares.sort(Comparator.comparing(p -> p.servicio().getNombre(), String.CASE_INSENSITIVE_ORDER));
        }

        int total = pares.size();
        int size = Math.max(1, Math.min(tamano, 60));
        int page = Math.max(0, pagina);
        int desde = page * size;
        int hasta = Math.min(desde + size, total);
        List<ServicioResponse> contenido = desde >= total
                ? List.of()
                : pares.subList(desde, hasta).stream().map(p -> aServicio(p.servicio(), p.precio())).toList();
        int totalPaginas = (int) Math.ceil(total / (double) size);
        return new PaginaResponse<>(contenido, total, page, size, totalPaginas);
    }

    @Transactional(readOnly = true)
    public ServicioResponse servicio(Long id, Long usuarioId, String facultadCodigo) {
        ServicioKatu servicio = servicioRepository.findById(id)
                .filter(ServicioKatu::isActivo)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SERVICIO_NO_ENCONTRADO",
                        "El servicio no existe"));
        String efectiva = permisoService.facultadEfectiva(usuarioId, facultadCodigo);
        return aServicio(servicio, precio(servicio, usuario(usuarioId), efectiva));
    }

    @Transactional(readOnly = true)
    public List<PackResponse> packs(Long usuarioId, String facultadCodigo) {
        Usuario usuario = usuario(usuarioId);
        String efectiva = permisoService.facultadEfectiva(usuarioId, facultadCodigo);
        return packRepository.findByActivoTrueOrderByNombreAsc().stream()
                .map(pack -> aPack(pack, usuario, efectiva))
                .toList();
    }

    @Transactional(readOnly = true)
    public PackResponse pack(Long id, Long usuarioId, String facultadCodigo) {
        PackKatu pack = packRepository.findById(id)
                .filter(PackKatu::isActivo)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PACK_NO_ENCONTRADO",
                        "El pack no existe"));
        String efectiva = permisoService.facultadEfectiva(usuarioId, facultadCodigo);
        return aPack(pack, usuario(usuarioId), efectiva);
    }

    @Transactional(readOnly = true)
    public ParaTiResponse paraTi(Long usuarioId, String q, String facultadCodigo) {
        Usuario usuario = usuario(usuarioId);
        String codigo = permisoService.facultadEfectiva(usuarioId, facultadCodigo);
        List<ServicioKatu> activos = servicioRepository.findByActivoTrueOrderByNombreAsc();
        Map<Long, ServicioKatu> porId = activos.stream()
                .collect(Collectors.toMap(ServicioKatu::getId, servicio -> servicio));

        Set<Long> enRecomendados = new HashSet<>();
        List<ServicioResponse> recomendados = new ArrayList<>();
        if (codigo != null) {
            for (PrecioFacultad precio : precioRepository.findByFacultadCodigo(codigo)) {
                ServicioKatu servicio = porId.get(precio.getServicioId());
                if (servicio != null && recomendados.size() < 6 && enRecomendados.add(servicio.getId())) {
                    recomendados.add(aServicio(servicio, precio(servicio, usuario, codigo)));
                }
            }
        }
        if (recomendados.isEmpty()) {
            for (ServicioKatu servicio : activos) {
                if (recomendados.size() >= 6) {
                    break;
                }
                enRecomendados.add(servicio.getId());
                recomendados.add(aServicio(servicio, precio(servicio, usuario, codigo)));
            }
        }

        List<ServicioResponse> populares = new ArrayList<>();
        for (Object[] fila : ordenItemRepository.populares(PageRequest.of(0, 12))) {
            Long servicioId = (Long) fila[0];
            ServicioKatu servicio = porId.get(servicioId);
            if (servicio != null && !enRecomendados.contains(servicioId) && populares.size() < 6) {
                populares.add(aServicio(servicio, precio(servicio, usuario, codigo)));
            }
        }
        if (populares.isEmpty()) {
            for (ServicioKatu servicio : activos) {
                if (populares.size() >= 6) {
                    break;
                }
                if (!enRecomendados.contains(servicio.getId())) {
                    populares.add(aServicio(servicio, precio(servicio, usuario, codigo)));
                }
            }
        }

        List<ServicioResponse> resultados = List.of();
        if (q != null && !q.isBlank()) {
            resultados = activos.stream()
                    .filter(servicio -> contiene(servicio, q))
                    .limit(24)
                    .map(servicio -> aServicio(servicio, precio(servicio, usuario, codigo)))
                    .toList();
        }

        List<PackResponse> packs = packRepository.findByActivoTrueOrderByNombreAsc().stream()
                .map(pack -> aPack(pack, usuario, codigo))
                .toList();
        String nombreFacultad = codigo == null && permisoService.esAdminGlobal(usuarioId)
                ? null
                : facultadNombre(usuario, codigo);
        return new ParaTiResponse(nombre(usuario), nombreFacultad, recomendados, populares,
                resultados, packs);
    }

    public BigDecimal precio(ServicioKatu servicio, Usuario usuario) {
        return precio(servicio, usuario, null);
    }

    /**
     * Precio para una facultad ya efectiva (validada por {@link PermisoService}).
     * El override por facultad aplica a usuarios internos; los externos pagan tarifa externa.
     */
    public BigDecimal precio(ServicioKatu servicio, Usuario usuario, String facultadCodigo) {
        boolean interno = usuario != null && (usuario.getPerfilInstitucional() != null
                || (usuario.getCorreo() != null
                        && usuario.getCorreo().toLowerCase(Locale.ROOT).endsWith("@unmsm.edu.pe")));
        if (interno && facultadCodigo != null && !facultadCodigo.isBlank()) {
            var override = precioRepository.findByServicioIdAndFacultadCodigo(servicio.getId(), facultadCodigo);
            if (override.isPresent()) {
                return override.get().getPrecio();
            }
        }
        return interno ? servicio.getPrecioInterno() : servicio.getPrecioExterno();
    }

    /** Precio validando la facultad solicitada contra los ámbitos del usuario. */
    public BigDecimal precioPara(ServicioKatu servicio, Usuario usuario, String facultadSolicitada) {
        String efectiva = permisoService.facultadEfectiva(usuario == null ? null : usuario.getId(), facultadSolicitada);
        return precio(servicio, usuario, efectiva);
    }

    private Usuario usuario(Long usuarioId) {
        return usuarioId == null ? null : usuarioRepository.findById(usuarioId).orElse(null);
    }

    private String nombre(Usuario usuario) {
        if (usuario == null || usuario.getPersona() == null || usuario.getPersona().getNombres() == null) {
            return "estudiante";
        }
        String nombres = usuario.getPersona().getNombres().trim();
        return nombres.isBlank() ? "estudiante" : nombres.split("\\s+")[0];
    }

    private String facultadNombre(Usuario usuario, String codigo) {
        if (codigo != null) {
            return facultadRepository.findByCodigo(codigo)
                    .map(Facultad::getNombre)
                    .orElse(facultadUsuario(usuario));
        }
        return facultadUsuario(usuario);
    }

    private String facultadUsuario(Usuario usuario) {
        return usuario == null || usuario.getFacultad() == null || usuario.getFacultad().isBlank()
                ? "Comunidad universitaria"
                : usuario.getFacultad();
    }

    private boolean contiene(ServicioKatu servicio, String q) {
        String texto = q.toLowerCase(Locale.ROOT);
        return contieneTexto(servicio.getNombre(), texto)
                || contieneTexto(servicio.getCodigo(), texto)
                || contieneTexto(servicio.getDescripcion(), texto);
    }

    private boolean contieneTexto(String valor, String texto) {
        return valor != null && valor.toLowerCase(Locale.ROOT).contains(texto);
    }

    private CategoriaResponse aCategoria(CategoriaKatu c) {
        return new CategoriaResponse(c.getId(), c.getSlug(), c.getNombre(), c.getIcono(), c.getOrden());
    }

    private ServicioResponse aServicio(ServicioKatu s, BigDecimal precio) {
        CategoriaKatu categoria = s.getCategoria();
        return new ServicioResponse(
                s.getId(),
                s.getCodigo(),
                s.getNombre(),
                s.getDescripcion(),
                s.getTipo(),
                categoria == null ? null : categoria.getId(),
                categoria == null ? null : categoria.getNombre(),
                categoria == null ? null : categoria.getSlug(),
                categoria == null ? null : categoria.getIcono(),
                precio,
                s.getIncluyeTramites(),
                s.getImagen());
    }

    private PackResponse aPack(PackKatu pack, Usuario usuario, String facultadCodigo) {
        List<PackResponse.ItemPackResponse> items = packItemRepository.findByPackIdOrderByIdAsc(pack.getId()).stream()
                .map(item -> new PackResponse.ItemPackResponse(
                        item.getServicio().getId(),
                        item.getServicio().getNombre(),
                        item.getCantidad(),
                        precio(item.getServicio(), usuario, facultadCodigo)))
                .toList();
        return new PackResponse(pack.getId(), pack.getCodigo(), pack.getNombre(), pack.getDescripcion(),
                pack.getImagen(), pack.getPrecio(), items);
    }
}

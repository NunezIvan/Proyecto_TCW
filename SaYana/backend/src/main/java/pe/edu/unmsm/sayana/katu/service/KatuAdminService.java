package pe.edu.unmsm.sayana.katu.service;

import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.katu.domain.CategoriaKatu;
import pe.edu.unmsm.sayana.katu.domain.PackItem;
import pe.edu.unmsm.sayana.katu.domain.PackKatu;
import pe.edu.unmsm.sayana.katu.domain.PrecioFacultad;
import pe.edu.unmsm.sayana.katu.domain.ServicioKatu;
import pe.edu.unmsm.sayana.katu.dto.CategoriaAdminRequest;
import pe.edu.unmsm.sayana.katu.dto.CategoriaResponse;
import pe.edu.unmsm.sayana.katu.dto.ItemPackRequest;
import pe.edu.unmsm.sayana.katu.dto.PackAdminRequest;
import pe.edu.unmsm.sayana.katu.dto.PackAdminResponse;
import pe.edu.unmsm.sayana.katu.dto.PrecioAdminRequest;
import pe.edu.unmsm.sayana.katu.dto.PrecioAdminResponse;
import pe.edu.unmsm.sayana.katu.dto.ServicioAdminRequest;
import pe.edu.unmsm.sayana.katu.dto.ServicioAdminResponse;
import pe.edu.unmsm.sayana.katu.repository.CategoriaKatuRepository;
import pe.edu.unmsm.sayana.katu.repository.PackItemRepository;
import pe.edu.unmsm.sayana.katu.repository.PackKatuRepository;
import pe.edu.unmsm.sayana.katu.repository.PrecioFacultadRepository;
import pe.edu.unmsm.sayana.katu.repository.ServicioKatuRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;
import pe.edu.unmsm.sayana.shared.security.PermisoService;

@Service
@RequiredArgsConstructor
public class KatuAdminService {

    private final ServicioKatuRepository servicioRepository;
    private final PackKatuRepository packRepository;
    private final PackItemRepository packItemRepository;
    private final CategoriaKatuRepository categoriaRepository;
    private final PrecioFacultadRepository precioRepository;
    private final PermisoService permisoService;

    // ================= Servicios =================
    @Transactional(readOnly = true)
    public List<ServicioAdminResponse> servicios() {
        return servicioRepository.findAll(org.springframework.data.domain.Sort.by(
                        org.springframework.data.domain.Sort.Direction.DESC, "id"))
                .stream().map(this::aServicio).toList();
    }

    @Transactional
    public ServicioAdminResponse crearServicio(ServicioAdminRequest request) {
        String codigo = codigo(request.codigo());
        if (servicioRepository.existsByCodigo(codigo)) {
            throw conflicto("Ya existe un servicio con el código " + codigo);
        }
        ServicioKatu servicio = new ServicioKatu();
        aplicar(servicio, request, codigo);
        return aServicio(servicioRepository.save(servicio));
    }

    @Transactional
    public ServicioAdminResponse editarServicio(Long id, ServicioAdminRequest request) {
        ServicioKatu servicio = servicio(id);
        String codigo = codigo(request.codigo());
        if (servicioRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw conflicto("Ya existe un servicio con el código " + codigo);
        }
        aplicar(servicio, request, codigo);
        return aServicio(servicioRepository.save(servicio));
    }

    @Transactional
    public ServicioAdminResponse estadoServicio(Long id, boolean activo) {
        ServicioKatu servicio = servicio(id);
        servicio.setActivo(activo);
        return aServicio(servicioRepository.save(servicio));
    }

    @Transactional
    public void eliminarServicio(Long id) {
        ServicioKatu servicio = servicio(id);
        try {
            servicioRepository.delete(servicio);
            servicioRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw conflicto("El servicio tiene órdenes o packs asociados; desactívalo en lugar de eliminarlo");
        }
    }

    private void aplicar(ServicioKatu servicio, ServicioAdminRequest request, String codigo) {
        String tipo = request.tipo().trim().toUpperCase(Locale.ROOT);
        if (!tipo.equals("SERVICIO") && !tipo.equals("TRAMITE")) {
            throw bad("El tipo debe ser SERVICIO o TRAMITE");
        }
        CategoriaKatu categoria = categoriaRepository.findById(request.categoriaId())
                .orElseThrow(() -> bad("La categoría no existe"));
        servicio.setCodigo(codigo);
        servicio.setNombre(request.nombre().trim());
        servicio.setDescripcion(limpiar(request.descripcion()));
        servicio.setTipo(tipo);
        servicio.setCategoria(categoria);
        servicio.setPrecioInterno(request.precioInterno());
        servicio.setPrecioExterno(request.precioExterno());
        servicio.setIncluyeTramites(request.incluyeTramites() == null ? 0 : request.incluyeTramites());
        servicio.setImagen(limpiar(request.imagen()));
        servicio.setActivo(request.activo() == null || request.activo());
    }

    private ServicioAdminResponse aServicio(ServicioKatu servicio) {
        CategoriaKatu categoria = servicio.getCategoria();
        return new ServicioAdminResponse(
                servicio.getId(), servicio.getCodigo(), servicio.getNombre(), servicio.getDescripcion(),
                servicio.getTipo(), categoria == null ? null : categoria.getId(),
                categoria == null ? null : categoria.getNombre(),
                servicio.getPrecioInterno(), servicio.getPrecioExterno(), servicio.getIncluyeTramites(),
                servicio.getImagen(), servicio.isActivo());
    }

    private ServicioKatu servicio(Long id) {
        return servicioRepository.findById(id).orElseThrow(() -> notFound("El servicio no existe"));
    }

    // ================= Packs =================
    @Transactional(readOnly = true)
    public List<PackAdminResponse> packs() {
        return packRepository.findAllByOrderByNombreAsc().stream().map(this::aPack).toList();
    }

    @Transactional
    public PackAdminResponse crearPack(PackAdminRequest request) {
        String codigo = codigo(request.codigo());
        if (packRepository.existsByCodigo(codigo)) {
            throw conflicto("Ya existe un pack con el código " + codigo);
        }
        PackKatu pack = new PackKatu();
        aplicar(pack, request, codigo);
        packRepository.save(pack);
        reemplazarItems(pack, request.items());
        return aPack(pack);
    }

    @Transactional
    public PackAdminResponse editarPack(Long id, PackAdminRequest request) {
        PackKatu pack = pack(id);
        String codigo = codigo(request.codigo());
        if (packRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw conflicto("Ya existe un pack con el código " + codigo);
        }
        aplicar(pack, request, codigo);
        packRepository.save(pack);
        reemplazarItems(pack, request.items());
        return aPack(pack);
    }

    @Transactional
    public PackAdminResponse estadoPack(Long id, boolean activo) {
        PackKatu pack = pack(id);
        pack.setActivo(activo);
        return aPack(packRepository.save(pack));
    }

    @Transactional
    public void eliminarPack(Long id) {
        PackKatu pack = pack(id);
        try {
            packItemRepository.deleteByPackId(id);
            packItemRepository.flush();
            packRepository.delete(pack);
            packRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw conflicto("El pack tiene compras asociadas; desactívalo en lugar de eliminarlo");
        }
    }

    private void aplicar(PackKatu pack, PackAdminRequest request, String codigo) {
        pack.setCodigo(codigo);
        pack.setNombre(request.nombre().trim());
        pack.setDescripcion(limpiar(request.descripcion()));
        pack.setPrecio(request.precio());
        pack.setImagen(limpiar(request.imagen()));
        pack.setActivo(request.activo() == null || request.activo());
    }

    private void reemplazarItems(PackKatu pack, List<ItemPackRequest> items) {
        packItemRepository.deleteByPackId(pack.getId());
        packItemRepository.flush();
        for (ItemPackRequest item : items) {
            ServicioKatu servicio = servicioRepository.findById(item.servicioId())
                    .orElseThrow(() -> bad("El servicio " + item.servicioId() + " no existe"));
            PackItem fila = new PackItem();
            fila.setPack(pack);
            fila.setServicio(servicio);
            fila.setCantidad(item.cantidad());
            packItemRepository.save(fila);
        }
        packItemRepository.flush();
    }

    private PackAdminResponse aPack(PackKatu pack) {
        List<PackAdminResponse.ItemPackResponse> items = packItemRepository
                .findByPackIdOrderByIdAsc(pack.getId()).stream()
                .map(item -> new PackAdminResponse.ItemPackResponse(
                        item.getServicio().getId(), item.getServicio().getNombre(), item.getCantidad()))
                .toList();
        return new PackAdminResponse(pack.getId(), pack.getCodigo(), pack.getNombre(), pack.getDescripcion(),
                pack.getPrecio(), pack.getImagen(), pack.isActivo(), items);
    }

    private PackKatu pack(Long id) {
        return packRepository.findById(id).orElseThrow(() -> notFound("El pack no existe"));
    }

    // ================= Categorías =================
    @Transactional(readOnly = true)
    public List<CategoriaResponse> categorias() {
        return categoriaRepository.findAllByOrderByOrdenAsc().stream()
                .map(this::aCategoria)
                .toList();
    }

    @Transactional
    public CategoriaResponse crearCategoria(CategoriaAdminRequest request) {
        String slug = slug(request.slug());
        if (categoriaRepository.existsBySlug(slug)) {
            throw conflicto("Ya existe una categoría con el slug " + slug);
        }
        CategoriaKatu categoria = new CategoriaKatu();
        aplicar(categoria, request, slug);
        return aCategoria(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse editarCategoria(Long id, CategoriaAdminRequest request) {
        CategoriaKatu categoria = categoria(id);
        String slug = slug(request.slug());
        if (categoriaRepository.existsBySlugAndIdNot(slug, id)) {
            throw conflicto("Ya existe una categoría con el slug " + slug);
        }
        aplicar(categoria, request, slug);
        return aCategoria(categoriaRepository.save(categoria));
    }

    @Transactional
    public void eliminarCategoria(Long id) {
        CategoriaKatu categoria = categoria(id);
        try {
            categoriaRepository.delete(categoria);
            categoriaRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw conflicto("La categoría tiene servicios asociados; reasígnalos antes de eliminarla");
        }
    }

    private void aplicar(CategoriaKatu categoria, CategoriaAdminRequest request, String slug) {
        categoria.setSlug(slug);
        categoria.setNombre(request.nombre().trim());
        categoria.setIcono(limpiar(request.icono()));
        categoria.setOrden(request.orden() == null ? 0 : request.orden());
    }

    private CategoriaResponse aCategoria(CategoriaKatu categoria) {
        return new CategoriaResponse(categoria.getId(), categoria.getSlug(), categoria.getNombre(),
                categoria.getIcono(), categoria.getOrden());
    }

    private CategoriaKatu categoria(Long id) {
        return categoriaRepository.findById(id).orElseThrow(() -> notFound("La categoría no existe"));
    }

    // ================= Precios por facultad =================
    @Transactional(readOnly = true)
    public List<PrecioAdminResponse> precios(Long actorId) {
        List<String> facultades = permisoService.esAdminGlobal(actorId)
                ? null
                : permisoService.facultadesSupervisadas(actorId);
        return precioRepository.findAll().stream()
                .filter(precio -> facultades == null || facultades.contains(precio.getFacultadCodigo()))
                .map(this::aPrecio).toList();
    }

    @Transactional
    public PrecioAdminResponse crearPrecio(Long actorId, PrecioAdminRequest request) {
        String codigo = facultad(request.facultadCodigo());
        validarPrecio(actorId, codigo);
        if (precioRepository.existsByServicioIdAndFacultadCodigo(request.servicioId(), codigo)) {
            throw conflicto("Ya existe un precio para ese servicio y facultad");
        }
        PrecioFacultad precio = new PrecioFacultad();
        aplicar(precio, request, codigo);
        return aPrecio(precioRepository.save(precio));
    }

    @Transactional
    public PrecioAdminResponse editarPrecio(Long actorId, Long id, PrecioAdminRequest request) {
        PrecioFacultad precio = precioRepository.findById(id).orElseThrow(() -> notFound("El precio no existe"));
        validarPrecio(actorId, precio.getFacultadCodigo());
        String codigo = facultad(request.facultadCodigo());
        validarPrecio(actorId, codigo);
        if (precioRepository.existsByServicioIdAndFacultadCodigoAndIdNot(request.servicioId(), codigo, id)) {
            throw conflicto("Ya existe un precio para ese servicio y facultad");
        }
        aplicar(precio, request, codigo);
        return aPrecio(precioRepository.save(precio));
    }

    @Transactional
    public void eliminarPrecio(Long actorId, Long id) {
        PrecioFacultad precio = precioRepository.findById(id).orElseThrow(() -> notFound("El precio no existe"));
        validarPrecio(actorId, precio.getFacultadCodigo());
        precioRepository.delete(precio);
    }

    private void validarPrecio(Long actorId, String facultadCodigo) {
        if (!permisoService.puedeEditarPrecios(actorId, facultadCodigo)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "SIN_PERMISO",
                    "No puedes gestionar precios de esa facultad");
        }
    }

    private void aplicar(PrecioFacultad precio, PrecioAdminRequest request, String codigo) {
        ServicioKatu servicio = servicioRepository.findById(request.servicioId())
                .orElseThrow(() -> bad("El servicio no existe"));
        precio.setServicioId(servicio.getId());
        precio.setFacultadCodigo(codigo);
        precio.setPrecio(request.precio());
    }

    private PrecioAdminResponse aPrecio(PrecioFacultad precio) {
        String nombre = servicioRepository.findById(precio.getServicioId())
                .map(ServicioKatu::getNombre)
                .orElse("Servicio " + precio.getServicioId());
        return new PrecioAdminResponse(precio.getId(), precio.getServicioId(), nombre,
                precio.getFacultadCodigo(), precio.getPrecio());
    }

    // ================= Helpers =================
    private String codigo(String valor) {
        return valor.trim().toUpperCase(Locale.ROOT);
    }

    private String slug(String valor) {
        return valor.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9-]", "-");
    }

    private String facultad(String valor) {
        return valor.trim().toUpperCase(Locale.ROOT);
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private ApiException bad(String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, "DATOS_INVALIDOS", mensaje);
    }

    private ApiException conflicto(String mensaje) {
        return new ApiException(HttpStatus.CONFLICT, "CONFLICTO", mensaje);
    }

    private ApiException notFound(String mensaje) {
        return new ApiException(HttpStatus.NOT_FOUND, "NO_ENCONTRADO", mensaje);
    }
}

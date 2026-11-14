package pe.edu.unmsm.sayana.katu.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.katu.domain.Carrito;
import pe.edu.unmsm.sayana.katu.domain.CarritoItem;
import pe.edu.unmsm.sayana.katu.domain.PackKatu;
import pe.edu.unmsm.sayana.katu.domain.ServicioKatu;
import pe.edu.unmsm.sayana.katu.dto.AgregarItemRequest;
import pe.edu.unmsm.sayana.katu.dto.CarritoItemResponse;
import pe.edu.unmsm.sayana.katu.dto.CarritoResponse;
import pe.edu.unmsm.sayana.katu.repository.CarritoRepository;
import pe.edu.unmsm.sayana.katu.repository.PackKatuRepository;
import pe.edu.unmsm.sayana.katu.repository.ServicioKatuRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;

@Service
@RequiredArgsConstructor
public class CarritoService {

    private final CarritoRepository carritoRepository;
    private final ServicioKatuRepository servicioRepository;
    private final PackKatuRepository packRepository;
    private final UsuarioRepository usuarioRepository;
    private final KatuCatalogoService catalogoService;

    @Transactional
    public CarritoResponse obtener(Long usuarioId) {
        return aRespuesta(carrito(usuarioId));
    }

    @Transactional
    public CarritoResponse agregar(Long usuarioId, AgregarItemRequest request) {
        Carrito carrito = carrito(usuarioId);
        int cantidad = request.cantidad() == null ? 1 : Math.max(1, request.cantidad());
        if (request.servicioId() != null) {
            ServicioKatu servicio = servicioRepository.findById(request.servicioId())
                    .filter(ServicioKatu::isActivo)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "SERVICIO_NO_ENCONTRADO", "El servicio no existe"));
            BigDecimal precio = catalogoService.precioPara(servicio, carrito.getUsuario(), request.facultad());
            CarritoItem item = carrito.getItems().stream()
                    .filter(i -> i.getServicio() != null && i.getServicio().getId().equals(servicio.getId()))
                    .findFirst()
                    .orElseGet(() -> {
                        CarritoItem nuevo = new CarritoItem();
                        nuevo.setCarrito(carrito);
                        nuevo.setServicio(servicio);
                        nuevo.setPrecioUnitario(precio);
                        nuevo.setCantidad(0);
                        carrito.getItems().add(nuevo);
                        return nuevo;
                    });
            item.setCantidad(item.getCantidad() + cantidad);
        } else if (request.packId() != null) {
            PackKatu pack = packRepository.findById(request.packId())
                    .filter(PackKatu::isActivo)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "PACK_NO_ENCONTRADO", "El pack no existe"));
            CarritoItem item = carrito.getItems().stream()
                    .filter(i -> i.getPack() != null && i.getPack().getId().equals(pack.getId()))
                    .findFirst()
                    .orElseGet(() -> {
                        CarritoItem nuevo = new CarritoItem();
                        nuevo.setCarrito(carrito);
                        nuevo.setPack(pack);
                        nuevo.setPrecioUnitario(pack.getPrecio());
                        nuevo.setCantidad(0);
                        carrito.getItems().add(nuevo);
                        return nuevo;
                    });
            item.setCantidad(item.getCantidad() + cantidad);
        } else {
            throw new ApiException(HttpStatus.BAD_REQUEST, "ITEM_INVALIDO", "Debes indicar un servicio o un pack");
        }
        carrito.setActualizadoEn(LocalDateTime.now());
        return aRespuesta(carritoRepository.save(carrito));
    }

    @Transactional
    public CarritoResponse actualizar(Long usuarioId, Long itemId, int cantidad) {
        Carrito carrito = carrito(usuarioId);
        CarritoItem item = buscarItem(carrito, itemId);
        if (cantidad <= 0) {
            carrito.getItems().remove(item);
        } else {
            item.setCantidad(cantidad);
        }
        carrito.setActualizadoEn(LocalDateTime.now());
        return aRespuesta(carritoRepository.save(carrito));
    }

    @Transactional
    public CarritoResponse quitar(Long usuarioId, Long itemId) {
        Carrito carrito = carrito(usuarioId);
        carrito.getItems().remove(buscarItem(carrito, itemId));
        carrito.setActualizadoEn(LocalDateTime.now());
        return aRespuesta(carritoRepository.save(carrito));
    }

    @Transactional
    public CarritoResponse vaciar(Long usuarioId) {
        Carrito carrito = carrito(usuarioId);
        carrito.getItems().clear();
        carrito.setActualizadoEn(LocalDateTime.now());
        return aRespuesta(carritoRepository.save(carrito));
    }

    @Transactional
    public Carrito carritoEntidad(Long usuarioId) {
        return carrito(usuarioId);
    }

    @Transactional
    public void vaciarEntidad(Carrito carrito) {
        carrito.getItems().clear();
        carrito.setActualizadoEn(LocalDateTime.now());
        carritoRepository.save(carrito);
    }

    private Carrito carrito(Long usuarioId) {
        return carritoRepository.findByUsuarioId(usuarioId).orElseGet(() -> {
            Usuario usuario = usuarioRepository.findById(usuarioId)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "USUARIO_NO_ENCONTRADO", "El usuario no existe"));
            Carrito nuevo = new Carrito();
            nuevo.setUsuario(usuario);
            nuevo.setActualizadoEn(LocalDateTime.now());
            return carritoRepository.save(nuevo);
        });
    }

    private CarritoItem buscarItem(Carrito carrito, Long itemId) {
        return carrito.getItems().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ITEM_NO_ENCONTRADO", "El ítem no está en el carrito"));
    }

    private CarritoResponse aRespuesta(Carrito carrito) {
        List<CarritoItemResponse> items = carrito.getItems().stream().map(this::aItem).toList();
        BigDecimal subtotal = items.stream()
                .map(CarritoItemResponse::importe)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        int cantidad = items.stream().mapToInt(CarritoItemResponse::cantidad).sum();
        return new CarritoResponse(items, cantidad, subtotal);
    }

    private CarritoItemResponse aItem(CarritoItem item) {
        BigDecimal importe = item.getPrecioUnitario().multiply(BigDecimal.valueOf(item.getCantidad()));
        if (item.getServicio() != null) {
            ServicioKatu servicio = item.getServicio();
            return new CarritoItemResponse(item.getId(), "SERVICIO", servicio.getId(), null,
                    servicio.getNombre(), servicio.getDescripcion(), item.getCantidad(), item.getPrecioUnitario(), importe);
        }
        PackKatu pack = item.getPack();
        return new CarritoItemResponse(item.getId(), "PACK", null, pack.getId(),
                pack.getNombre(), pack.getDescripcion(), item.getCantidad(), item.getPrecioUnitario(), importe);
    }
}

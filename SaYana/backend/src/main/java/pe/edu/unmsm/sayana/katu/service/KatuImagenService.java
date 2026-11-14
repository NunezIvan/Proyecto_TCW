package pe.edu.unmsm.sayana.katu.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.unmsm.sayana.shared.error.ApiException;

@Service
public class KatuImagenService {

    private static final long MAXIMO_BYTES = 2L * 1024 * 1024;
    private static final Set<String> TIPOS = Set.of("image/jpeg", "image/png", "image/webp");

    private final Path directorio;

    public KatuImagenService(@Value("${sayana.uploads.dir:uploads}") String directorio) {
        this.directorio = Path.of(directorio).toAbsolutePath().normalize().resolve("katu");
    }

    public String guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw bad("Selecciona una imagen");
        }
        if (archivo.getSize() > MAXIMO_BYTES) {
            throw bad("La imagen no debe superar 2 MB");
        }
        String tipo = archivo.getContentType();
        if (tipo == null || !TIPOS.contains(tipo)) {
            throw bad("Formato no válido; usa JPG, PNG o WebP");
        }
        String extension = switch (tipo) {
            case "image/png" -> "png";
            case "image/webp" -> "webp";
            default -> "jpg";
        };
        String nombre = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        try {
            Files.createDirectories(directorio);
            try (InputStream entrada = archivo.getInputStream()) {
                Files.copy(entrada, directorio.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "IMAGEN_NO_GUARDADA",
                    "No se pudo guardar la imagen");
        }
        return "/api/katu/imagenes/" + nombre;
    }

    private ApiException bad(String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, "IMAGEN_INVALIDA", mensaje);
    }
}

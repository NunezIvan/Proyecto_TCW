package pe.edu.unmsm.sayana.kancha.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.unmsm.sayana.shared.error.ApiException;

@Service
public class KanchaDocumentoService {

    private static final long MAXIMO_BYTES = 2L * 1024 * 1024;
    private static final Map<String, String> EXTENSIONES = Map.of(
            "image/jpeg", "jpg",
            "image/png", "png");
    private final Path base;

    public KanchaDocumentoService(@Value("${sayana.uploads.dir:uploads}") String directorio) {
        this.base = Path.of(directorio).toAbsolutePath().normalize().resolve("kancha");
    }

    public Guardado guardar(MultipartFile archivo, String carpeta) {
        if (archivo == null || archivo.isEmpty()) {
            throw bad("Selecciona una imagen");
        }
        if (archivo.getSize() > MAXIMO_BYTES) {
            throw bad("La imagen no debe superar 2 MB");
        }
        String extension = archivo.getContentType() == null ? null : EXTENSIONES.get(archivo.getContentType());
        if (extension == null) {
            throw bad("Formato no válido; usa JPG o PNG");
        }
        try {
            byte[] cabecera = archivo.getInputStream().readNBytes(4);
            boolean valida = "jpg".equals(extension)
                    ? cabecera.length >= 3 && (cabecera[0] & 0xFF) == 0xFF
                            && (cabecera[1] & 0xFF) == 0xD8 && (cabecera[2] & 0xFF) == 0xFF
                    : cabecera.length >= 4 && (cabecera[0] & 0xFF) == 0x89 && cabecera[1] == 'P'
                            && cabecera[2] == 'N' && cabecera[3] == 'G';
            if (!valida) {
                throw bad("El contenido de la imagen no corresponde al formato");
            }
        } catch (IOException ex) {
            throw bad("No se pudo leer la imagen");
        }
        Path destino = base.resolve(carpeta).normalize();
        if (!destino.startsWith(base)) {
            throw bad("Ruta no válida");
        }
        String nombre = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        try {
            Files.createDirectories(destino);
            try (InputStream entrada = archivo.getInputStream()) {
                Files.copy(entrada, destino.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "IMAGEN_NO_GUARDADA",
                    "No se pudo guardar la imagen");
        }
        return new Guardado(carpeta + "/" + nombre, archivo.getOriginalFilename());
    }

    public byte[] leer(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "IMAGEN_NO_ENCONTRADA", "La imagen no existe");
        }
        Path archivo = base.resolve(ruta).normalize();
        if (!archivo.startsWith(base) || !Files.exists(archivo)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "IMAGEN_NO_ENCONTRADA", "La imagen no existe");
        }
        try {
            return Files.readAllBytes(archivo);
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "IMAGEN_NO_LEIDA",
                    "No se pudo leer la imagen");
        }
    }

    private ApiException bad(String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, "IMAGEN_INVALIDA", mensaje);
    }

    public record Guardado(String ruta, String nombreOriginal) {
    }
}

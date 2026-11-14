package pe.edu.unmsm.sayana.kipu.service;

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
public class KipuDocumentoService {

    private static final long MAXIMO_BYTES = 2L * 1024 * 1024;
    private static final Map<String, String> EXTENSIONES = Map.of(
            "application/pdf", "pdf",
            "image/jpeg", "jpg",
            "image/png", "png");

    private final Path base;

    public KipuDocumentoService(@Value("${sayana.uploads.dir:uploads}") String directorio) {
        this.base = Path.of(directorio).toAbsolutePath().normalize().resolve("kipu");
    }

    public Guardado guardar(MultipartFile archivo, String carpeta) {
        if (archivo == null || archivo.isEmpty()) {
            throw bad("Selecciona un archivo");
        }
        if (archivo.getSize() > MAXIMO_BYTES) {
            throw bad("El archivo no debe superar 2 MB");
        }
        String tipo = archivo.getContentType();
        String extension = tipo == null ? null : EXTENSIONES.get(tipo);
        if (extension == null) {
            throw bad("Formato no válido; usa PDF, JPG o PNG");
        }
        validarFirma(archivo, extension);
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
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "ARCHIVO_NO_GUARDADO",
                    "No se pudo guardar el archivo");
        }
        return new Guardado(carpeta + "/" + nombre, archivo.getOriginalFilename());
    }

    private void validarFirma(MultipartFile archivo, String extension) {
        try {
            byte[] cabecera = archivo.getInputStream().readNBytes(8);
            boolean valida;
            if ("pdf".equals(extension)) {
                valida = cabecera.length >= 5 && cabecera[0] == '%' && cabecera[1] == 'P'
                        && cabecera[2] == 'D' && cabecera[3] == 'F' && cabecera[4] == '-';
            } else if ("jpg".equals(extension)) {
                valida = cabecera.length >= 3 && (cabecera[0] & 0xFF) == 0xFF
                        && (cabecera[1] & 0xFF) == 0xD8 && (cabecera[2] & 0xFF) == 0xFF;
            } else {
                valida = cabecera.length >= 8 && (cabecera[0] & 0xFF) == 0x89
                        && cabecera[1] == 'P' && cabecera[2] == 'N' && cabecera[3] == 'G'
                        && (cabecera[4] & 0xFF) == 0x0D && (cabecera[5] & 0xFF) == 0x0A
                        && (cabecera[6] & 0xFF) == 0x1A && (cabecera[7] & 0xFF) == 0x0A;
            }
            if (!valida) {
                throw bad("El contenido del archivo no corresponde al formato indicado");
            }
        } catch (IOException ex) {
            throw bad("No se pudo leer el archivo");
        }
    }

    public Guardado guardarBytes(byte[] contenido, String carpeta, String extension, String nombreOriginal) {
        Path destino = base.resolve(carpeta).normalize();
        if (!destino.startsWith(base)) {
            throw bad("Ruta no válida");
        }
        String nombre = UUID.randomUUID().toString().replace("-", "") + "." + extension;
        try {
            Files.createDirectories(destino);
            Files.write(destino.resolve(nombre), contenido);
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "ARCHIVO_NO_GUARDADO",
                    "No se pudo guardar el archivo");
        }
        return new Guardado(carpeta + "/" + nombre, nombreOriginal);
    }

    public byte[] leer(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "ARCHIVO_NO_ENCONTRADO", "El archivo no existe");
        }
        Path archivo = base.resolve(ruta).normalize();
        if (!archivo.startsWith(base) || !Files.exists(archivo)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "ARCHIVO_NO_ENCONTRADO", "El archivo no existe");
        }
        try {
            return Files.readAllBytes(archivo);
        } catch (IOException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "ARCHIVO_NO_LEIDO",
                    "No se pudo leer el archivo");
        }
    }

    public record Guardado(String ruta, String nombreOriginal) {
    }

    private ApiException bad(String mensaje) {
        return new ApiException(HttpStatus.BAD_REQUEST, "ARCHIVO_INVALIDO", mensaje);
    }
}

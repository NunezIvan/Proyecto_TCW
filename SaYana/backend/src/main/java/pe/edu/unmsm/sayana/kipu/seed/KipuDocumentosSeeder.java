package pe.edu.unmsm.sayana.kipu.seed;

import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitud;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitudRequisito;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramite;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramitePlantilla;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRepository;
import pe.edu.unmsm.sayana.kipu.service.KipuDocumentoEmitidoService;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRequisitoRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramitePlantillaRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramiteRepository;

/**
 * Genera los PDFs de demostración de las plantillas y de los requisitos de las
 * solicitudes sembradas, sólo si el archivo aún no existe.
 */
@Component
public class KipuDocumentosSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(KipuDocumentosSeeder.class);
    private static final Color AZUL = new Color(29, 112, 214);
    private static final Color GRIS = new Color(90, 90, 90);

    private final Path base;
    private final KipuTramitePlantillaRepository plantillaRepository;
    private final KipuSolicitudRequisitoRepository requisitoRepository;
    private final KipuSolicitudRepository solicitudRepository;
    private final KipuTramiteRepository tramiteRepository;
    private final KipuDocumentoEmitidoService documentoEmitidoService;

    public KipuDocumentosSeeder(@Value("${sayana.uploads.dir:uploads}") String directorio,
                                KipuTramitePlantillaRepository plantillaRepository,
                                KipuSolicitudRequisitoRepository requisitoRepository,
                                KipuSolicitudRepository solicitudRepository,
                                KipuTramiteRepository tramiteRepository,
                                KipuDocumentoEmitidoService documentoEmitidoService) {
        this.base = Path.of(directorio).toAbsolutePath().normalize().resolve("kipu");
        this.plantillaRepository = plantillaRepository;
        this.requisitoRepository = requisitoRepository;
        this.solicitudRepository = solicitudRepository;
        this.tramiteRepository = tramiteRepository;
        this.documentoEmitidoService = documentoEmitidoService;
    }

    @Override
    public void run(ApplicationArguments args) {
        int generados = 0;
        for (KipuTramitePlantilla plantilla : plantillaRepository.findAll()) {
            String tramite = tramite(plantilla.getTramiteId());
            generados += generar(plantilla.getArchivo(), "FORMATO DE SOLICITUD", tramite, plantilla.getNombre());
        }
        for (KipuSolicitudRequisito requisito : requisitoRepository.findAll()) {
            if (requisito.getArchivo() == null || requisito.getArchivo().isBlank()) {
                continue;
            }
            KipuSolicitud solicitud = solicitudRepository.findById(requisito.getSolicitudId()).orElse(null);
            String tramite = solicitud == null ? "" : tramite(solicitud.getTramiteId());
            String detalle = solicitud == null ? tramite : solicitud.getCodigo() + " · " + tramite;
            generados += generar(requisito.getArchivo(), "DOCUMENTO DE SOLICITUD", detalle,
                    requisito.getNombre());
        }
        for (var solicitud : solicitudRepository.findByEstado("APROBADO")) {
            try {
                documentoEmitidoService.emitir(solicitud);
            } catch (Exception ex) {
                log.warn("Kipu: no se pudo emitir el documento de {}: {}", solicitud.getCodigo(), ex.getMessage());
            }
        }
        if (generados > 0) {
            log.info("Kipu: {} documentos de ejemplo generados", generados);
        }
    }

    private String tramite(Long tramiteId) {
        return tramiteRepository.findById(tramiteId).map(KipuTramite::getNombre).orElse("Trámite Kipu");
    }

    private int generar(String ruta, String titulo, String subtitulo, String documento) {
        if (ruta == null || ruta.isBlank()) {
            return 0;
        }
        Path destino = base.resolve(ruta).normalize();
        if (!destino.startsWith(base) || Files.exists(destino)) {
            return 0;
        }
        try {
            Files.createDirectories(destino.getParent());
            try (OutputStream salida = Files.newOutputStream(destino, StandardOpenOption.CREATE_NEW)) {
                Document pdf = new Document(PageSize.A4, 56, 56, 56, 56);
                PdfWriter.getInstance(pdf, salida);
                pdf.open();

                Font marca = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, AZUL);
                Font tenue = FontFactory.getFont(FontFactory.HELVETICA, 9, GRIS);
                Font tituloFuente = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, AZUL);
                Font subtituloFuente = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, GRIS);
                Font cuerpo = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.BLACK);

                Paragraph encabezado = new Paragraph("UNIVERSIDAD NACIONAL MAYOR DE SAN MARCOS", marca);
                encabezado.setAlignment(Element.ALIGN_CENTER);
                pdf.add(encabezado);
                Paragraph sistema = new Paragraph("SaYana · Kipu · Trámites en línea", tenue);
                sistema.setAlignment(Element.ALIGN_CENTER);
                pdf.add(sistema);
                pdf.add(Chunk.NEWLINE);

                Paragraph cabecera = new Paragraph(titulo, tituloFuente);
                cabecera.setAlignment(Element.ALIGN_CENTER);
                pdf.add(cabecera);
                if (subtitulo != null && !subtitulo.isBlank()) {
                    Paragraph sub = new Paragraph(subtitulo, subtituloFuente);
                    sub.setAlignment(Element.ALIGN_CENTER);
                    pdf.add(sub);
                }
                pdf.add(Chunk.NEWLINE);

                Paragraph doc = new Paragraph("Documento: " + documento, cuerpo);
                pdf.add(doc);
                pdf.add(Chunk.NEWLINE);

                pdf.add(new Paragraph("Yo, ______________________________________________________, "
                        + "identificado(a) con DNI N° ________________, estudiante de la facultad de "
                        + "____________________________________________, solicito:", cuerpo));
                pdf.add(Chunk.NEWLINE);
                pdf.add(new Paragraph("________________________________________________________________________"
                        + "________________________________________", cuerpo));
                pdf.add(Chunk.NEWLINE);
                pdf.add(new Paragraph("Fundamento de la solicitud:", cuerpo));
                pdf.add(new Paragraph("________________________________________________________________________"
                        + "________________________________________", cuerpo));
                pdf.add(new Paragraph("________________________________________________________________________"
                        + "________________________________________", cuerpo));
                pdf.add(Chunk.NEWLINE);
                pdf.add(new Paragraph("Teléfono: ______________________     Correo: "
                        + "________________________________", cuerpo));
                pdf.add(Chunk.NEWLINE);
                pdf.add(Chunk.NEWLINE);
                pdf.add(new Paragraph("______________________________________", cuerpo));
                pdf.add(new Paragraph("Firma del solicitante", cuerpo));
                pdf.add(Chunk.NEWLINE);
                Paragraph pie = new Paragraph("Documento de ejemplo generado por SaYana para fines de "
                        + "demostración. Completa los datos, firma y adjúntalo en Kipu.", tenue);
                pie.setAlignment(Element.ALIGN_CENTER);
                pdf.add(pie);

                pdf.close();
            }
            return 1;
        } catch (Exception ex) {
            log.warn("Kipu: no se pudo generar {}: {}", ruta, ex.getMessage());
            return 0;
        }
    }
}

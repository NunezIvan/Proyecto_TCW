package pe.edu.unmsm.sayana.kipu.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.qrcode.QRCodeWriter;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.edu.unmsm.sayana.hubidentity.domain.Facultad;
import pe.edu.unmsm.sayana.hubidentity.domain.Persona;
import pe.edu.unmsm.sayana.hubidentity.domain.Usuario;
import pe.edu.unmsm.sayana.hubidentity.repository.FacultadRepository;
import pe.edu.unmsm.sayana.hubidentity.repository.UsuarioRepository;
import pe.edu.unmsm.sayana.kipu.domain.KipuDocumentoEmitido;
import pe.edu.unmsm.sayana.kipu.domain.KipuSolicitud;
import pe.edu.unmsm.sayana.kipu.domain.KipuTramite;
import pe.edu.unmsm.sayana.kipu.dto.DocumentoEmitidoResponse;
import pe.edu.unmsm.sayana.kipu.dto.DocumentoVerificacionResponse;
import pe.edu.unmsm.sayana.kipu.repository.KipuDocumentoEmitidoRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuSolicitudRepository;
import pe.edu.unmsm.sayana.kipu.repository.KipuTramiteRepository;
import pe.edu.unmsm.sayana.shared.error.ApiException;

@Service
@RequiredArgsConstructor
public class KipuDocumentoEmitidoService {

    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd 'de' MMMM 'de' yyyy, HH:mm", new Locale("es", "PE"));
    private static final Color AZUL = new Color(29, 112, 214);
    private static final Color GRIS = new Color(90, 90, 90);

    private final KipuDocumentoEmitidoRepository documentoRepository;
    private final KipuTramiteRepository tramiteRepository;
    private final UsuarioRepository usuarioRepository;
    private final FacultadRepository facultadRepository;
    private final KipuDocumentoService documentoService;
    private final KipuSolicitudRepository solicitudRepository;

    @Value("${sayana.verificacion.url:http://localhost:5173/kipu/verificar}")
    private String verificacionUrl;

    @Transactional
    public DocumentoEmitidoResponse emitir(KipuSolicitud solicitud) {
        return documentoRepository.findFirstBySolicitudId(solicitud.getId())
                .map(this::aResponse)
                .orElseGet(() -> generar(solicitud));
    }

    @Transactional(readOnly = true)
    public List<DocumentoEmitidoResponse> documentos(Long solicitudId) {
        return documentoRepository.findBySolicitudIdOrderByEmitidoEnDesc(solicitudId).stream()
                .map(this::aResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ArchivoDocumento leer(Long solicitudId, Long documentoId) {
        KipuDocumentoEmitido documento = documentoRepository.findById(documentoId)
                .filter(item -> item.getSolicitudId().equals(solicitudId))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "DOCUMENTO_NO_ENCONTRADO",
                        "El documento no existe"));
        return new ArchivoDocumento(documentoService.leer(documento.getArchivo()),
                documento.getArchivoNombre());
    }

    @Transactional(readOnly = true)
    public DocumentoVerificacionResponse verificar(String codigo) {
        return documentoRepository.findByCodigoVerificacion(codigo)
                .map(documento -> {
                    KipuSolicitud solicitud = solicitudRepository.findById(documento.getSolicitudId()).orElse(null);
                    KipuTramite tramite = solicitud == null ? null
                            : tramiteRepository.findById(solicitud.getTramiteId()).orElse(null);
                    Usuario usuario = solicitud == null ? null
                            : usuarioRepository.findById(solicitud.getUsuarioId()).orElse(null);
                    Facultad facultad = solicitud == null ? null
                            : facultadRepository.findByCodigo(solicitud.getFacultadCodigo()).orElse(null);
                    return new DocumentoVerificacionResponse(
                            documento.getCodigoVerificacion(), true,
                            solicitud == null ? null : solicitud.getCodigo(),
                            tramite == null ? null : tramite.getNombre(),
                            facultad == null ? null : facultad.getNombre(),
                            nombreCompleto(usuario), documento.getEmitidoEn());
                })
                .orElseGet(() -> new DocumentoVerificacionResponse(codigo, false, null, null, null, null, null));
    }

    private DocumentoEmitidoResponse generar(KipuSolicitud solicitud) {
        KipuTramite tramite = tramiteRepository.findById(solicitud.getTramiteId()).orElse(null);
        Usuario usuario = usuarioRepository.findById(solicitud.getUsuarioId()).orElse(null);
        Facultad facultad = facultadRepository.findByCodigo(solicitud.getFacultadCodigo()).orElse(null);
        String nombreTramite = tramite == null ? "Trámite Kipu" : tramite.getNombre();
        String facultadNombre = facultad == null ? solicitud.getFacultadCodigo() : facultad.getNombre();
        String solicitante = nombreCompleto(usuario);
        String documento = usuario == null || usuario.getPersona() == null
                ? "" : usuario.getPersona().getNumeroDocumento();
        String codigo = "KIPU-" + UUID.randomUUID().toString().replace("-", "")
                .substring(0, 12).toUpperCase(Locale.ROOT);
        String archivoNombre = "Constancia - " + solicitud.getCodigo() + ".pdf";

        byte[] pdf = generarPdf(solicitud, nombreTramite, facultadNombre, solicitante, documento, codigo);
        KipuDocumentoService.Guardado guardado = documentoService.guardarBytes(pdf, "emitidos", "pdf",
                archivoNombre);
        KipuDocumentoEmitido entidad = new KipuDocumentoEmitido();
        entidad.setSolicitudId(solicitud.getId());
        entidad.setNombre("Constancia de trámite aprobado");
        entidad.setArchivo(guardado.ruta());
        entidad.setArchivoNombre(archivoNombre);
        entidad.setCodigoVerificacion(codigo);
        documentoRepository.save(entidad);
        return aResponse(entidad);
    }

    private byte[] generarPdf(KipuSolicitud solicitud, String tramite, String facultad, String solicitante,
                              String documento, String codigo) {
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Document pdf = new Document(PageSize.A4, 60, 60, 60, 60);
            PdfWriter.getInstance(pdf, salida);
            pdf.open();

            Font marca = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, AZUL);
            Font tenue = FontFactory.getFont(FontFactory.HELVETICA, 9, GRIS);
            Font titulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, AZUL);
            Font subtitulo = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, GRIS);
            Font cuerpo = FontFactory.getFont(FontFactory.HELVETICA, 11, Color.BLACK);

            Paragraph encabezado = new Paragraph("UNIVERSIDAD NACIONAL MAYOR DE SAN MARCOS", marca);
            encabezado.setAlignment(Element.ALIGN_CENTER);
            pdf.add(encabezado);
            Paragraph sistema = new Paragraph("SaYana · Kipu · Trámites en línea", tenue);
            sistema.setAlignment(Element.ALIGN_CENTER);
            pdf.add(sistema);
            pdf.add(new Paragraph(" "));

            Paragraph cabecera = new Paragraph("CONSTANCIA DE TRÁMITE APROBADO", titulo);
            cabecera.setAlignment(Element.ALIGN_CENTER);
            pdf.add(cabecera);
            Paragraph codigoSolicitud = new Paragraph(solicitud.getCodigo(), subtitulo);
            codigoSolicitud.setAlignment(Element.ALIGN_CENTER);
            pdf.add(codigoSolicitud);
            pdf.add(new Paragraph(" "));
            pdf.add(new Paragraph(" "));

            pdf.add(new Paragraph("Se deja constancia que la solicitud registrada por:", cuerpo));
            pdf.add(new Paragraph(" "));
            pdf.add(new Paragraph("Solicitante: " + solicitante, cuerpo));
            pdf.add(new Paragraph("Documento: " + (documento == null ? "" : documento), cuerpo));
            pdf.add(new Paragraph("Facultad / dependencia: " + facultad, cuerpo));
            pdf.add(new Paragraph("Trámite: " + tramite, cuerpo));
            pdf.add(new Paragraph("Asunto: " + solicitud.getAsunto(), cuerpo));
            pdf.add(new Paragraph("Fecha de aprobación: " + solicitud.getActualizadoEn().format(FECHA), cuerpo));
            pdf.add(new Paragraph(" "));
            pdf.add(new Paragraph("ha sido revisada y APROBADA por la mesa de partes de Kipu.", cuerpo));
            pdf.add(new Paragraph(" "));
            pdf.add(new Paragraph("Código de verificación: " + codigo, subtitulo));
            pdf.add(new Paragraph("Verifica este documento en: " + verificacionUrl + "/" + codigo, tenue));
            pdf.add(new Paragraph(" "));
            pdf.add(new Paragraph(" "));

            Image qr = Image.getInstance(qr(verificacionUrl + "/" + codigo));
            qr.scaleToFit(110, 110);
            qr.setAlignment(Element.ALIGN_RIGHT);
            pdf.add(qr);

            Paragraph pie = new Paragraph("Documento generado automáticamente por SaYana Kipu.", tenue);
            pie.setAlignment(Element.ALIGN_CENTER);
            pdf.add(pie);

            pdf.close();
            return salida.toByteArray();
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "DOCUMENTO_NO_GENERADO",
                    "No se pudo generar el documento de la solicitud");
        }
    }

    private byte[] qr(String contenido) {
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            var matriz = new QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, 220, 220);
            MatrixToImageWriter.writeToStream(matriz, "PNG", salida);
            return salida.toByteArray();
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "QR_NO_GENERADO",
                    "No se pudo generar el código QR");
        }
    }

    private String nombreCompleto(Usuario usuario) {
        if (usuario == null || usuario.getPersona() == null) {
            return "Solicitante";
        }
        Persona persona = usuario.getPersona();
        if (persona.getRazonSocial() != null && !persona.getRazonSocial().isBlank()) {
            return persona.getRazonSocial();
        }
        String nombre = ((persona.getNombres() == null ? "" : persona.getNombres()) + " "
                + (persona.getApellidos() == null ? "" : persona.getApellidos())).trim();
        return nombre.isBlank() ? "Solicitante" : nombre;
    }

    private DocumentoEmitidoResponse aResponse(KipuDocumentoEmitido documento) {
        return new DocumentoEmitidoResponse(documento.getId(), documento.getNombre(),
                documento.getArchivoNombre(), documento.getCodigoVerificacion(), documento.getEmitidoEn(),
                "/api/kipu/solicitudes/" + documento.getSolicitudId() + "/documentos/" + documento.getId()
                        + "/archivo");
    }

    public record ArchivoDocumento(byte[] contenido, String nombre) {
    }
}

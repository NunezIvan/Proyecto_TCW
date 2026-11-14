package pe.edu.unmsm.sayana.hubidentity.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Image;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfGState;
import com.lowagie.text.pdf.PdfPageEventHelper;
import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;
import pe.edu.unmsm.sayana.hubidentity.domain.Comprobante;
import pe.edu.unmsm.sayana.hubidentity.domain.ComprobanteItem;

@Service
public class ComprobantePdfService {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm 'hrs'", new Locale("es", "PE"));
    private static final DateTimeFormatter FECHA_QR = DateTimeFormatter.ofPattern("dd/MM/yyyy", new Locale("es", "PE"));
    private static final String RUC_UNMSM = "20148092282";
    private static final String RAZON_SOCIAL = "UNIVERSIDAD NACIONAL MAYOR DE SAN MARCOS";
    private static final String DIRECCION = "CAL. GERMAN AMEZAGA NRO. 375 OTROS LIMA - LIMA - LIMA";
    private static final String FACULTAD = "FACULTAD DE ING. DE SISTEMAS E INFORMATICA";
    private static final String DIRECCION_FACULTAD = "AV. VENEZUELA NRO. SN INT. 0061 (AV.VENEZUELA CDRA.34)";

    public byte[] generar(Comprobante comprobante, List<ComprobanteItem> items) {
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            Document documento = new Document(new Rectangle(595, 470), 30, 30, 22, 22);
            PdfWriter writer = PdfWriter.getInstance(documento, salida);
            byte[] logo = logoBytes(comprobante.getSubsistema());
            if (logo != null) {
                writer.setPageEvent(new MarcaAgua(logo));
            }
            documento.open();

            PdfPTable marca = marca(comprobante, logo);
            if (marca != null) {
                documento.add(marca);
                documento.add(espacio(4));
            }

            documento.add(encabezado(comprobante));
            documento.add(espacio(6));
            documento.add(datosCliente(comprobante));
            documento.add(espacio(4));
            documento.add(tablaItems(items));
            documento.add(espacio(6));
            documento.add(observacion(comprobante));
            documento.add(espacio(6));
            documento.add(pie(comprobante));
            documento.add(espacio(6));

            Font negrita = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8);
            Paragraph son = new Paragraph(son(comprobante.getTotal()), negrita);
            son.setAlignment(Element.ALIGN_RIGHT);
            documento.add(son);

            documento.close();
            return salida.toByteArray();
        } catch (Exception ex) {
            throw new IllegalStateException("No se pudo generar el PDF del comprobante", ex);
        }
    }

    private PdfPTable marca(Comprobante comprobante, byte[] logoBytes) throws Exception {
        if (logoBytes == null) {
            return null;
        }
        PdfPTable tabla = new PdfPTable(new float[] { 30, 70 });
        tabla.setWidthPercentage(100);

        Image logo = Image.getInstance(logoBytes);
        logo.scaleToFit(78, 32);
        PdfPCell izquierda = new PdfPCell();
        izquierda.setBorder(Rectangle.NO_BORDER);
        izquierda.setPadding(0);
        izquierda.addElement(logo);
        tabla.addCell(izquierda);

        Font fuente = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7, colorSub(comprobante.getSubsistema()));
        Paragraph etiqueta = new Paragraph("EMITIDO EN SAYANA · " + nombreSub(comprobante.getSubsistema()), fuente);
        etiqueta.setAlignment(Element.ALIGN_RIGHT);
        PdfPCell derecha = new PdfPCell();
        derecha.setBorder(Rectangle.NO_BORDER);
        derecha.setVerticalAlignment(Element.ALIGN_MIDDLE);
        derecha.addElement(etiqueta);
        tabla.addCell(derecha);
        return tabla;
    }

    private byte[] logoBytes(String subsistema) {
        String sub = subsistema == null ? "" : subsistema.toLowerCase(Locale.ROOT);
        try (InputStream entrada = getClass().getResourceAsStream("/brand/" + sub + "-logo.png")) {
            return entrada == null ? null : entrada.readAllBytes();
        } catch (Exception ex) {
            return null;
        }
    }

    private Color colorSub(String subsistema) {
        if ("KIPU".equalsIgnoreCase(subsistema)) {
            return new Color(29, 112, 214);
        }
        if ("KANCHA".equalsIgnoreCase(subsistema)) {
            return new Color(67, 56, 202);
        }
        return new Color(13, 159, 110);
    }

    private String nombreSub(String subsistema) {
        if (subsistema == null || subsistema.isBlank()) {
            return "SaYana";
        }
        String valor = subsistema.toLowerCase(Locale.ROOT);
        return Character.toUpperCase(valor.charAt(0)) + valor.substring(1);
    }

    private static final class MarcaAgua extends PdfPageEventHelper {
        private final byte[] bytes;

        MarcaAgua(byte[] bytes) {
            this.bytes = bytes;
        }

        @Override
        public void onStartPage(PdfWriter writer, Document document) {
            try {
                Image logo = Image.getInstance(bytes);
                float ancho = 190f;
                float alto = ancho * logo.getHeight() / logo.getWidth();
                float x = (document.getPageSize().getWidth() - ancho) / 2;
                float y = (document.getPageSize().getHeight() - alto) / 2;
                PdfContentByte lienzo = writer.getDirectContentUnder();
                PdfGState estado = new PdfGState();
                estado.setFillOpacity(0.06f);
                estado.setStrokeOpacity(0.06f);
                lienzo.saveState();
                lienzo.setGState(estado);
                lienzo.addImage(logo, ancho, 0, 0, alto, x, y);
                lienzo.restoreState();
            } catch (Exception ignored) {
                // La marca de agua es opcional: si falla, el comprobante se genera igual.
            }
        }
    }

    private PdfPTable encabezado(Comprobante comprobante) throws Exception {
        PdfPTable tabla = new PdfPTable(new float[] { 62, 38 });
        tabla.setWidthPercentage(100);

        Font nombre = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
        Font direccion = FontFactory.getFont(FontFactory.HELVETICA, 7, Color.DARK_GRAY);
        PdfPCell izquierda = new PdfPCell();
        izquierda.setBorder(Rectangle.NO_BORDER);
        izquierda.addElement(centrado(RAZON_SOCIAL, nombre));
        izquierda.addElement(centrado(DIRECCION, direccion));
        izquierda.addElement(centrado(FACULTAD, nombre));
        izquierda.addElement(centrado(DIRECCION_FACULTAD, direccion));
        tabla.addCell(izquierda);

        PdfPTable caja = new PdfPTable(1);
        caja.setWidthPercentage(100);
        PdfPCell interior = new PdfPCell();
        interior.setBorder(Rectangle.BOX);
        interior.setBorderWidth(1f);
        interior.setBorderColor(new Color(30, 52, 120));
        interior.setPadding(6);
        interior.addElement(centrado("R.U.C. N° " + RUC_UNMSM, FontFactory.getFont(FontFactory.HELVETICA, 7)));
        interior.addElement(centrado(comprobante.getTipo().equals("FACTURA") ? "FACTURA" : "BOLETA DE VENTA ELECTRÓNICA",
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9)));
        interior.addElement(centrado(comprobante.getSerie() + " - " + comprobante.getNumero(),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8)));
        caja.addCell(interior);
        PdfPCell derecha = new PdfPCell(caja);
        derecha.setBorder(Rectangle.NO_BORDER);
        tabla.addCell(derecha);
        return tabla;
    }

    private PdfPTable datosCliente(Comprobante comprobante) {
        PdfPTable tabla = new PdfPTable(new float[] { 55, 45 });
        tabla.setWidthPercentage(100);
        Font etiqueta = FontFactory.getFont(FontFactory.HELVETICA, 7, new Color(90, 110, 160));
        Font valor = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8);
        Font valorNormal = FontFactory.getFont(FontFactory.HELVETICA, 7, Color.DARK_GRAY);

        PdfPCell izquierda = new PdfPCell();
        izquierda.setBorder(Rectangle.NO_BORDER);
        izquierda.addElement(new Paragraph("Cliente:", etiqueta));
        izquierda.addElement(new Paragraph(texto(comprobante.getClienteNombre()), valor));
        izquierda.addElement(new Paragraph(texto(comprobante.getDocTipo()) + " " + texto(comprobante.getDocNumero()), valorNormal));
        tabla.addCell(izquierda);

        PdfPCell derecha = new PdfPCell();
        derecha.setBorder(Rectangle.NO_BORDER);
        derecha.addElement(linea("Fecha de emisión:", comprobante.getEmitidoEn() == null ? "" : FECHA.format(comprobante.getEmitidoEn()), valor));
        derecha.addElement(linea("Moneda:", "SOLES", valor));
        derecha.addElement(linea("Unidad:", texto(comprobante.getUnidad()), valorNormal));
        tabla.addCell(derecha);
        return tabla;
    }

    private PdfPTable tablaItems(List<ComprobanteItem> items) {
        PdfPTable tabla = new PdfPTable(new float[] { 50, 32, 250, 78, 88 });
        tabla.setWidthPercentage(100);
        Font cabecera = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7);
        Color fondo = new Color(238, 242, 250);
        for (String titulo : new String[] { "Medida", "Cant.", "Descripción", "Precio Unitario", "Importe de venta" }) {
            PdfPCell celda = new PdfPCell(new Phrase(titulo, cabecera));
            celda.setBackgroundColor(fondo);
            celda.setBorderColor(new Color(180, 190, 210));
            celda.setPadding(4);
            celda.setHorizontalAlignment(titulo.equals("Descripción") ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
            tabla.addCell(celda);
        }
        Font cuerpo = FontFactory.getFont(FontFactory.HELVETICA, 7);
        for (ComprobanteItem item : items) {
            tabla.addCell(celda(texto(item.getMedida()), cuerpo, Element.ALIGN_CENTER));
            tabla.addCell(celda(String.valueOf(item.getCantidad()), cuerpo, Element.ALIGN_CENTER));
            tabla.addCell(celda(texto(item.getDescripcion()), cuerpo, Element.ALIGN_LEFT));
            tabla.addCell(celda(monto(item.getPrecioUnitario()), cuerpo, Element.ALIGN_RIGHT));
            tabla.addCell(celda(monto(item.getImporte()), cuerpo, Element.ALIGN_RIGHT));
        }
        return tabla;
    }

    private Paragraph observacion(Comprobante comprobante) {
        Font etiqueta = FontFactory.getFont(FontFactory.HELVETICA, 7, new Color(90, 110, 160));
        Paragraph p = new Paragraph();
        p.add(new com.lowagie.text.Chunk("Observación:  ", etiqueta));
        p.add(new com.lowagie.text.Chunk(texto(comprobante.getObservacion()), FontFactory.getFont(FontFactory.HELVETICA, 8)));
        return p;
    }

    private PdfPTable pie(Comprobante comprobante) throws Exception {
        PdfPTable tabla = new PdfPTable(new float[] { 40, 60 });
        tabla.setWidthPercentage(100);

        PdfPCell qr = new PdfPCell();
        qr.setBorder(Rectangle.NO_BORDER);
        qr.setVerticalAlignment(Element.ALIGN_MIDDLE);
        qr.addElement(qr(comprobante));
        qr.addElement(new Paragraph("Verifica en sayana.unmsm.edu.pe",
                FontFactory.getFont(FontFactory.HELVETICA, 6, Color.GRAY)));
        tabla.addCell(qr);

        BigDecimal subtotal = valor(comprobante.getSubtotal(), comprobante.getTotal());
        BigDecimal igv = comprobante.getIgv() == null ? BigDecimal.ZERO : comprobante.getIgv();
        BigDecimal total = valor(comprobante.getTotal(), subtotal);
        PdfPTable totales = new PdfPTable(new float[] { 70, 30 });
        totales.setWidthPercentage(100);
        Font etiqueta = FontFactory.getFont(FontFactory.HELVETICA, 7, new Color(90, 110, 160));
        Font valor = FontFactory.getFont(FontFactory.HELVETICA, 7);
        Font totalFuente = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
        totales.addCell(totalCelda("OPERACIONES GRAVADAS", monto(BigDecimal.ZERO), etiqueta, valor, false));
        totales.addCell(totalCelda("OPERACIONES EXONERADAS", monto(subtotal), etiqueta, valor, false));
        totales.addCell(totalCelda("OPERACIONES INAFECTAS", monto(BigDecimal.ZERO), etiqueta, valor, false));
        totales.addCell(totalCelda("SUBTOTAL VENTAS", monto(subtotal), etiqueta, valor, false));
        totales.addCell(totalCelda("ANTICIPOS", monto(BigDecimal.ZERO), etiqueta, valor, false));
        totales.addCell(totalCelda("VALOR VENTA", monto(subtotal), etiqueta, valor, false));
        totales.addCell(totalCelda("I.G.V. (18%)", monto(igv), etiqueta, valor, false));
        totales.addCell(totalCelda("I.C.B.P.E.R.", monto(BigDecimal.ZERO), etiqueta, valor, false));
        totales.addCell(totalCelda("IMPORTE TOTAL:", monto(total), etiqueta, totalFuente, true));
        PdfPCell derecha = new PdfPCell(totales);
        derecha.setBorder(Rectangle.NO_BORDER);
        tabla.addCell(derecha);
        return tabla;
    }

    private PdfPCell totalCelda(String etiquetaTexto, String valorTexto, Font etiqueta, Font valor, boolean fuerte) {
        PdfPCell celda = new PdfPCell();
        celda.setBorder(Rectangle.NO_BORDER);
        celda.setPadding(1);
        Paragraph p = new Paragraph();
        p.setAlignment(Element.ALIGN_RIGHT);
        p.add(new com.lowagie.text.Chunk(etiquetaTexto + "   ", etiqueta));
        p.add(new com.lowagie.text.Chunk(valorTexto, valor));
        celda.addElement(p);
        return celda;
    }

    private Image qr(Comprobante comprobante) throws Exception {
        String contenido = String.join("|",
                "SAYANA", RUC_UNMSM, comprobante.getTipo(), comprobante.getSerie(), comprobante.getNumero(),
                monto(valor(comprobante.getTotal(), comprobante.getMonto())),
                comprobante.getEmitidoEn() == null ? "" : FECHA_QR.format(comprobante.getEmitidoEn()),
                texto(comprobante.getDocNumero()));
        var matriz = new QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, 200, 200);
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        MatrixToImageWriter.writeToStream(matriz, "PNG", png);
        Image imagen = Image.getInstance(png.toByteArray());
        imagen.scaleToFit(78, 78);
        return imagen;
    }

    private PdfPCell celda(String texto, Font fuente, int alineacion) {
        PdfPCell celda = new PdfPCell(new Phrase(texto, fuente));
        celda.setBorderColor(new Color(210, 216, 228));
        celda.setPadding(4);
        celda.setHorizontalAlignment(alineacion);
        return celda;
    }

    private Paragraph centrado(String texto, Font fuente) {
        Paragraph p = new Paragraph(texto, fuente);
        p.setAlignment(Element.ALIGN_CENTER);
        return p;
    }

    private Paragraph linea(String etiqueta, String valor, Font fuenteValor) {
        Font etiquetaFuente = FontFactory.getFont(FontFactory.HELVETICA, 7, new Color(90, 110, 160));
        Paragraph p = new Paragraph();
        p.add(new com.lowagie.text.Chunk(etiqueta + "  ", etiquetaFuente));
        p.add(new com.lowagie.text.Chunk(valor, fuenteValor));
        return p;
    }

    private Paragraph espacio(float alto) {
        Paragraph p = new Paragraph(" ");
        p.setLeading(alto);
        return p;
    }

    private String texto(String valor) {
        return valor == null || valor.isBlank() ? "-" : valor;
    }

    private BigDecimal valor(BigDecimal principal, BigDecimal alterno) {
        if (principal != null) {
            return principal;
        }
        return alterno == null ? BigDecimal.ZERO : alterno;
    }

    private String monto(BigDecimal valor) {
        if (valor == null) {
            return "0.00";
        }
        return valor.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    private String son(BigDecimal total) {
        BigDecimal base = valor(total, BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        int entero = base.intValue();
        int centavos = base.subtract(new BigDecimal(entero)).movePointRight(2).setScale(0, RoundingMode.HALF_UP).intValue();
        return "SON: " + (entero == 1 ? "UN" : letras(entero)) + " Y " + String.format("%02d", centavos) + "/100 SOLES";
    }

    private static final String[] UNIDADES = { "CERO", "UNO", "DOS", "TRES", "CUATRO", "CINCO", "SEIS", "SIETE", "OCHO",
            "NUEVE", "DIEZ", "ONCE", "DOCE", "TRECE", "CATORCE", "QUINCE", "DIECISEIS", "DIECISIETE", "DIECIOCHO", "DIECINUEVE" };
    private static final String[] DECENAS = { "", "", "VEINTE", "TREINTA", "CUARENTA", "CINCUENTA", "SESENTA", "SETENTA",
            "OCHENTA", "NOVENTA" };
    private static final String[] CENTENAS = { "", "CIENTO", "DOSCIENTOS", "TRESCIENTOS", "CUATROCIENTOS", "QUINIENTOS",
            "SEISCIENTOS", "SETECIENTOS", "OCHOCIENTOS", "NOVECIENTOS" };

    private static String letras(int numero) {
        if (numero == 0) {
            return "CERO";
        }
        if (numero < 20) {
            return UNIDADES[numero];
        }
        if (numero < 100) {
            int decena = numero / 10;
            int unidad = numero % 10;
            if (unidad == 0) {
                return DECENAS[decena];
            }
            return decena == 2 ? "VEINTI" + UNIDADES[unidad] : DECENAS[decena] + " Y " + UNIDADES[unidad];
        }
        if (numero < 1000) {
            int centena = numero / 100;
            int resto = numero % 100;
            String base = (centena == 1 && resto == 0) ? "CIEN" : CENTENAS[centena];
            return resto == 0 ? base : base + " " + letras(resto);
        }
        int miles = numero / 1000;
        int resto = numero % 1000;
        String base = miles == 1 ? "MIL" : letras(miles) + " MIL";
        return resto == 0 ? base : base + " " + letras(resto);
    }
}

package com.itpn.scvi.util;

import com.itpn.scvi.modelo.Docente;
import com.itpn.scvi.modelo.Empresa;
import com.itpn.scvi.modelo.Materia;
import com.itpn.scvi.modelo.Visita;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

public class GeneradorPDF {

    private static final String CARPETA_DOCS = System.getProperty("user.dir") + File.separator + "documentos";

    private static final Color AZUL_TECNM   = new Color(27, 57, 106);
    private static final Color GUINDA_ITPN  = new Color(136, 19, 55);
    private static final Color GRIS_OSCURO  = new Color(15, 23, 42);
    private static final Color GRIS_TEXTO   = new Color(51, 65, 85);
    private static final Color GRIS_SUAVE   = new Color(100, 116, 139);
    private static final Color FONDO_CELDA  = new Color(241, 245, 249);
    private static final Color FONDO_ZEBRA  = new Color(248, 250, 252);
    private static final Color BORDE_TABLA  = new Color(203, 213, 225);

    private static void crearCarpeta() {
        File carpeta = new File(CARPETA_DOCS);
        if (!carpeta.exists()) carpeta.mkdirs();
    }

    private static String textoSeguro(String valor, String respaldo) {
        return (valor != null && !valor.trim().isEmpty()) ? valor.trim() : respaldo;
    }

    private static class MembreteInstitucional extends PdfPageEventHelper {
        private final String folioTexto;

        MembreteInstitucional(String folioTexto) {
            this.folioTexto = folioTexto;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            try {
                PdfPTable header = new PdfPTable(1);
                header.setTotalWidth(document.right() - document.left());
                header.setLockedWidth(true);

                Font fTec = new Font(Font.HELVETICA, 11, Font.BOLD, AZUL_TECNM);
                Font fInst = new Font(Font.HELVETICA, 10, Font.BOLD, GUINDA_ITPN);
                Font fDepto = new Font(Font.HELVETICA, 8.5f, Font.NORMAL, GRIS_SUAVE);

                Paragraph pHeader = new Paragraph();
                pHeader.setAlignment(Element.ALIGN_CENTER);
                pHeader.add(new Chunk("TECNOLÓGICO NACIONAL DE MÉXICO\n", fTec));
                pHeader.add(new Chunk("Instituto Tecnológico de Piedras Negras\n", fInst));
                pHeader.add(new Chunk("Subdirección de Planeación y Vinculación  •  Departamento de Gestión Tecnológica y Vinculación", fDepto));

                PdfPCell cellHeader = new PdfPCell(pHeader);
                cellHeader.setBorder(Rectangle.BOTTOM);
                cellHeader.setBorderColorBottom(AZUL_TECNM);
                cellHeader.setBorderWidthBottom(1.5f);
                cellHeader.setPaddingBottom(8f);
                cellHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
                header.addCell(cellHeader);

                header.writeSelectedRows(0, -1, document.left(), document.top() + 58, writer.getDirectContent());

                PdfPTable footer = new PdfPTable(2);
                footer.setTotalWidth(document.right() - document.left());
                footer.setWidths(new float[]{78f, 22f});
                footer.setLockedWidth(true);

                Font fFoot = new Font(Font.HELVETICA, 7.5f, Font.NORMAL, GRIS_SUAVE);
                Font fFootBold = new Font(Font.HELVETICA, 7.5f, Font.BOLD, AZUL_TECNM);

                PdfPCell cIzq = new PdfPCell(new Phrase(
                        "Carretera Piedras Negras - Acuña Km. 3.5, C.P. 26090, Piedras Negras, Coahuila, México  •  SCVI-ITPN",
                        fFoot
                ));
                cIzq.setBorder(Rectangle.TOP);
                cIzq.setBorderColorTop(BORDE_TABLA);
                cIzq.setPaddingTop(5f);
                cIzq.setHorizontalAlignment(Element.ALIGN_LEFT);

                PdfPCell cDer = new PdfPCell(new Phrase(
                        folioTexto + "   |   Pág. " + writer.getPageNumber(),
                        fFootBold
                ));
                cDer.setBorder(Rectangle.TOP);
                cDer.setBorderColorTop(BORDE_TABLA);
                cDer.setPaddingTop(5f);
                cDer.setHorizontalAlignment(Element.ALIGN_RIGHT);

                footer.addCell(cIzq);
                footer.addCell(cDer);
                footer.writeSelectedRows(0, -1, document.left(), document.bottom() - 12, writer.getDirectContent());

            } catch (Exception ignored) {
            }
        }
    }

    public static String generarReporteGeneral(Visita v, Docente d, Empresa e, Materia m, List<Object[]> alumnos) {
        return generarReporteGeneral(v, d, e, m, "Asignado por Coordinación", alumnos);
    }

    public static String generarReporteGeneral(Visita v, Docente d, Empresa e, Materia m, String infoTransporte, List<Object[]> alumnos) {
        crearCarpeta();
        String ruta = CARPETA_DOCS + File.separator + "V-" + v.getIdVisita() + "_Reporte_General.pdf";
        try {
            Document document = new Document(PageSize.LETTER, 50, 50, 95, 55);
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(ruta));
            writer.setPageEvent(new MembreteInstitucional("Reporte General • V-" + v.getIdVisita()));
            document.open();

            Font fontTituloDoc = new Font(Font.HELVETICA, 14, Font.BOLD, AZUL_TECNM);
            Font fontSubDoc    = new Font(Font.HELVETICA, 9.5f, Font.NORMAL, GRIS_SUAVE);
            Font fontSec       = new Font(Font.HELVETICA, 10, Font.BOLD, AZUL_TECNM);
            Font fontNormal    = new Font(Font.HELVETICA, 9.5f, Font.NORMAL, GRIS_TEXTO);
            Font fontNegrita   = new Font(Font.HELVETICA, 9.5f, Font.BOLD, GRIS_OSCURO);

            Paragraph titulo = new Paragraph("REPORTE GENERAL DE VISITA INDUSTRIAL", fontTituloDoc);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);

            Paragraph sub = new Paragraph("Evidencia Académica y Control de Asistencia  •  Folio V-" + v.getIdVisita(), fontSubDoc);
            sub.setAlignment(Element.ALIGN_CENTER);
            sub.setSpacingAfter(14f);
            document.add(sub);

            document.add(crearEncabezadoSeccion("1. DATOS GENERALES DE LA VISITA", fontSec));

            String nombreDocente = (textoSeguro(d.getNombres(), "") + " " + textoSeguro(d.getApellidoP(), "")).trim();
            int totalAsistentes = alumnos != null ? alumnos.size() : 0;

            PdfPTable tablaInfo = new PdfPTable(4);
            tablaInfo.setWidthPercentage(100);
            tablaInfo.setWidths(new float[]{22f, 33f, 20f, 25f});
            tablaInfo.setSpacingBefore(6f);
            tablaInfo.setSpacingAfter(12f);

            // AGREGAMOS CARRERA, GRUPO Y SEMESTRE AL PDF
            agregarCeldaDoble(tablaInfo, "Empresa Receptora:", textoSeguro(e.getNombre(), "N/A"), "Folio:", "V-" + v.getIdVisita());
            agregarCeldaDoble(tablaInfo, "Docente Responsable:", nombreDocente, "Fecha:", String.valueOf(v.getFecha()));
            agregarCeldaDoble(tablaInfo, "Asignatura:", textoSeguro(m.getNombre(), "N/A"), "Hora:", v.getHora() + " hrs");

            String infoGrupo = "Carrera: " + textoSeguro(v.getCarrera(), "N/A") + " | " +
                    "Grupo: " + textoSeguro(v.getGrupo(), "N/A") + " | " +
                    "Semestre: " + v.getSemestre();

            agregarCeldaDoble(tablaInfo, "Transporte / Operador:", textoSeguro(infoTransporte, "Asignado"), "Asistentes:", totalAsistentes + " alumno(s)");

            document.add(tablaInfo);

            // Imprimimos los datos académicos abajo de la tabla general para que se vea limpio
            PdfPTable tablaAcademica = new PdfPTable(1);
            tablaAcademica.setWidthPercentage(100);
            tablaAcademica.setSpacingBefore(0f);
            tablaAcademica.setSpacingAfter(14f);
            PdfPCell cellAcademica = new PdfPCell(new Phrase(infoGrupo, new Font(Font.HELVETICA, 9.5f, Font.BOLD, AZUL_TECNM)));
            cellAcademica.setBackgroundColor(new Color(239, 246, 255)); // Fondo azul muy claro
            cellAcademica.setBorderColor(BORDE_TABLA);
            cellAcademica.setPadding(8f);
            cellAcademica.setHorizontalAlignment(Element.ALIGN_CENTER);
            tablaAcademica.addCell(cellAcademica);
            document.add(tablaAcademica);

            document.add(crearEncabezadoSeccion("2. OBJETIVO ACADÉMICO DE LA VISITA", fontSec));

            PdfPTable tablaObj = new PdfPTable(1);
            tablaObj.setWidthPercentage(100);
            tablaObj.setSpacingBefore(6f);
            tablaObj.setSpacingAfter(14f);

            PdfPCell cellObj = new PdfPCell(new Phrase(textoSeguro(v.getProposito(), "Sin objetivo registrado."), fontNormal));
            cellObj.setBackgroundColor(FONDO_ZEBRA);
            cellObj.setBorderColor(BORDE_TABLA);
            cellObj.setPadding(10f);
            tablaObj.addCell(cellObj);
            document.add(tablaObj);

            document.add(crearEncabezadoSeccion("3. RELACIÓN DE ESTUDIANTES ASISTENTES", fontSec));

            PdfPTable tablaAlumnos = new PdfPTable(5);
            tablaAlumnos.setWidthPercentage(100);
            tablaAlumnos.setWidths(new float[]{8f, 14f, 44f, 20f, 14f});
            tablaAlumnos.setSpacingBefore(6f);
            tablaAlumnos.setSpacingAfter(14f);
            tablaAlumnos.setHeaderRows(1);

            String[] encabezados = {"No.", "ID", "Nombre del Estudiante", "NSS (IMSS)", "Estatus"};
            Font fontTh = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
            for (int i = 0; i < encabezados.length; i++) {
                PdfPCell th = new PdfPCell(new Phrase(encabezados[i], fontTh));
                th.setBackgroundColor(AZUL_TECNM);
                th.setBorderColor(AZUL_TECNM);
                th.setPadding(7f);
                th.setHorizontalAlignment(i == 2 ? Element.ALIGN_LEFT : Element.ALIGN_CENTER);
                tablaAlumnos.addCell(th);
            }

            if (alumnos == null || alumnos.isEmpty()) {
                PdfPCell vacio = new PdfPCell(new Phrase("No se registraron alumnos con asistencia confirmada para esta visita.", fontNormal));
                vacio.setColspan(5);
                vacio.setHorizontalAlignment(Element.ALIGN_CENTER);
                vacio.setPadding(12f);
                vacio.setBorderColor(BORDE_TABLA);
                tablaAlumnos.addCell(vacio);
            } else {
                int num = 1;
                for (Object[] al : alumnos) {
                    Color bg = (num % 2 == 0) ? FONDO_ZEBRA : Color.WHITE;
                    String idStr = al.length > 0 && al[0] != null ? String.valueOf(al[0]) : "-";
                    String nomStr = al.length > 1 && al[1] != null ? String.valueOf(al[1]) : "-";
                    String nssStr = (al.length > 2 && al[2] != null && !String.valueOf(al[2]).trim().isEmpty())
                            ? String.valueOf(al[2]) : "Registrado";

                    agregarCeldaAlumno(tablaAlumnos, String.valueOf(num), bg, Element.ALIGN_CENTER, fontNormal);
                    agregarCeldaAlumno(tablaAlumnos, idStr, bg, Element.ALIGN_CENTER, fontNormal);
                    agregarCeldaAlumno(tablaAlumnos, nomStr, bg, Element.ALIGN_LEFT, fontNegrita);
                    agregarCeldaAlumno(tablaAlumnos, nssStr, bg, Element.ALIGN_CENTER, fontNormal);
                    agregarCeldaAlumno(tablaAlumnos, "Asistió", bg, Element.ALIGN_CENTER, new Font(Font.HELVETICA, 8.5f, Font.BOLD, new Color(6, 95, 70)));
                    num++;
                }
            }
            document.add(tablaAlumnos);

            document.add(crearEncabezadoSeccion("4. CONCLUSIONES Y OBSERVACIONES GENERALES", fontSec));

            Paragraph obs = new Paragraph(
                    "La visita industrial se llevó a cabo conforme al programa autorizado, cumpliendo satisfactoriamente con los objetivos " +
                            "académicos de la asignatura y fortaleciendo la vinculación entre el Instituto Tecnológico de Piedras Negras y " +
                            textoSeguro(e.getNombre(), "la empresa receptora") + ".",
                    fontNormal
            );
            obs.setAlignment(Element.ALIGN_JUSTIFIED);
            obs.setSpacingBefore(6f);
            obs.setSpacingAfter(28f);
            document.add(obs);

            PdfPTable tablaFirmas = new PdfPTable(2);
            tablaFirmas.setWidthPercentage(100);
            tablaFirmas.setWidths(new float[]{50f, 50f});

            tablaFirmas.addCell(crearCeldaFirma(nombreDocente, "Docente Responsable de la Visita"));
            tablaFirmas.addCell(crearCeldaFirma("M.C. Flor de María Rivera Sánchez", "Vo. Bo. Gestión Tecnológica y Vinculación"));
            document.add(tablaFirmas);

            document.close();
            return ruta;
        } catch (Exception ex) {
            System.err.println("Error Reporte General: " + ex.getMessage());
            return null;
        }
    }

    private static void agregarCeldaDoble(PdfPTable tabla, String l1, String v1, String l2, String v2) {
        Font fLbl = new Font(Font.HELVETICA, 8.5f, Font.BOLD, GRIS_OSCURO);
        Font fVal = new Font(Font.HELVETICA, 8.5f, Font.NORMAL, GRIS_TEXTO);

        PdfPCell c1 = new PdfPCell(new Phrase(l1, fLbl));
        c1.setBackgroundColor(FONDO_CELDA);
        c1.setBorderColor(BORDE_TABLA);
        c1.setPadding(6f);

        PdfPCell c2 = new PdfPCell(new Phrase(v1, fVal));
        c2.setBorderColor(BORDE_TABLA);
        c2.setPadding(6f);

        PdfPCell c3 = new PdfPCell(new Phrase(l2, fLbl));
        c3.setBackgroundColor(FONDO_CELDA);
        c3.setBorderColor(BORDE_TABLA);
        c3.setPadding(6f);

        PdfPCell c4 = new PdfPCell(new Phrase(v2, fVal));
        c4.setBorderColor(BORDE_TABLA);
        c4.setPadding(6f);

        tabla.addCell(c1);
        tabla.addCell(c2);
        tabla.addCell(c3);
        tabla.addCell(c4);
    }

    private static void agregarCeldaAlumno(PdfPTable tabla, String texto, Color bg, int align, Font fuente) {
        PdfPCell cell = new PdfPCell(new Phrase(texto, fuente));
        cell.setBackgroundColor(bg);
        cell.setBorderColor(BORDE_TABLA);
        cell.setPadding(6f);
        cell.setHorizontalAlignment(align);
        tabla.addCell(cell);
    }

    private static Paragraph crearEncabezadoSeccion(String titulo, Font fuente) {
        Paragraph p = new Paragraph(titulo, fuente);
        p.setSpacingBefore(4f);
        p.setSpacingAfter(2f);
        return p;
    }

    private static PdfPCell crearCeldaFirma(String nombre, String cargo) {
        Font fLinea  = new Font(Font.HELVETICA, 9, Font.BOLD, GRIS_OSCURO);
        Font fNombre = new Font(Font.HELVETICA, 9.5f, Font.BOLD, GRIS_OSCURO);
        Font fCargo  = new Font(Font.HELVETICA, 8.5f, Font.NORMAL, GRIS_SUAVE);

        Paragraph p = new Paragraph();
        p.setAlignment(Element.ALIGN_CENTER);
        p.add(new Chunk("____________________________________\n", fLinea));
        p.add(new Chunk(nombre + "\n", fNombre));
        p.add(new Chunk(cargo, fCargo));

        PdfPCell cell = new PdfPCell(p);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPaddingTop(14f);
        return cell;
    }
}
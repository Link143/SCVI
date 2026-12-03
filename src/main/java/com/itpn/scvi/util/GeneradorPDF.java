package com.itpn.scvi.util;

import com.itpn.scvi.modelo.Docente;
import com.itpn.scvi.modelo.Empresa;
import com.itpn.scvi.modelo.Materia;
import com.itpn.scvi.modelo.Visita;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class GeneradorPDF {

    private static final String CARPETA_DOCS = System.getProperty("user.dir") + File.separator + "documentos";

    // Paleta institucional TecNM / ITPN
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

    private static String formatearFechaLarga(java.util.Date fecha) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd 'de' MMMM 'de' yyyy", new Locale("es", "MX"));
        return sdf.format(fecha != null ? fecha : new java.util.Date());
    }

    private static int obtenerAnioActual() {
        return Calendar.getInstance().get(Calendar.YEAR);
    }

    // Encabezado y pie de página institucional automático en todas las hojas
    private static class MembreteInstitucional extends PdfPageEventHelper {
        private final String folioTexto;

        MembreteInstitucional(String folioTexto) {
            this.folioTexto = folioTexto;
        }

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            try {
                // --- ENCABEZADO SUPERIOR ---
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

                // --- PIE DE PÁGINA ---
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

    // =========================================================================
    // 1. CARTA DE PRESENTACIÓN (Generada al Aceptar la Visita en Coordinación)
    // =========================================================================
    public static String generarCartaPresentacion(Visita v, Docente d, Empresa e, Materia m) {
        crearCarpeta();
        String ruta = CARPETA_DOCS + File.separator + "V-" + v.getIdVisita() + "_Carta_Presentacion.pdf";
        try {
            Document document = new Document(PageSize.LETTER, 55, 55, 95, 55);
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(ruta));
            writer.setPageEvent(new MembreteInstitucional("Folio: V-" + v.getIdVisita()));
            document.open();

            Font fontMetaLabel = new Font(Font.HELVETICA, 9, Font.BOLD, AZUL_TECNM);
            Font fontMetaVal   = new Font(Font.HELVETICA, 9, Font.NORMAL, GRIS_OSCURO);
            Font fontNegrita   = new Font(Font.HELVETICA, 10.5f, Font.BOLD, GRIS_OSCURO);
            Font fontNormal    = new Font(Font.HELVETICA, 10.5f, Font.NORMAL, GRIS_TEXTO);
            Font fontSmall     = new Font(Font.HELVETICA, 9, Font.NORMAL, GRIS_SUAVE);

            // Bloque de oficio y fecha alineado a la derecha
            PdfPTable tablaOficio = new PdfPTable(2);
            tablaOficio.setWidthPercentage(54);
            tablaOficio.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tablaOficio.setWidths(new float[]{36f, 64f});
            tablaOficio.setSpacingAfter(16f);

            agregarFilaMeta(tablaOficio, "OFICIO No.:", "DGTV-VI-" + obtenerAnioActual() + "-0" + v.getIdVisita(), fontMetaLabel, fontMetaVal);
            agregarFilaMeta(tablaOficio, "ASUNTO:", "Presentación de Visita Industrial", fontMetaLabel, fontMetaVal);
            agregarFilaMeta(tablaOficio, "EXPEDIENTE:", "Folio V-" + v.getIdVisita(), fontMetaLabel, fontMetaVal);
            document.add(tablaOficio);

            Paragraph lugarFecha = new Paragraph("Piedras Negras, Coahuila a " + formatearFechaLarga(new java.util.Date()), fontNormal);
            lugarFecha.setAlignment(Element.ALIGN_RIGHT);
            lugarFecha.setSpacingAfter(16f);
            document.add(lugarFecha);

            // Destinatario
            String nombreEmpresa = textoSeguro(e.getNombre(), "Empresa Receptora");
            StringBuilder dirBuilder = new StringBuilder();
            if (e.getCalle() != null && !e.getCalle().trim().isEmpty()) {
                dirBuilder.append(e.getCalle().trim());
                if (e.getNumeroExt() != null && !e.getNumeroExt().trim().isEmpty()) {
                    dirBuilder.append(" #").append(e.getNumeroExt().trim());
                }
                if (e.getColonia() != null && !e.getColonia().trim().isEmpty()) {
                    dirBuilder.append(", Col. ").append(e.getColonia().trim());
                }
            }

            Paragraph destinatario = new Paragraph();
            destinatario.setSpacingAfter(14f);
            destinatario.add(new Chunk("C. DEPARTAMENTO DE RECURSOS HUMANOS / VINCULACIÓN\n", fontNegrita));
            destinatario.add(new Chunk(nombreEmpresa.toUpperCase() + "\n", fontNegrita));
            if (dirBuilder.length() > 0) {
                destinatario.add(new Chunk(dirBuilder + "\n", fontSmall));
            }
            if (e.getCorreo() != null && !e.getCorreo().trim().isEmpty()) {
                destinatario.add(new Chunk("Correo electrónico: " + e.getCorreo().trim() + "\n", fontSmall));
            }
            destinatario.add(new Chunk("P R E S E N T E.-", fontNegrita));
            document.add(destinatario);

            // Cuerpo formal
            String nombreDocente = textoSeguro(d.getNombres(), "") + " " + textoSeguro(d.getApellidoP(), "");
            String academia = textoSeguro(d.getAcademia(), "Ingeniería en Sistemas Computacionales");
            String materia = textoSeguro(m.getNombre(), "Asignatura Curricular");
            String proposito = textoSeguro(v.getProposito(), "Conocer los procesos operativos y tecnológicos de la empresa.");

            Paragraph p1 = new Paragraph(
                    "Por medio de la presente, reciba un cordial saludo y a su vez nos permitimos presentar al " +
                            "C. " + nombreDocente.trim() + ", docente adscrito a la academia de " + academia +
                            " de esta casa de estudios, quien solicita su amable autorización para realizar una práctica de visita industrial " +
                            "con un grupo de estudiantes de nuestra institución.",
                    fontNormal
            );
            p1.setAlignment(Element.ALIGN_JUSTIFIED);
            p1.setLeading(15f);
            p1.setSpacingAfter(12f);
            document.add(p1);

            // Tabla resumen de datos de la visita
            PdfPTable tablaDatos = new PdfPTable(2);
            tablaDatos.setWidthPercentage(100);
            tablaDatos.setWidths(new float[]{32f, 68f});
            tablaDatos.setSpacingAfter(14f);

            agregarFilaFicha(tablaDatos, "Folio de Visita:", "V-" + v.getIdVisita());
            agregarFilaFicha(tablaDatos, "Docente Responsable:", nombreDocente.trim());
            agregarFilaFicha(tablaDatos, "Academia / Área:", academia);
            agregarFilaFicha(tablaDatos, "Asignatura:", materia);
            agregarFilaFicha(tablaDatos, "Fecha y Hora Propuesta:", v.getFecha() + "   •   " + v.getHora() + " hrs");
            agregarFilaFicha(tablaDatos, "Objetivo Académico:", proposito);
            document.add(tablaDatos);

            Paragraph p2 = new Paragraph(
                    "El propósito de esta actividad es fortalecer las competencias profesionales de nuestros estudiantes mediante " +
                            "el contacto directo con el sector productivo, comprometiéndonos a respetar en todo momento las normas de seguridad, " +
                            "higiene y confidencialidad establecidas por su organización.\n\n" +
                            "Agradeciendo de antemano las atenciones y facilidades brindadas a la presente solicitud, quedo a sus apreciables órdenes.",
                    fontNormal
            );
            p2.setAlignment(Element.ALIGN_JUSTIFIED);
            p2.setLeading(15f);
            p2.setSpacingAfter(24f);
            document.add(p2);

            // Bloque de firma institucional
            agregarFirmaVinculacion(document, true);

            document.close();
            return ruta;
        } catch (Exception ex) {
            System.err.println("Error Carta Presentación: " + ex.getMessage());
            return null;
        }
    }

    // =========================================================================
    // 2. REPORTE GENERAL DE VISITA (Generado automáticamente al subir Acuse)
    // =========================================================================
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

            // Título del documento
            Paragraph titulo = new Paragraph("REPORTE GENERAL DE VISITA INDUSTRIAL", fontTituloDoc);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);

            Paragraph sub = new Paragraph("Evidencia Académica y Control de Asistencia  •  Folio V-" + v.getIdVisita(), fontSubDoc);
            sub.setAlignment(Element.ALIGN_CENTER);
            sub.setSpacingAfter(14f);
            document.add(sub);

            // Sección 1: Datos Generales
            document.add(crearEncabezadoSeccion("1. DATOS GENERALES DE LA VISITA", fontSec));

            String nombreDocente = (textoSeguro(d.getNombres(), "") + " " + textoSeguro(d.getApellidoP(), "")).trim();
            int totalAsistentes = alumnos != null ? alumnos.size() : 0;

            PdfPTable tablaInfo = new PdfPTable(4);
            tablaInfo.setWidthPercentage(100);
            tablaInfo.setWidths(new float[]{22f, 33f, 20f, 25f});
            tablaInfo.setSpacingBefore(6f);
            tablaInfo.setSpacingAfter(12f);

            agregarCeldaDoble(tablaInfo, "Empresa Receptora:", textoSeguro(e.getNombre(), "N/A"), "Folio:", "V-" + v.getIdVisita());
            agregarCeldaDoble(tablaInfo, "Docente Responsable:", nombreDocente, "Fecha:", String.valueOf(v.getFecha()));
            agregarCeldaDoble(tablaInfo, "Asignatura:", textoSeguro(m.getNombre(), "N/A"), "Hora:", v.getHora() + " hrs");
            agregarCeldaDoble(tablaInfo, "Transporte / Operador:", textoSeguro(infoTransporte, "Asignado"), "Asistentes:", totalAsistentes + " alumno(s)");
            document.add(tablaInfo);

            // Sección 2: Objetivo de la visita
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

            // Sección 3: Tabla de Alumnos Asistentes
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

            // Sección 4: Observaciones Generales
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

            // Firmas en dos columnas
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

    // =========================================================================
    // 3. CARTA DE AGRADECIMIENTO (Generada al Concluir la Visita)
    // =========================================================================
    public static String generarCartaAgradecimiento(Visita v, Docente d, Empresa e) {
        return generarCartaAgradecimiento(v, d, e, null, 0);
    }

    public static String generarCartaAgradecimiento(Visita v, Docente d, Empresa e, Materia m, int totalAsistentes) {
        crearCarpeta();
        String ruta = CARPETA_DOCS + File.separator + "V-" + v.getIdVisita() + "_Carta_Agradecimiento.pdf";
        try {
            Document document = new Document(PageSize.LETTER, 55, 55, 95, 55);
            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(ruta));
            writer.setPageEvent(new MembreteInstitucional("Folio: V-" + v.getIdVisita()));
            document.open();

            Font fontMetaLabel = new Font(Font.HELVETICA, 9, Font.BOLD, AZUL_TECNM);
            Font fontMetaVal   = new Font(Font.HELVETICA, 9, Font.NORMAL, GRIS_OSCURO);
            Font fontNegrita   = new Font(Font.HELVETICA, 10.5f, Font.BOLD, GRIS_OSCURO);
            Font fontNormal    = new Font(Font.HELVETICA, 10.5f, Font.NORMAL, GRIS_TEXTO);
            Font fontSmall     = new Font(Font.HELVETICA, 9, Font.NORMAL, GRIS_SUAVE);

            // Oficio
            PdfPTable tablaOficio = new PdfPTable(2);
            tablaOficio.setWidthPercentage(54);
            tablaOficio.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tablaOficio.setWidths(new float[]{36f, 64f});
            tablaOficio.setSpacingAfter(16f);

            agregarFilaMeta(tablaOficio, "OFICIO No.:", "DGTV-AG-" + obtenerAnioActual() + "-0" + v.getIdVisita(), fontMetaLabel, fontMetaVal);
            agregarFilaMeta(tablaOficio, "ASUNTO:", "Carta de Agradecimiento", fontMetaLabel, fontMetaVal);
            agregarFilaMeta(tablaOficio, "EXPEDIENTE:", "Folio V-" + v.getIdVisita(), fontMetaLabel, fontMetaVal);
            document.add(tablaOficio);

            Paragraph lugarFecha = new Paragraph("Piedras Negras, Coahuila a " + formatearFechaLarga(new java.util.Date()), fontNormal);
            lugarFecha.setAlignment(Element.ALIGN_RIGHT);
            lugarFecha.setSpacingAfter(18f);
            document.add(lugarFecha);

            // Destinatario
            String nombreEmpresa = textoSeguro(e.getNombre(), "Empresa Receptora");
            Paragraph destinatario = new Paragraph();
            destinatario.setSpacingAfter(16f);
            destinatario.add(new Chunk("C. DIRECCIÓN GENERAL / DEPARTAMENTO DE RECURSOS HUMANOS\n", fontNegrita));
            destinatario.add(new Chunk(nombreEmpresa.toUpperCase() + "\n", fontNegrita));
            if (e.getCorreo() != null && !e.getCorreo().trim().isEmpty()) {
                destinatario.add(new Chunk("Correo electrónico: " + e.getCorreo().trim() + "\n", fontSmall));
            }
            destinatario.add(new Chunk("P R E S E N T E.-", fontNegrita));
            document.add(destinatario);

            String nombreDocente = (textoSeguro(d.getNombres(), "") + " " + textoSeguro(d.getApellidoP(), "")).trim();
            String textoMateria = (m != null && m.getNombre() != null && !m.getNombre().trim().isEmpty())
                    ? " de la asignatura de " + m.getNombre().trim()
                    : "";
            String textoAlumnos = totalAsistentes > 0
                    ? " (" + totalAsistentes + " estudiantes participantes)"
                    : "";

            Paragraph cuerpo1 = new Paragraph(
                    "Reciba un afectuoso y cordial saludo por parte de quienes integramos el Instituto Tecnológico de Piedras Negras. " +
                            "Por medio de la presente, hacemos constar nuestro más sincero agradecimiento por las facilidades, atención y hospitalidad " +
                            "otorgadas para la realización de la visita industrial llevada a cabo en sus instalaciones el pasado " + v.getFecha() +
                            " a las " + v.getHora() + " horas.",
                    fontNormal
            );
            cuerpo1.setAlignment(Element.ALIGN_JUSTIFIED);
            cuerpo1.setLeading(15.5f);
            cuerpo1.setSpacingAfter(12f);
            document.add(cuerpo1);

            Paragraph cuerpo2 = new Paragraph(
                    "Dicha actividad académica" + textoMateria + textoAlumnos + ", coordinada por el docente " + nombreDocente +
                            ", permitió a nuestros futuros profesionistas conocer de primera mano los estándares de calidad, procesos productivos " +
                            "y tecnología aplicada en " + nombreEmpresa + ", contribuyendo de manera invaluable a su formación integral.\n\n" +
                            "Reiteramos nuestro compromiso de continuar estrechando los lazos de vinculación entre el sector empresarial y nuestra " +
                            "institución educativa. Sin otro particular por el momento, me despido enviándole un cordial saludo.",
                    fontNormal
            );
            cuerpo2.setAlignment(Element.ALIGN_JUSTIFIED);
            cuerpo2.setLeading(15.5f);
            cuerpo2.setSpacingAfter(28f);
            document.add(cuerpo2);

            agregarFirmaVinculacion(document, false);

            document.close();
            return ruta;
        } catch (Exception ex) {
            System.err.println("Error Carta Agradecimiento: " + ex.getMessage());
            return null;
        }
    }

    // =========================================================================
    // MÉTODOS AUXILIARES DE MAQUETACIÓN
    // =========================================================================
    private static void agregarFilaMeta(PdfPTable tabla, String etiqueta, String valor, Font fLbl, Font fVal) {
        PdfPCell c1 = new PdfPCell(new Phrase(etiqueta, fLbl));
        c1.setBorder(Rectangle.NO_BORDER);
        c1.setPadding(2.5f);

        PdfPCell c2 = new PdfPCell(new Phrase(valor, fVal));
        c2.setBorder(Rectangle.NO_BORDER);
        c2.setPadding(2.5f);

        tabla.addCell(c1);
        tabla.addCell(c2);
    }

    private static void agregarFilaFicha(PdfPTable tabla, String etiqueta, String valor) {
        Font fLbl = new Font(Font.HELVETICA, 9, Font.BOLD, GRIS_OSCURO);
        Font fVal = new Font(Font.HELVETICA, 9, Font.NORMAL, GRIS_TEXTO);

        PdfPCell c1 = new PdfPCell(new Phrase(etiqueta, fLbl));
        c1.setBackgroundColor(FONDO_CELDA);
        c1.setBorderColor(BORDE_TABLA);
        c1.setPadding(6.5f);

        PdfPCell c2 = new PdfPCell(new Phrase(valor, fVal));
        c2.setBackgroundColor(Color.WHITE);
        c2.setBorderColor(BORDE_TABLA);
        c2.setPadding(6.5f);

        tabla.addCell(c1);
        tabla.addCell(c2);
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

    private static void agregarFirmaVinculacion(Document document, boolean incluirSelloRecibido) throws DocumentException {
        Font fAtte   = new Font(Font.HELVETICA, 9.5f, Font.BOLD, AZUL_TECNM);
        Font fLema   = new Font(Font.HELVETICA, 8.5f, Font.ITALIC, GUINDA_ITPN);
        Font fLinea  = new Font(Font.HELVETICA, 10, Font.BOLD, GRIS_OSCURO);
        Font fNombre = new Font(Font.HELVETICA, 10, Font.BOLD, GRIS_OSCURO);
        Font fCargo  = new Font(Font.HELVETICA, 9, Font.NORMAL, GRIS_SUAVE);
        Font fCcp    = new Font(Font.HELVETICA, 7.5f, Font.NORMAL, GRIS_SUAVE);

        Paragraph atte = new Paragraph();
        atte.setAlignment(Element.ALIGN_CENTER);
        atte.setSpacingAfter(28f);
        atte.add(new Chunk("A T E N T A M E N T E\n", fAtte));
        atte.add(new Chunk("Excelencia en Educación Tecnológica®", fLema));
        document.add(atte);

        Paragraph firma = new Paragraph();
        firma.setAlignment(Element.ALIGN_CENTER);
        firma.setSpacingAfter(18f);
        firma.add(new Chunk("_________________________________________\n", fLinea));
        firma.add(new Chunk("M.C. FLOR DE MARÍA RIVERA SÁNCHEZ\n", fNombre));
        firma.add(new Chunk("Jefa del Departamento de Gestión Tecnológica y Vinculación", fCargo));
        document.add(firma);

        Paragraph ccp = new Paragraph(
                incluirSelloRecibido
                        ? "C.c.p. Subdirección de Planeación y Vinculación.\nC.c.p. Expediente de Visita Industrial / Archivo."
                        : "C.c.p. Expediente de Visita Industrial / Archivo.",
                fCcp
        );
        document.add(ccp);
    }
}

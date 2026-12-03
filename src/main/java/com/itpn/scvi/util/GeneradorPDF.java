package com.itpn.scvi.util;

import com.itpn.scvi.modelo.Docente;
import com.itpn.scvi.modelo.Empresa;
import com.itpn.scvi.modelo.Materia;
import com.itpn.scvi.modelo.Visita;
import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfWriter;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.List;

public class GeneradorPDF {

    // Carpeta donde se guardarán los PDFs
    private static final String CARPETA_DOCS = System.getProperty("user.dir") + File.separator + "documentos";

    private static void crearCarpeta() {
        File carpeta = new File(CARPETA_DOCS);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
    }

    // 1. CARTA DE PRESENTACIÓN (Se genera al Aceptar la visita)
    public static String generarCartaPresentacion(Visita v, Docente d, Empresa e, Materia m) {
        crearCarpeta();
        String ruta = CARPETA_DOCS + File.separator + "V-" + v.getIdVisita() + "_Carta_Presentacion.pdf";

        try {
            Document document = new Document(PageSize.LETTER);
            PdfWriter.getInstance(document, new FileOutputStream(ruta));
            document.open();

            // Fuentes
            Font fontTitulo = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(27, 57, 106));
            Font fontSubtitulo = new Font(Font.HELVETICA, 14, Font.BOLD);
            Font fontNormal = new Font(Font.HELVETICA, 12, Font.NORMAL);
            Font fontNegrita = new Font(Font.HELVETICA, 12, Font.BOLD);

            // Encabezado Institucional
            Paragraph titulo = new Paragraph("INSTITUTO TECNOLÓGICO DE PIEDRAS NEGRAS", fontTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);

            Paragraph subtitulo = new Paragraph("Departamento de Gestión Tecnológica y Vinculación\n\n", fontSubtitulo);
            subtitulo.setAlignment(Element.ALIGN_CENTER);
            document.add(subtitulo);

            // Fecha
            SimpleDateFormat sdf = new SimpleDateFormat("dd 'de' MMMM 'de' yyyy");
            Paragraph fecha = new Paragraph("Piedras Negras, Coahuila a " + sdf.format(new java.util.Date()) + "\n\n", fontNormal);
            fecha.setAlignment(Element.ALIGN_RIGHT);
            document.add(fecha);

            // Destinatario
            Paragraph destinatario = new Paragraph("EMPRESA: " + e.getNombre() + "\n" +
                    "ATN: Departamento de Recursos Humanos\n" +
                    "P R E S E N T E.-\n\n", fontNegrita);
            document.add(destinatario);

            // Cuerpo
            Paragraph cuerpo = new Paragraph("Por medio de la presente, nos permitimos presentar al C. " + d.getNombres() + " " + d.getApellidoP() +
                    ", docente de la carrera de Ingeniería en Sistemas Computacionales de esta institución.\n\n" +
                    "El motivo de la presente es solicitar su amable autorización para que nuestro grupo de estudiantes realice una visita industrial a sus instalaciones el día " +
                    v.getFecha() + " a las " + v.getHora() + " horas, con el objetivo de: " + v.getProposito() + ".\n\n" +
                    "La visita se realiza como parte de la materia de " + m.getNombre() + ", buscando fortalecer los conocimientos adquiridos en el aula mediante la vinculación con el sector productivo.\n\n" +
                    "Agradeciendo de antemano el apoyo brindado a la formación de nuestros estudiantes, quedo de usted.\n\n\n", fontNormal);
            cuerpo.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(cuerpo);

            // Firma
            Paragraph firma = new Paragraph("_______________________________________\n" +
                    "M.C. Flor de María Rivera Sánchez\n" +
                    "Jefa del Departamento de Gestión Tecnológica y Vinculación", fontNormal);
            firma.setAlignment(Element.ALIGN_CENTER);
            document.add(firma);

            document.close();
            return ruta;

        } catch (Exception ex) {
            System.err.println("Error al generar Carta de Presentación: " + ex.getMessage());
            return null;
        }
    }

    // 2. CARTA DE AGRADECIMIENTO (Se genera al Concluir la visita)
    public static String generarCartaAgradecimiento(Visita v, Docente d, Empresa e) {
        crearCarpeta();
        String ruta = CARPETA_DOCS + File.separator + "V-" + v.getIdVisita() + "_Carta_Agradecimiento.pdf";

        try {
            Document document = new Document(PageSize.LETTER);
            PdfWriter.getInstance(document, new FileOutputStream(ruta));
            document.open();

            Font fontTitulo = new Font(Font.HELVETICA, 18, Font.BOLD, new Color(27, 57, 106));
            Font fontNormal = new Font(Font.HELVETICA, 12, Font.NORMAL);
            Font fontNegrita = new Font(Font.HELVETICA, 12, Font.BOLD);

            Paragraph titulo = new Paragraph("INSTITUTO TECNOLÓGICO DE PIEDRAS NEGRAS", fontTitulo);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);

            Paragraph fecha = new Paragraph("\nPiedras Negras, Coahuila a " + v.getFecha() + "\n\n", fontNormal);
            fecha.setAlignment(Element.ALIGN_RIGHT);
            document.add(fecha);

            Paragraph destinatario = new Paragraph("EMPRESA: " + e.getNombre() + "\nP R E S E N T E.-\n\n", fontNegrita);
            document.add(destinatario);

            Paragraph cuerpo = new Paragraph("Reciban un cordial saludo. Por medio de la presente, el Instituto Tecnológico de Piedras Negras hace constar y agradece las facilidades otorgadas para la realización de la visita industrial por parte del grupo de estudiantes de la carrera de Ingeniería en Sistemas Computacionales, acompañados por el docente " + d.getNombres() + " " + d.getApellidoP() + ".\n\n" +
                    "Su apoyo es fundamental para la formación profesional de nuestros alumnos y para el fortalecimiento de los lazos entre la academia y el sector productivo.\n\n" +
                    "Sin otro particular, reiteramos nuestro agradecimiento.\n\n\n", fontNormal);
            cuerpo.setAlignment(Element.ALIGN_JUSTIFIED);
            document.add(cuerpo);

            Paragraph firma = new Paragraph("_______________________________________\n" +
                    "M.C. Flor de María Rivera Sánchez\n" +
                    "Jefa del Departamento de Gestión Tecnológica y Vinculación", fontNormal);
            firma.setAlignment(Element.ALIGN_CENTER);
            document.add(firma);

            document.close();
            return ruta;

        } catch (Exception ex) {
            System.err.println("Error al generar Carta de Agradecimiento: " + ex.getMessage());
            return null;
        }
    }

    // 3. REPORTE GENERAL (Consolidado de alumnos)
    public static String generarReporteGeneral(Visita v, Docente d, Empresa e, Materia m, List<Object[]> alumnos) {
        crearCarpeta();
        String ruta = CARPETA_DOCS + File.separator + "V-" + v.getIdVisita() + "_Reporte_General.pdf";

        try {
            Document document = new Document(PageSize.LETTER);
            PdfWriter.getInstance(document, new FileOutputStream(ruta));
            document.open();

            Font fontTitulo = new Font(Font.HELVETICA, 16, Font.BOLD, new Color(27, 57, 106));
            Font fontNormal = new Font(Font.HELVETICA, 11, Font.NORMAL);
            Font fontNegrita = new Font(Font.HELVETICA, 11, Font.BOLD);

            document.add(new Paragraph("REPORTE GENERAL DE VISITA INDUSTRIAL", fontTitulo));
            document.add(new Paragraph("__________________________________________________________________\n", fontNormal));

            document.add(new Paragraph("EMPRESA: " + e.getNombre(), fontNegrita));
            document.add(new Paragraph("FECHA: " + v.getFecha() + " | HORA: " + v.getHora(), fontNormal));
            document.add(new Paragraph("DOCENTE: " + d.getNombres() + " " + d.getApellidoP(), fontNormal));
            document.add(new Paragraph("MATERIA: " + m.getNombre(), fontNormal));
            document.add(new Paragraph("OBJETIVO: " + v.getProposito() + "\n\n", fontNormal));

            document.add(new Paragraph("ALUMNOS ASISTENTES:", fontNegrita));
            for (Object[] al : alumnos) {
                document.add(new Paragraph("- " + al[1], fontNormal)); // al[1] es el nombre
            }
            document.add(new Paragraph("\n\nOBSERVACIONES E INCIDENTES:\n", fontNegrita));
            document.add(new Paragraph("La visita se desarrolló con normalidad, cumpliendo con los objetivos establecidos.\n\n\n", fontNormal));

            document.add(new Paragraph("_______________________________________\nFirma del Docente Responsable", fontNormal));

            document.close();
            return ruta;

        } catch (Exception ex) {
            System.err.println("Error al generar Reporte General: " + ex.getMessage());
            return null;
        }
    }
}

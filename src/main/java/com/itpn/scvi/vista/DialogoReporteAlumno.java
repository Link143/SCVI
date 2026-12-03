package com.itpn.scvi.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.itpn.scvi.modelo.Alumno;
import com.itpn.scvi.servicio.VisitaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class DialogoReporteAlumno extends JDialog {

    private static final Color COLOR_BARRA_OSCURA = new Color(0x0B1220);
    private static final Color COLOR_ACENTO_GUINDA  = new Color(0x881337);
    private static final Color COLOR_PRIMARIO_AZUL  = new Color(0x1B396A);
    private static final Color COLOR_FONDO_LIENZO   = new Color(0xF1F5F9);
    private static final Color COLOR_TARJETA        = Color.WHITE;
    private static final Color COLOR_BORDE_SUAVE    = new Color(0xDCE3EC);
    private static final Color COLOR_TEXTO_OSCURO   = new Color(0x0F172A);
    private static final Color COLOR_TEXTO_SECUND   = new Color(0x64748B);

    private final int idVisita;
    private final Alumno alumno;
    private final VisitaService visitaService;
    private final VistaAlumno vistaPadre;

    private JTextArea txtIncidentes, txtAprendizajes;

    public DialogoReporteAlumno(VistaAlumno padre, Alumno alumno, int idVisita) {
        super(padre, "Llenar Reporte de Visita", true);
        this.vistaPadre = padre;
        this.alumno = alumno;
        this.idVisita = idVisita;
        this.visitaService = new VisitaService();

        setSize(620, 600);
        setMinimumSize(new Dimension(560, 540));
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO_LIENZO);

        inicializarComponentes();
    }

    private void inicializarComponentes() {
        // Cabecera institucional
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(COLOR_BARRA_OSCURA);
        barra.setPreferredSize(new Dimension(0, 62));

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);
        textos.setBorder(new EmptyBorder(10, 24, 10, 24));

        JLabel lblTitulo = new JLabel("Reporte Individual de Visita  •  V-" + idVisita);
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel lblSub = new JLabel("Documenta incidencias y aprendizajes técnicos obtenidos durante el recorrido");
        lblSub.setForeground(new Color(0x94A3B8));
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));

        textos.add(lblTitulo);
        textos.add(Box.createVerticalStrut(2));
        textos.add(lblSub);

        JPanel lineaGuinda = new JPanel();
        lineaGuinda.setBackground(COLOR_ACENTO_GUINDA);
        lineaGuinda.setPreferredSize(new Dimension(0, 3));

        barra.add(textos, BorderLayout.CENTER);
        barra.add(lineaGuinda, BorderLayout.SOUTH);
        add(barra, BorderLayout.NORTH);

        // Cuerpo estructurado
        JPanel cuerpo = new JPanel(new GridBagLayout());
        cuerpo.setBackground(COLOR_FONDO_LIENZO);
        cuerpo.setBorder(new EmptyBorder(18, 24, 18, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // Ficha compacta del alumno
        JPanel cardAlumno = new JPanel(new BorderLayout(12, 0));
        cardAlumno.setBackground(COLOR_TARJETA);
        cardAlumno.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1),
                new EmptyBorder(10, 16, 10, 16)
        ));

        String nombreAlumno = alumno != null
                ? (alumno.getNombres() + " " + alumno.getApellidoP()).trim()
                : "Estudiante";
        String idTexto = alumno != null ? "ID Alumno: " + alumno.getIdAlumno() : "";

        JLabel lblAlumno = new JLabel("Alumno: " + nombreAlumno);
        lblAlumno.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblAlumno.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblId = new JLabel(idTexto);
        lblId.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblId.setForeground(COLOR_PRIMARIO_AZUL);

        cardAlumno.add(lblAlumno, BorderLayout.WEST);
        cardAlumno.add(lblId, BorderLayout.EAST);

        gbc.gridy = 0;
        gbc.weighty = 0;
        gbc.insets = new Insets(0, 0, 12, 0);
        cuerpo.add(cardAlumno, gbc);

        // Tarjeta 1: Incidentes
        txtIncidentes = new JTextArea();
        gbc.gridy = 1;
        gbc.weighty = 0.48;
        gbc.insets = new Insets(0, 0, 12, 0);
        cuerpo.add(crearTarjetaCampoTexto(
                "1. INCIDENTES Y OBSERVACIONES",
                "Incidentes ocurridos durante la visita:",
                "Indica contratiempos logísticos o escribe \"Sin incidentes\"",
                txtIncidentes
        ), gbc);

        // Tarjeta 2: Aprendizajes
        txtAprendizajes = new JTextArea();
        gbc.gridy = 2;
        gbc.weighty = 0.52;
        gbc.insets = new Insets(0, 0, 0, 0);
        cuerpo.add(crearTarjetaCampoTexto(
                "2. APRENDIZAJES Y EXPERIENCIA TÉCNICA",
                "Aprendizajes obtenidos:",
                "Describe procesos observados, herramientas y conocimientos aplicados",
                txtAprendizajes
        ), gbc);

        add(cuerpo, BorderLayout.CENTER);

        // Pie de botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        panelBotones.setBackground(COLOR_TARJETA);
        panelBotones.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDE_SUAVE));

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCancelar.setForeground(COLOR_TEXTO_OSCURO);
        btnCancelar.setBackground(Color.WHITE);
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancelar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #CBD5E1; borderWidth: 1; margin: 7,16,7,16");
        btnCancelar.addActionListener(e -> dispose());

        JButton btnGuardar = new JButton("Enviar Reporte");
        btnGuardar.setBackground(COLOR_PRIMARIO_AZUL);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; margin: 7,18,7,18");
        btnGuardar.addActionListener(e -> guardarReporte());

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private JPanel crearTarjetaCampoTexto(String seccion, String etiqueta, String sugerencia, JTextArea area) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(COLOR_TARJETA);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1),
                new EmptyBorder(14, 16, 14, 16)
        ));

        JPanel cabeceraCard = new JPanel(new BorderLayout(8, 2));
        cabeceraCard.setOpaque(false);

        JPanel titulos = new JPanel();
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        titulos.setOpaque(false);

        JLabel lblSec = new JLabel(seccion);
        lblSec.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblSec.setForeground(COLOR_PRIMARIO_AZUL);

        JLabel lblEtq = crearLabel(etiqueta);

        JLabel lblSug = new JLabel(sugerencia);
        lblSug.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSug.setForeground(COLOR_TEXTO_SECUND);

        titulos.add(lblSec);
        titulos.add(Box.createVerticalStrut(3));
        titulos.add(lblEtq);
        titulos.add(Box.createVerticalStrut(1));
        titulos.add(lblSug);

        JLabel lblContador = new JLabel("0 caracteres");
        lblContador.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblContador.setForeground(COLOR_TEXTO_SECUND);
        lblContador.setVerticalAlignment(SwingConstants.TOP);

        cabeceraCard.add(titulos, BorderLayout.CENTER);
        cabeceraCard.add(lblContador, BorderLayout.EAST);

        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font("SansSerif", Font.PLAIN, 13));
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
        area.getDocument().addDocumentListener(new DocumentListener() {
            private void actualizar() {
                int len = area.getText().trim().length();
                lblContador.setText(len + (len == 1 ? " carácter" : " caracteres"));
            }
            @Override public void insertUpdate(DocumentEvent e) { actualizar(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizar(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizar(); }
        });

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1));

        card.add(cabeceraCard, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JLabel crearLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(COLOR_TEXTO_OSCURO);
        return lbl;
    }

    private void guardarReporte() {
        String incidentes = txtIncidentes.getText().trim();
        String aprendizajes = txtAprendizajes.getText().trim();

        String resultado = visitaService.guardarReporteAlumno(idVisita, alumno.getIdAlumno(), incidentes, aprendizajes);

        if ("OK".equals(resultado)) {
            JOptionPane.showMessageDialog(this, "Reporte enviado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            vistaPadre.cargarTarjetasDeVisita();
        } else {
            JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

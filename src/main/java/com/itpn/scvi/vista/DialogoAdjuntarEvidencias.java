package com.itpn.scvi.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.itpn.scvi.modelo.Docente;
import com.itpn.scvi.servicio.VisitaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.File;

public class DialogoAdjuntarEvidencias extends JDialog {

    private static final Color COLOR_BARRA_OSCURA = new Color(0x0B1220);
    private static final Color COLOR_ACENTO_GUINDA  = new Color(0x881337);
    private static final Color COLOR_PRIMARIO_AZUL  = new Color(0x1B396A);
    private static final Color COLOR_FONDO_LIENZO   = new Color(0xF1F5F9);
    private static final Color COLOR_TARJETA        = Color.WHITE;
    private static final Color COLOR_BORDE_SUAVE    = new Color(0xDCE3EC);
    private static final Color COLOR_TEXTO_OSCURO   = new Color(0x0F172A);
    private static final Color COLOR_TEXTO_SECUND   = new Color(0x64748B);

    private final int idVisita;
    private final VisitaService visitaService;
    private final VistaDocente vistaPadre;

    private JTextField txtAcuse;

    public DialogoAdjuntarEvidencias(VistaDocente padre, Docente docente, int idVisita) {
        super(padre, "Adjuntar Acuse Firmado", true);
        this.vistaPadre = padre;
        this.idVisita = idVisita;
        this.visitaService = new VisitaService();

        setSize(600, 410);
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

        JLabel lblTitulo = new JLabel("Evidencias Documentales  •  Visita V-" + idVisita);
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel lblSub = new JLabel("Adjunta el acuse sellado; el sistema generará el Reporte General en PDF");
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

        // Cuerpo principal
        JPanel cuerpo = new JPanel();
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setBackground(COLOR_FONDO_LIENZO);
        cuerpo.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Banner informativo sobre el Reporte General automático
        JPanel cardAuto = new JPanel(new BorderLayout(12, 0));
        cardAuto.setBackground(new Color(0xEFF6FF));
        cardAuto.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 4, 1, 1, COLOR_PRIMARIO_AZUL),
                new EmptyBorder(12, 16, 12, 16)
        ));
        cardAuto.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblInfo = new JLabel("<html><body style='width: 470px; color:#1E3A8A;'>"
                + "<div style='font-size:12.5px; font-weight:bold; margin-bottom:3px;'>Generación automática de Reporte General</div>"
                + "<div style='font-size:11.5px;'>El sistema creará automáticamente el <b>Reporte General en PDF</b> con los datos de la visita y la lista de asistencia. Solo debes adjuntar el acuse firmado por la empresa.</div>"
                + "</body></html>");
        cardAuto.add(lblInfo, BorderLayout.CENTER);

        // Tarjeta de carga del Acuse Firmado
        txtAcuse = new JTextField();
        JPanel cardAcuse = crearTarjetaDocumento(
                "Acuse de Recibo Firmado (PDF)",
                "Comprobante oficial sellado y firmado por la empresa receptora",
                txtAcuse
        );

        cuerpo.add(cardAuto);
        cuerpo.add(Box.createVerticalStrut(14));
        cuerpo.add(cardAcuse);

        add(cuerpo, BorderLayout.CENTER);

        // Pie de acciones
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

        JButton btnGuardar = new JButton("Guardar y Generar Reporte");
        btnGuardar.setBackground(COLOR_PRIMARIO_AZUL);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; margin: 7,18,7,18");
        btnGuardar.addActionListener(e -> guardarEvidencias());

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private JPanel crearTarjetaDocumento(String titulo, String descripcion, JTextField campoRuta) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(COLOR_TARJETA);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1),
                new EmptyBorder(16, 18, 16, 18)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setOpaque(false);

        JLabel lblIcono = new JLabel(crearIconoPdf(34));

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);

        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTit.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblDesc = new JLabel(descripcion);
        lblDesc.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblDesc.setForeground(COLOR_TEXTO_SECUND);

        textos.add(lblTit);
        textos.add(Box.createVerticalStrut(2));
        textos.add(lblDesc);

        JLabel badgeEstado = new JLabel("Pendiente");
        badgeEstado.setFont(new Font("SansSerif", Font.BOLD, 11));
        badgeEstado.setOpaque(true);
        badgeEstado.setBackground(new Color(0xFEF3C7));
        badgeEstado.setForeground(new Color(0x92400E));
        badgeEstado.setBorder(new EmptyBorder(4, 10, 4, 10));

        JPanel contBadge = new JPanel(new GridBagLayout());
        contBadge.setOpaque(false);
        contBadge.add(badgeEstado);

        top.add(lblIcono, BorderLayout.WEST);
        top.add(textos, BorderLayout.CENTER);
        top.add(contBadge, BorderLayout.EAST);

        JPanel filaArchivo = new JPanel(new BorderLayout(10, 0));
        filaArchivo.setOpaque(false);

        campoRuta.setEditable(false);
        campoRuta.setPreferredSize(new Dimension(0, 36));
        campoRuta.setBackground(new Color(0xF8FAFC));
        campoRuta.setFont(new Font("SansSerif", Font.PLAIN, 12));
        campoRuta.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ningún archivo PDF seleccionado...");
        campoRuta.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

        campoRuta.getDocument().addDocumentListener(new DocumentListener() {
            private void actualizarBadge() {
                boolean cargado = !campoRuta.getText().trim().isEmpty();
                if (cargado) {
                    badgeEstado.setText("PDF listo");
                    badgeEstado.setBackground(new Color(0xD1FAE5));
                    badgeEstado.setForeground(new Color(0x065F46));
                } else {
                    badgeEstado.setText("Pendiente");
                    badgeEstado.setBackground(new Color(0xFEF3C7));
                    badgeEstado.setForeground(new Color(0x92400E));
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { actualizarBadge(); }
            @Override public void removeUpdate(DocumentEvent e) { actualizarBadge(); }
            @Override public void changedUpdate(DocumentEvent e) { actualizarBadge(); }
        });

        JButton btnBuscar = new JButton("Seleccionar PDF");
        btnBuscar.setPreferredSize(new Dimension(135, 36));
        btnBuscar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnBuscar.setForeground(COLOR_PRIMARIO_AZUL);
        btnBuscar.setBackground(Color.WHITE);
        btnBuscar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBuscar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #1B396A; borderWidth: 1; hoverBackground: #EFF6FF");
        btnBuscar.addActionListener(e -> seleccionarPDF(campoRuta));

        filaArchivo.add(campoRuta, BorderLayout.CENTER);
        filaArchivo.add(btnBuscar, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(filaArchivo, BorderLayout.SOUTH);
        return card;
    }

    private Icon crearIconoPdf(int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xFEE2E2));
                g2.fillRoundRect(x, y, size, size, 8, 8);
                g2.setColor(COLOR_ACENTO_GUINDA);
                g2.setFont(new Font("SansSerif", Font.BOLD, 10));
                FontMetrics fm = g2.getFontMetrics();
                String txt = "PDF";
                g2.drawString(txt, x + (size - fm.stringWidth(txt)) / 2, y + ((size - fm.getHeight()) / 2) + fm.getAscent());
                g2.dispose();
            }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    private void seleccionarPDF(JTextField campoTexto) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Archivos PDF", "pdf"));
        if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File archivo = fileChooser.getSelectedFile();
            campoTexto.setText(archivo.getAbsolutePath());
        }
    }

    private void guardarEvidencias() {
        String rutaAcu = txtAcuse.getText();

        String resultado = visitaService.guardarEvidenciasYGenerarReporte(idVisita, rutaAcu);

        if ("OK".equals(resultado)) {
            JOptionPane.showMessageDialog(this, "Acuse guardado y Reporte General generado automáticamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            vistaPadre.actualizarTabla();
        } else {
            JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}


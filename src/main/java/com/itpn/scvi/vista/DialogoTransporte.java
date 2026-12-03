package com.itpn.scvi.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.itpn.scvi.modelo.Docente;
import com.itpn.scvi.servicio.VisitaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DialogoTransporte extends JDialog {

    private static final Color COLOR_BARRA_OSCURA = new Color(0x0B1220);
    private static final Color COLOR_ACENTO_GUINDA  = new Color(0x881337);
    private static final Color COLOR_PRIMARIO_AZUL  = new Color(0x1B396A);
    private static final Color COLOR_FONDO_LIENZO   = new Color(0xF1F5F9);
    private static final Color COLOR_TARJETA        = Color.WHITE;
    private static final Color COLOR_BORDE_SUAVE    = new Color(0xDCE3EC);
    private static final Color COLOR_TEXTO_OSCURO   = new Color(0x0F172A);
    private static final Color COLOR_TEXTO_SECUND   = new Color(0x64748B);

    private final int idVisita;
    private final Docente docente;
    private final VisitaService visitaService;
    private final VistaDocente vistaPadre;

    private JTextField txtChofer, txtCapacidad;

    public DialogoTransporte(VistaDocente padre, Docente docente, int idVisita) {
        super(padre, "Registrar Datos de Transporte", true);
        this.vistaPadre = padre;
        this.docente = docente;
        this.idVisita = idVisita;
        this.visitaService = new VisitaService();

        setSize(500, 420);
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

        JLabel lblTitulo = new JLabel("Logística de Transporte  •  Visita V-" + idVisita);
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel lblSub = new JLabel("Asigna operador responsable y cupo máximo de la unidad");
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
        cuerpo.setBorder(new EmptyBorder(18, 24, 18, 24));

        // Tarjeta informativa superior
        JPanel cardBanner = new JPanel(new BorderLayout(12, 0));
        cardBanner.setBackground(new Color(0xEFF6FF));
        cardBanner.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xBFDBFE), 1),
                new EmptyBorder(12, 14, 12, 14)
        ));
        cardBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel lblIconoBus = new JLabel(crearIconoUnidad(30));
        JLabel lblInfoBanner = new JLabel("<html><body style='width:340px; color:#1E3A8A; font-size:11.5px;'>"
                + "<b>Unidad asignada al folio V-" + idVisita + "</b><br>"
                + "Verifica que la capacidad cubra el total de alumnos inscritos."
                + "</body></html>");

        cardBanner.add(lblIconoBus, BorderLayout.WEST);
        cardBanner.add(lblInfoBanner, BorderLayout.CENTER);

        // Tarjeta del formulario
        JPanel panelForm = new JPanel();
        panelForm.setLayout(new BoxLayout(panelForm, BoxLayout.Y_AXIS));
        panelForm.setBackground(COLOR_TARJETA);
        panelForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1),
                new EmptyBorder(18, 20, 20, 20)
        ));
        panelForm.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSec = new JLabel("DATOS DE LA UNIDAD");
        lblSec.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblSec.setForeground(COLOR_PRIMARIO_AZUL);
        lblSec.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblChofer = crearLabel("Nombre del Chofer:");
        lblChofer.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtChofer = new JTextField();
        txtChofer.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtChofer.setPreferredSize(new Dimension(0, 38));
        txtChofer.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtChofer.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. Juan Pérez");
        txtChofer.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");

        JLabel lblCapacidad = crearLabel("Capacidad del Autobús (número de pasajeros):");
        lblCapacidad.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtCapacidad = new JTextField();
        txtCapacidad.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtCapacidad.setPreferredSize(new Dimension(0, 38));
        txtCapacidad.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtCapacidad.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. 18");
        txtCapacidad.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");

        panelForm.add(lblSec);
        panelForm.add(Box.createVerticalStrut(10));
        panelForm.add(lblChofer);
        panelForm.add(Box.createVerticalStrut(6));
        panelForm.add(txtChofer);
        panelForm.add(Box.createVerticalStrut(14));
        panelForm.add(lblCapacidad);
        panelForm.add(Box.createVerticalStrut(6));
        panelForm.add(txtCapacidad);

        cuerpo.add(cardBanner);
        cuerpo.add(Box.createVerticalStrut(14));
        cuerpo.add(panelForm);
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

        JButton btnGuardar = new JButton("Guardar Transporte");
        btnGuardar.setBackground(COLOR_PRIMARIO_AZUL);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; margin: 7,18,7,18");
        btnGuardar.addActionListener(e -> guardarTransporte());

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private Icon crearIconoUnidad(int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_PRIMARIO_AZUL);
                g2.fillRoundRect(x, y, size, size, 8, 8);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(x + 6, y + 7, size - 12, size - 15, 4, 4);
                g2.drawLine(x + 6, y + 14, x + size - 6, y + 14);
                g2.fillOval(x + 8, y + size - 7, 4, 4);
                g2.fillOval(x + size - 12, y + size - 7, 4, 4);
                g2.dispose();
            }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    private JLabel crearLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(COLOR_TEXTO_OSCURO);
        return lbl;
    }

    private void guardarTransporte() {
        String chofer = txtChofer.getText().trim();
        String capacidadStr = txtCapacidad.getText().trim();

        if (chofer.isEmpty() || capacidadStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.", "Atención", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int capacidad = Integer.parseInt(capacidadStr);
            if (capacidad <= 0) {
                JOptionPane.showMessageDialog(this, "La capacidad debe ser mayor a 0.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean exito = visitaService.guardarTransporte(idVisita, chofer, capacidad);

            if (exito) {
                JOptionPane.showMessageDialog(this, "Transporte guardado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                vistaPadre.actualizarTabla();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar el transporte en la base de datos.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "La capacidad debe ser un número entero.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }
}

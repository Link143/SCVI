package com.itpn.scvi.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.itpn.scvi.modelo.Coordinacion;
import com.itpn.scvi.modelo.Periodo;
import com.itpn.scvi.servicio.PeriodoService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class DialogoPeriodo extends JDialog {

    private static final Color COLOR_BARRA_OSCURA = new Color(0x0B1220);
    private static final Color COLOR_ACENTO_GUINDA  = new Color(0x881337);
    private static final Color COLOR_PRIMARIO_AZUL  = new Color(0x1B396A);
    private static final Color COLOR_FONDO_LIENZO   = new Color(0xF1F5F9);
    private static final Color COLOR_TARJETA        = Color.WHITE;
    private static final Color COLOR_BORDE_SUAVE    = new Color(0xDCE3EC);
    private static final Color COLOR_TEXTO_OSCURO   = new Color(0x0F172A);
    private static final Color COLOR_TEXTO_SECUND   = new Color(0x64748B);

    private JTextField txtFechaInicio, txtFechaFin;
    private JTable tablaPeriodos;
    private DefaultTableModel modeloTabla;

    private final PeriodoService periodoService;

    public DialogoPeriodo(JFrame padre, Coordinacion coordinador) {
        super(padre, "Configurar Periodo de Solicitudes", true);
        this.periodoService = new PeriodoService();

        setSize(840, 560);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO_LIENZO);

        inicializarComponentes();
        cargarPeriodos();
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

        JLabel lblTitulo = new JLabel("Gestión de Periodos de Solicitud");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel lblSub = new JLabel("Define las ventanas de fechas habilitadas para recibir solicitudes de visita");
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

        // Contenido dividido en 2 columnas
        JPanel panelContenido = new JPanel(new BorderLayout(18, 0));
        panelContenido.setBackground(COLOR_FONDO_LIENZO);
        panelContenido.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Columna izquierda: Formulario de alta
        JPanel colIzq = new JPanel(new BorderLayout());
        colIzq.setOpaque(false);
        colIzq.setPreferredSize(new Dimension(315, 0));

        JPanel panelForm = new JPanel();
        panelForm.setLayout(new BoxLayout(panelForm, BoxLayout.Y_AXIS));
        panelForm.setBackground(COLOR_TARJETA);
        panelForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblSec = new JLabel("CONFIGURACIÓN");
        lblSec.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblSec.setForeground(COLOR_PRIMARIO_AZUL);
        lblSec.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTituloForm = new JLabel("Crear Nuevo Periodo");
        lblTituloForm.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTituloForm.setForeground(COLOR_TEXTO_OSCURO);
        lblTituloForm.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblAyuda = new JLabel("<html><body style='width:225px;'>Usa el formato <b>YYYY-MM-DD</b>. Al guardarlo quedará activo para docentes.</body></html>");
        lblAyuda.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblAyuda.setForeground(COLOR_TEXTO_SECUND);
        lblAyuda.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblInicio = crearLabel("Fecha Inicio (YYYY-MM-DD):");
        lblInicio.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtFechaInicio = new JTextField();
        txtFechaInicio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtFechaInicio.setPreferredSize(new Dimension(0, 38));
        txtFechaInicio.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtFechaInicio.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. 2026-12-03");
        txtFechaInicio.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");

        JLabel lblFin = crearLabel("Fecha Fin (YYYY-MM-DD):");
        lblFin.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtFechaFin = new JTextField();
        txtFechaFin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtFechaFin.setPreferredSize(new Dimension(0, 38));
        txtFechaFin.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtFechaFin.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. 2026-12-20");
        txtFechaFin.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");

        JButton btnGuardar = new JButton("Guardar y Activar Periodo");
        btnGuardar.setBackground(COLOR_PRIMARIO_AZUL);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGuardar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnGuardar.setPreferredSize(new Dimension(0, 40));
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0");
        btnGuardar.addActionListener(e -> guardarPeriodo());

        panelForm.add(lblSec);
        panelForm.add(Box.createVerticalStrut(3));
        panelForm.add(lblTituloForm);
        panelForm.add(Box.createVerticalStrut(4));
        panelForm.add(lblAyuda);
        panelForm.add(Box.createVerticalStrut(18));
        panelForm.add(lblInicio);
        panelForm.add(Box.createVerticalStrut(6));
        panelForm.add(txtFechaInicio);
        panelForm.add(Box.createVerticalStrut(14));
        panelForm.add(lblFin);
        panelForm.add(Box.createVerticalStrut(6));
        panelForm.add(txtFechaFin);
        panelForm.add(Box.createVerticalStrut(20));
        panelForm.add(btnGuardar);

        colIzq.add(panelForm, BorderLayout.NORTH);

        // Columna derecha: Tabla histórica
        JPanel panelTabla = new JPanel(new BorderLayout(0, 12));
        panelTabla.setBackground(COLOR_TARJETA);
        panelTabla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel lblHistorial = new JLabel("Historial de Periodos");
        lblHistorial.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblHistorial.setForeground(COLOR_TEXTO_OSCURO);
        panelTabla.add(lblHistorial, BorderLayout.NORTH);

        modeloTabla = new DefaultTableModel(new Object[]{"ID", "Fecha Inicio", "Fecha Fin", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tablaPeriodos = new JTable(modeloTabla);
        tablaPeriodos.setRowHeight(42);
        tablaPeriodos.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tablaPeriodos.setShowVerticalLines(false);
        tablaPeriodos.setShowHorizontalLines(true);
        tablaPeriodos.setGridColor(new Color(0xEEF2F6));
        tablaPeriodos.setFillsViewportHeight(true);

        JTableHeader header = tablaPeriodos.getTableHeader();
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setBackground(new Color(0xF8FAFC));
                lbl.setForeground(new Color(0x475569));
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDE_SUAVE));
                return lbl;
            }
        });

        DefaultTableCellRenderer centroRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                if (column == 0) {
                    lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                    lbl.setForeground(COLOR_PRIMARIO_AZUL);
                } else {
                    lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
                    lbl.setForeground(COLOR_TEXTO_OSCURO);
                }
                return lbl;
            }
        };
        tablaPeriodos.getColumnModel().getColumn(0).setCellRenderer(centroRenderer);
        tablaPeriodos.getColumnModel().getColumn(1).setCellRenderer(centroRenderer);
        tablaPeriodos.getColumnModel().getColumn(2).setCellRenderer(centroRenderer);

        tablaPeriodos.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                String estado = value != null ? value.toString() : "Inactivo";
                Color fondo, texto;
                if ("Activo".equals(estado)) {
                    fondo = new Color(0xD1FAE5);
                    texto = new Color(0x065F46);
                } else if ("Expirado".equals(estado)) {
                    fondo = new Color(0xFEE2E2);
                    texto = new Color(0x991B1B);
                } else {
                    fondo = new Color(0xF1F5F9);
                    texto = COLOR_TEXTO_SECUND;
                }

                JPanel cont = new JPanel(new GridBagLayout());
                cont.setOpaque(true);
                cont.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                JLabel pill = new JLabel(estado) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(fondo);
                        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };
                pill.setOpaque(false);
                pill.setForeground(texto);
                pill.setFont(new Font("SansSerif", Font.BOLD, 11));
                pill.setBorder(new EmptyBorder(4, 12, 4, 12));
                cont.add(pill);
                return cont;
            }
        });

        JScrollPane scroll = new JScrollPane(tablaPeriodos);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1));
        scroll.getViewport().setBackground(COLOR_TARJETA);
        panelTabla.add(scroll, BorderLayout.CENTER);

        panelContenido.add(colIzq, BorderLayout.WEST);
        panelContenido.add(panelTabla, BorderLayout.CENTER);
        add(panelContenido, BorderLayout.CENTER);

        // Barra inferior
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        panelSur.setBackground(COLOR_TARJETA);
        panelSur.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDE_SUAVE));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCerrar.setForeground(COLOR_TEXTO_OSCURO);
        btnCerrar.setBackground(Color.WHITE);
        btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #CBD5E1; borderWidth: 1; margin: 7,20,7,20");
        btnCerrar.addActionListener(e -> dispose());
        panelSur.add(btnCerrar);
        add(panelSur, BorderLayout.SOUTH);
    }

    private JLabel crearLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(COLOR_TEXTO_OSCURO);
        return lbl;
    }

    private void cargarPeriodos() {
        modeloTabla.setRowCount(0);
        List<Periodo> periodos = periodoService.obtenerTodosLosPeriodos();
        Date hoy = new Date(System.currentTimeMillis());

        for (Periodo p : periodos) {
            String estadoVisual = "Inactivo";
            if (hoy.after(p.getFechaInicio()) && hoy.before(p.getFechaFinalizacion())) {
                estadoVisual = "Activo";
            } else if (hoy.after(p.getFechaFinalizacion())) {
                estadoVisual = "Expirado";
            }

            modeloTabla.addRow(new Object[]{
                    p.getIdPeriodo(),
                    p.getFechaInicio().toString(),
                    p.getFechaFinalizacion().toString(),
                    estadoVisual
            });
        }
    }

    private void guardarPeriodo() {
        try {
            if (txtFechaInicio.getText().trim().isEmpty() || txtFechaFin.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ambas fechas son obligatorias.", "Atención", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Periodo p = new Periodo();
            p.setFechaInicio(Date.valueOf(txtFechaInicio.getText().trim()));
            p.setFechaFinalizacion(Date.valueOf(txtFechaFin.getText().trim()));

            String resultado = periodoService.configurarNuevoPeriodo(p);

            if ("OK".equals(resultado)) {
                JOptionPane.showMessageDialog(this, "Periodo configurado exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                txtFechaInicio.setText("");
                txtFechaFin.setText("");
                cargarPeriodos();
            } else {
                JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Formato de fecha incorrecto. Usa YYYY-MM-DD.", "Error de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }
}

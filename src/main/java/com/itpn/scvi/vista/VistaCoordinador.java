package com.itpn.scvi.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.itpn.scvi.dao.EmpresaDAO;
import com.itpn.scvi.dao.VisitaDAO;
import com.itpn.scvi.modelo.Coordinacion;
import com.itpn.scvi.modelo.Empresa;
import com.itpn.scvi.modelo.Periodo;
import com.itpn.scvi.servicio.PeriodoService;
import com.itpn.scvi.servicio.VisitaService;
import com.itpn.scvi.util.ConexionDB;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VistaCoordinador extends JFrame {

    private static final Color COLOR_BARRA_OSCURA = new Color(0x0B1220);
    private static final Color COLOR_ACENTO_GUINDA  = new Color(0x881337);
    private static final Color COLOR_PRIMARIO_AZUL  = new Color(0x1B396A);
    private static final Color COLOR_FONDO_LIENZO   = new Color(0xF1F5F9);
    private static final Color COLOR_TARJETA        = Color.WHITE;
    private static final Color COLOR_BORDE_SUAVE    = new Color(0xDCE3EC);
    private static final Color COLOR_TEXTO_OSCURO   = new Color(0x0F172A);
    private static final Color COLOR_TEXTO_SECUND   = new Color(0x64748B);

    private static final Color COLOR_VERDE_TEXTO    = new Color(0x065F46);
    private static final Color COLOR_VERDE_FONDO    = new Color(0xD1FAE5);
    private static final Color COLOR_AMBAR_TEXTO    = new Color(0x92400E);
    private static final Color COLOR_AMBAR_FONDO    = new Color(0xFEF3C7);
    private static final Color COLOR_AZUL_TEXTO     = new Color(0x1E40AF);
    private static final Color COLOR_AZUL_FONDO     = new Color(0xDBEAFE);
    private static final Color COLOR_ROJO_TEXTO     = new Color(0x991B1B);
    private static final Color COLOR_ROJO_FONDO     = new Color(0xFEE2E2);

    private static final Color COLOR_PASO_INACTIVO  = new Color(0xCBD5E1);
    private static final Color COLOR_PASO_ACTIVO    = new Color(0x10B981);
    private static final Color COLOR_PASO_PROCESO   = new Color(0x2563EB);

    private final Coordinacion coordinador;
    private final List<JButton> botonesNav = new ArrayList<>();
    private final List<JButton> botonesFiltroEstado = new ArrayList<>();
    private final PeriodoService periodoService;
    private final EmpresaDAO empresaDAO;
    private final VisitaService visitaService;

    private CardLayout cardLayout;
    private JPanel panelContenido;

    // Componentes Página 1 (Solicitudes)
    private JTable tablaVisitas;
    private DefaultTableModel modeloVisitas;
    private TableRowSorter<DefaultTableModel> sorterVisitas;
    private JTextField txtBuscarVisitas;
    private JButton btnGestionarSeleccionada;
    private String filtroEstadoActual = "TODAS";
    private JLabel lblKpiTotal, lblKpiPendientes, lblKpiAceptadas, lblKpiConcluidas;

    // Componentes Página 2 (Periodos)
    private JTable tablaPeriodos;
    private DefaultTableModel modeloPeriodos;
    private JTextField txtFechaInicio, txtFechaFin;

    // Componentes Página 3 (Empresas)
    private JTable tablaEmpresas;
    private DefaultTableModel modeloEmpresas;
    private TableRowSorter<DefaultTableModel> sorterEmpresas;
    private JTextField txtBuscarEmpresas;

    // Componentes Página 4 (Reportes)
    private JTable tablaReportes;
    private DefaultTableModel modeloReportes;

    public VistaCoordinador(Coordinacion coordinador) {
        this.coordinador = coordinador;
        this.periodoService = new PeriodoService();
        this.empresaDAO = new EmpresaDAO();
        this.visitaService = new VisitaService();
        configurarVentana();
        inicializarComponentes();
        cargarVisitasDesdeBD();
    }

    private void configurarVentana() {
        setTitle("SCVI - Panel de Coordinación | ITPN");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(COLOR_FONDO_LIENZO);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        add(crearBarraSuperior(), BorderLayout.NORTH);

        cardLayout = new CardLayout();
        panelContenido = new JPanel(cardLayout);
        panelContenido.setBackground(COLOR_FONDO_LIENZO);

        panelContenido.add(crearPaginaSolicitudes(), "SOLICITUDES");
        panelContenido.add(crearPaginaPeriodos(), "PERIODOS");
        panelContenido.add(crearPaginaEmpresas(), "EMPRESAS");
        panelContenido.add(crearPaginaReportes(), "REPORTES"); // NUEVA PÁGINA

        add(panelContenido, BorderLayout.CENTER);
    }

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(COLOR_BARRA_OSCURA);
        barra.setPreferredSize(new Dimension(0, 56));

        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setOpaque(false);
        contenido.setBorder(new EmptyBorder(0, 26, 0, 26));

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        izquierda.setOpaque(false);

        JLabel lblMarca = new JLabel("SCVI  •  ITPN");
        lblMarca.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblMarca.setForeground(Color.WHITE);
        lblMarca.setIcon(crearIconoInstitucional(18));
        lblMarca.setIconTextGap(10);
        lblMarca.setBorder(new EmptyBorder(0, 0, 0, 18));
        izquierda.add(lblMarca);

        JButton btnNavSolicitudes = crearBotonNav("Solicitudes", true);
        btnNavSolicitudes.addActionListener(e -> {
            marcarPestanaActiva(btnNavSolicitudes);
            cardLayout.show(panelContenido, "SOLICITUDES");
            cargarVisitasDesdeBD();
        });

        JButton btnNavPeriodos = crearBotonNav("Periodos", false);
        btnNavPeriodos.addActionListener(e -> {
            marcarPestanaActiva(btnNavPeriodos);
            cardLayout.show(panelContenido, "PERIODOS");
            cargarPeriodos();
        });

        JButton btnNavEmpresas = crearBotonNav("Empresas", false);
        btnNavEmpresas.addActionListener(e -> {
            marcarPestanaActiva(btnNavEmpresas);
            cardLayout.show(panelContenido, "EMPRESAS");
            cargarEmpresas();
        });

        JButton btnNavReportes = crearBotonNav("Reportes / Evidencias", false); // NUEVO BOTÓN
        btnNavReportes.addActionListener(e -> {
            marcarPestanaActiva(btnNavReportes);
            cardLayout.show(panelContenido, "REPORTES");
            cargarReportes();
        });

        botonesNav.add(btnNavSolicitudes);
        botonesNav.add(btnNavPeriodos);
        botonesNav.add(btnNavEmpresas);
        botonesNav.add(btnNavReportes);

        izquierda.add(btnNavSolicitudes);
        izquierda.add(btnNavPeriodos);
        izquierda.add(btnNavEmpresas);
        izquierda.add(btnNavReportes);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 11));
        derecha.setOpaque(false);

        String nombre = (coordinador != null && coordinador.getNombres() != null)
                ? coordinador.getNombres() + " " + (coordinador.getApellidoP() != null ? coordinador.getApellidoP() : "")
                : "Coordinación";

        JLabel lblUsuario = new JLabel(nombre.trim() + "  •  Coordinación");
        lblUsuario.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblUsuario.setForeground(new Color(0xCBD5E1));

        JButton btnSalir = new JButton("Cerrar sesión");
        btnSalir.setBackground(new Color(0x1E293B));
        btnSalir.setForeground(new Color(0xF8FAFC));
        btnSalir.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnSalir.setFocusPainted(false);
        btnSalir.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSalir.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #334155; borderWidth: 1; hoverBackground: #881337; margin: 5,14,5,14");
        btnSalir.addActionListener(e -> {
            ConexionDB.cerrarConexion();
            dispose();
            new LoginView().setVisible(true);
        });

        derecha.add(lblUsuario);
        derecha.add(btnSalir);

        contenido.add(izquierda, BorderLayout.WEST);
        contenido.add(derecha, BorderLayout.EAST);

        JPanel lineaAcento = new JPanel();
        lineaAcento.setBackground(COLOR_ACENTO_GUINDA);
        lineaAcento.setPreferredSize(new Dimension(0, 3));

        barra.add(contenido, BorderLayout.CENTER);
        barra.add(lineaAcento, BorderLayout.SOUTH);
        return barra;
    }

    // =========================================================================
    // PÁGINA 1: SOLICITUDES
    // =========================================================================
    // (Se mantiene exactamente igual que en tu código original)
    private JPanel crearPaginaSolicitudes() {
        JPanel panelPrincipal = new JPanel(new BorderLayout(0, 18));
        panelPrincipal.setBackground(COLOR_FONDO_LIENZO);
        panelPrincipal.setBorder(new EmptyBorder(22, 28, 24, 28));

        panelPrincipal.add(crearEncabezadoSolicitudes(), BorderLayout.NORTH);

        JPanel panelCentro = new JPanel(new BorderLayout(0, 18));
        panelCentro.setOpaque(false);
        panelCentro.add(crearPanelKPIs(), BorderLayout.NORTH);
        panelCentro.add(crearTarjetaTablaVisitas(), BorderLayout.CENTER);

        panelPrincipal.add(panelCentro, BorderLayout.CENTER);
        return panelPrincipal;
    }

    private JPanel crearEncabezadoSolicitudes() {
        JPanel encabezado = new JPanel(new BorderLayout(16, 0));
        encabezado.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);

        JLabel lblTitulo = new JLabel("Gestión de Visitas Industriales");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblSubtitulo = new JLabel("Departamento de Gestión Tecnológica y Vinculación  •  Evaluación y seguimiento de expedientes");
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitulo.setForeground(COLOR_TEXTO_SECUND);

        textos.add(lblTitulo);
        textos.add(Box.createVerticalStrut(3));
        textos.add(lblSubtitulo);

        encabezado.add(textos, BorderLayout.WEST);
        return encabezado;
    }

    private JPanel crearPanelKPIs() {
        JPanel panelKPIs = new JPanel(new GridLayout(1, 4, 16, 0));
        panelKPIs.setOpaque(false);
        lblKpiTotal = new JLabel("0");
        lblKpiPendientes = new JLabel("0");
        lblKpiAceptadas = new JLabel("0");
        lblKpiConcluidas = new JLabel("0");

        panelKPIs.add(crearTarjetaKPI("VISITAS TOTALES", lblKpiTotal, "Registradas en el periodo", COLOR_PRIMARIO_AZUL));
        panelKPIs.add(crearTarjetaKPI("PENDIENTES", lblKpiPendientes, "Requieren dictamen", new Color(0xD97706)));
        panelKPIs.add(crearTarjetaKPI("ACEPTADAS", lblKpiAceptadas, "En operación / registro", COLOR_PASO_PROCESO));
        panelKPIs.add(crearTarjetaKPI("CONCLUIDAS", lblKpiConcluidas, "Expediente cerrado", COLOR_PASO_ACTIVO));
        return panelKPIs;
    }

    private JPanel crearTarjetaKPI(String titulo, JLabel lblValor, String detalle, Color colorAcento) {
        TarjetaKpi tarjeta = new TarjetaKpi(12, colorAcento);
        tarjeta.setLayout(new BorderLayout(0, 6));
        tarjeta.setBorder(new EmptyBorder(16, 20, 15, 20));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTitulo.setForeground(COLOR_TEXTO_SECUND);

        lblValor.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblValor.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblDetalle = new JLabel(detalle);
        lblDetalle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDetalle.setForeground(colorAcento);

        tarjeta.add(lblTitulo, BorderLayout.NORTH);
        tarjeta.add(lblValor, BorderLayout.CENTER);
        tarjeta.add(lblDetalle, BorderLayout.SOUTH);
        return tarjeta;
    }

    private JPanel crearTarjetaTablaVisitas() {
        TarjetaRedondeada contenedor = new TarjetaRedondeada(12);
        contenedor.setLayout(new BorderLayout(0, 14));
        contenedor.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel barraControles = new JPanel(new BorderLayout(16, 0));
        barraControles.setOpaque(false);

        JPanel zonaIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        zonaIzq.setOpaque(false);

        JLabel lblSubtituloTabla = new JLabel("Solicitudes");
        lblSubtituloTabla.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblSubtituloTabla.setForeground(COLOR_TEXTO_OSCURO);
        lblSubtituloTabla.setBorder(new EmptyBorder(0, 0, 0, 10));
        zonaIzq.add(lblSubtituloTabla);

        zonaIzq.add(crearPillFiltro("Todas", "TODAS", true));
        zonaIzq.add(crearPillFiltro("Pendientes", "Pendiente", false));
        zonaIzq.add(crearPillFiltro("Aceptadas", "Aceptada", false));
        zonaIzq.add(crearPillFiltro("Concluidas", "Concluida", false));

        JPanel zonaDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        zonaDer.setOpaque(false);

        txtBuscarVisitas = new JTextField();
        txtBuscarVisitas.setPreferredSize(new Dimension(250, 35));
        txtBuscarVisitas.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar folio, empresa o docente...");
        txtBuscarVisitas.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, crearIconoLupa());
        txtBuscarVisitas.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");
        txtBuscarVisitas.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { aplicarFiltrosVisitas(); }
            public void removeUpdate(DocumentEvent e) { aplicarFiltrosVisitas(); }
            public void changedUpdate(DocumentEvent e) { aplicarFiltrosVisitas(); }
        });

        btnGestionarSeleccionada = new JButton("Gestionar solicitud");
        btnGestionarSeleccionada.setPreferredSize(new Dimension(160, 35));
        btnGestionarSeleccionada.setBackground(COLOR_PRIMARIO_AZUL);
        btnGestionarSeleccionada.setForeground(Color.WHITE);
        btnGestionarSeleccionada.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnGestionarSeleccionada.setFocusPainted(false);
        btnGestionarSeleccionada.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGestionarSeleccionada.setEnabled(false);
        btnGestionarSeleccionada.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0");
        btnGestionarSeleccionada.addActionListener(e -> {
            int fila = tablaVisitas.getSelectedRow();
            if (fila != -1) {
                abrirModalGestionVisita(tablaVisitas.convertRowIndexToModel(fila));
            }
        });

        zonaDer.add(txtBuscarVisitas);
        zonaDer.add(btnGestionarSeleccionada);

        barraControles.add(zonaIzq, BorderLayout.WEST);
        barraControles.add(zonaDer, BorderLayout.EAST);
        contenedor.add(barraControles, BorderLayout.NORTH);

        String[] columnas = {"Folio", "Empresa", "Docente", "Materia", "Fecha", "Estado", "Progreso de la Visita"};
        modeloVisitas = new DefaultTableModel(new Object[0][0], columnas) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        tablaVisitas = new JTable(modeloVisitas) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(COLOR_TEXTO_SECUND);
                    g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
                    String mensaje = "No hay solicitudes de visita registradas.";
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(mensaje, (getWidth() - fm.stringWidth(mensaje)) / 2, getHeight() / 2);
                    g2.dispose();
                }
            }
        };

        sorterVisitas = new TableRowSorter<>(modeloVisitas);
        tablaVisitas.setRowSorter(sorterVisitas);
        tablaVisitas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaVisitas.setRowHeight(60);
        tablaVisitas.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tablaVisitas.setShowVerticalLines(false);
        tablaVisitas.setShowHorizontalLines(true);
        tablaVisitas.setGridColor(new Color(0xEEF2F6));
        tablaVisitas.setSelectionBackground(new Color(0xEFF6FF));
        tablaVisitas.setSelectionForeground(COLOR_TEXTO_OSCURO);
        tablaVisitas.setFillsViewportHeight(true);

        tablaVisitas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                btnGestionarSeleccionada.setEnabled(tablaVisitas.getSelectedRow() != -1);
            }
        });

        tablaVisitas.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int fila = tablaVisitas.getSelectedRow();
                    if (fila != -1) abrirModalGestionVisita(tablaVisitas.convertRowIndexToModel(fila));
                }
            }
        });

        configurarEstiloTabla(tablaVisitas, new int[]{
                SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT,
                SwingConstants.LEFT, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER
        });

        tablaVisitas.getColumnModel().getColumn(0).setPreferredWidth(75);
        tablaVisitas.getColumnModel().getColumn(1).setPreferredWidth(170);
        tablaVisitas.getColumnModel().getColumn(2).setPreferredWidth(160);
        tablaVisitas.getColumnModel().getColumn(3).setPreferredWidth(210);
        tablaVisitas.getColumnModel().getColumn(4).setPreferredWidth(105);
        tablaVisitas.getColumnModel().getColumn(5).setPreferredWidth(115);
        tablaVisitas.getColumnModel().getColumn(6).setPreferredWidth(270);
        tablaVisitas.getColumnModel().getColumn(5).setCellRenderer(new RenderizadorEstado());
        tablaVisitas.getColumnModel().getColumn(6).setCellRenderer(new RenderizadorStepTracker());

        JScrollPane scrollPane = new JScrollPane(tablaVisitas);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1));
        scrollPane.getViewport().setBackground(COLOR_TARJETA);
        contenedor.add(scrollPane, BorderLayout.CENTER);
        return contenedor;
    }

    private JButton crearPillFiltro(String etiqueta, String valorEstado, boolean activo) {
        JButton pill = new JButton(etiqueta);
        pill.setFont(new Font("SansSerif", Font.BOLD, 12));
        pill.setFocusPainted(false);
        pill.setCursor(new Cursor(Cursor.HAND_CURSOR));
        estilizarPillFiltro(pill, activo);
        pill.addActionListener(e -> {
            filtroEstadoActual = valorEstado;
            for (JButton b : botonesFiltroEstado) {
                estilizarPillFiltro(b, b == pill);
            }
            aplicarFiltrosVisitas();
        });
        botonesFiltroEstado.add(pill);
        return pill;
    }

    private void estilizarPillFiltro(JButton pill, boolean activo) {
        if (activo) {
            pill.setBackground(COLOR_PRIMARIO_AZUL);
            pill.setForeground(Color.WHITE);
            pill.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; margin: 5,12,5,12");
        } else {
            pill.setBackground(new Color(0xF8FAFC));
            pill.setForeground(COLOR_TEXTO_SECUND);
            pill.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #DCE3EC; borderWidth: 1; hoverBackground: #EFF6FF; margin: 5,12,5,12");
        }
    }

    // =========================================================================
    // PÁGINA 2: PERIODOS
    // =========================================================================
    private JPanel crearPaginaPeriodos() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(COLOR_FONDO_LIENZO);
        panel.setBorder(new EmptyBorder(22, 28, 24, 28));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel lblTitulo = new JLabel("Gestión de Periodos de Solicitud");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblSub = new JLabel("Controla las ventanas de fechas habilitadas para que los docentes registren nuevas solicitudes");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(COLOR_TEXTO_SECUND);

        header.add(lblTitulo);
        header.add(Box.createVerticalStrut(3));
        header.add(lblSub);
        panel.add(header, BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(18, 0));
        cuerpo.setOpaque(false);

        JPanel colIzq = new JPanel(new BorderLayout());
        colIzq.setOpaque(false);
        colIzq.setPreferredSize(new Dimension(350, 0));

        TarjetaRedondeada tarjetaForm = new TarjetaRedondeada(12);
        tarjetaForm.setLayout(new BoxLayout(tarjetaForm, BoxLayout.Y_AXIS));
        tarjetaForm.setBorder(new EmptyBorder(22, 24, 22, 24));

        JLabel lblFormTitulo = new JLabel("Nuevo Periodo");
        lblFormTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblFormTitulo.setForeground(COLOR_TEXTO_OSCURO);
        lblFormTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblFormDesc = new JLabel("<html><body style='width:225px;'>Ingresa el rango en formato <b>YYYY-MM-DD</b>. Al guardarlo quedará habilitado de inmediato.</body></html>");
        lblFormDesc.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblFormDesc.setForeground(COLOR_TEXTO_SECUND);
        lblFormDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblInicio = new JLabel("Fecha de Inicio");
        lblInicio.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblInicio.setForeground(new Color(0x334155));
        lblInicio.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtFechaInicio = new JTextField();
        txtFechaInicio.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtFechaInicio.setPreferredSize(new Dimension(0, 38));
        txtFechaInicio.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtFechaInicio.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. 2026-12-03");
        txtFechaInicio.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");

        JLabel lblFin = new JLabel("Fecha de Finalización");
        lblFin.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblFin.setForeground(new Color(0x334155));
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
        btnGuardar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnGuardar.setFocusPainted(false);
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnGuardar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0");
        btnGuardar.addActionListener(e -> guardarPeriodo());

        tarjetaForm.add(lblFormTitulo);
        tarjetaForm.add(Box.createVerticalStrut(4));
        tarjetaForm.add(lblFormDesc);
        tarjetaForm.add(Box.createVerticalStrut(18));
        tarjetaForm.add(lblInicio);
        tarjetaForm.add(Box.createVerticalStrut(6));
        tarjetaForm.add(txtFechaInicio);
        tarjetaForm.add(Box.createVerticalStrut(14));
        tarjetaForm.add(lblFin);
        tarjetaForm.add(Box.createVerticalStrut(6));
        tarjetaForm.add(txtFechaFin);
        tarjetaForm.add(Box.createVerticalStrut(20));
        tarjetaForm.add(btnGuardar);

        colIzq.add(tarjetaForm, BorderLayout.NORTH);

        TarjetaRedondeada tarjetaTabla = new TarjetaRedondeada(12);
        tarjetaTabla.setLayout(new BorderLayout(0, 12));
        tarjetaTabla.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel lblHistorial = new JLabel("Historial de Periodos");
        lblHistorial.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblHistorial.setForeground(COLOR_TEXTO_OSCURO);
        tarjetaTabla.add(lblHistorial, BorderLayout.NORTH);

        String[] cols = {"ID", "Fecha Inicio", "Fecha Fin", "Estado"};
        modeloPeriodos = new DefaultTableModel(new Object[0][0], cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaPeriodos = new JTable(modeloPeriodos);
        tablaPeriodos.setRowHeight(44);
        tablaPeriodos.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tablaPeriodos.setShowVerticalLines(false);
        tablaPeriodos.setShowHorizontalLines(true);
        tablaPeriodos.setGridColor(new Color(0xEEF2F6));
        tablaPeriodos.setFillsViewportHeight(true);

        configurarEstiloTabla(tablaPeriodos, new int[]{
                SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER
        });
        tablaPeriodos.getColumnModel().getColumn(3).setCellRenderer(new RenderizadorEstadoPeriodo());

        JScrollPane scroll = new JScrollPane(tablaPeriodos);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1));
        scroll.getViewport().setBackground(COLOR_TARJETA);
        tarjetaTabla.add(scroll, BorderLayout.CENTER);

        cuerpo.add(colIzq, BorderLayout.WEST);
        cuerpo.add(tarjetaTabla, BorderLayout.CENTER);
        panel.add(cuerpo, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // PÁGINA 3: EMPRESAS
    // =========================================================================
    private JPanel crearPaginaEmpresas() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(COLOR_FONDO_LIENZO);
        panel.setBorder(new EmptyBorder(22, 28, 24, 28));

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);

        JLabel lblTitulo = new JLabel("Catálogo de Empresas Aliadas");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblSub = new JLabel("Organizaciones y plantas industriales autorizadas para recibir estudiantes");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(COLOR_TEXTO_SECUND);

        textos.add(lblTitulo);
        textos.add(Box.createVerticalStrut(3));
        textos.add(lblSub);
        header.add(textos, BorderLayout.WEST);

        JButton btnNueva = new JButton("+ Nueva Empresa");
        btnNueva.setPreferredSize(new Dimension(155, 38));
        btnNueva.setBackground(COLOR_PRIMARIO_AZUL);
        btnNueva.setForeground(Color.WHITE);
        btnNueva.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnNueva.setFocusPainted(false);
        btnNueva.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNueva.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0");
        btnNueva.addActionListener(e -> agregarEmpresa());
        header.add(btnNueva, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);

        TarjetaRedondeada tarjeta = new TarjetaRedondeada(12);
        tarjeta.setLayout(new BorderLayout(0, 14));
        tarjeta.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel barraTabla = new JPanel(new BorderLayout());
        barraTabla.setOpaque(false);
        JLabel lblLista = new JLabel("Empresas Registradas");
        lblLista.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblLista.setForeground(COLOR_TEXTO_OSCURO);

        txtBuscarEmpresas = new JTextField();
        txtBuscarEmpresas.setPreferredSize(new Dimension(260, 35));
        txtBuscarEmpresas.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar empresa, colonia o correo...");
        txtBuscarEmpresas.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, crearIconoLupa());
        txtBuscarEmpresas.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");
        txtBuscarEmpresas.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrarEmpresas(); }
            public void removeUpdate(DocumentEvent e) { filtrarEmpresas(); }
            public void changedUpdate(DocumentEvent e) { filtrarEmpresas(); }
        });

        barraTabla.add(lblLista, BorderLayout.WEST);
        barraTabla.add(txtBuscarEmpresas, BorderLayout.EAST);
        tarjeta.add(barraTabla, BorderLayout.NORTH);

        String[] cols = {"ID", "Nombre Empresa", "Calle", "Núm. Ext", "Colonia", "Correo"};
        modeloEmpresas = new DefaultTableModel(new Object[0][0], cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaEmpresas = new JTable(modeloEmpresas);
        sorterEmpresas = new TableRowSorter<>(modeloEmpresas);
        tablaEmpresas.setRowSorter(sorterEmpresas);
        tablaEmpresas.setRowHeight(44);
        tablaEmpresas.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tablaEmpresas.setShowVerticalLines(false);
        tablaEmpresas.setShowHorizontalLines(true);
        tablaEmpresas.setGridColor(new Color(0xEEF2F6));
        tablaEmpresas.setFillsViewportHeight(true);

        configurarEstiloTabla(tablaEmpresas, new int[]{
                SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT,
                SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT
        });

        tablaEmpresas.getColumnModel().getColumn(0).setPreferredWidth(60);
        tablaEmpresas.getColumnModel().getColumn(1).setPreferredWidth(220);
        tablaEmpresas.getColumnModel().getColumn(2).setPreferredWidth(180);
        tablaEmpresas.getColumnModel().getColumn(3).setPreferredWidth(90);
        tablaEmpresas.getColumnModel().getColumn(4).setPreferredWidth(150);
        tablaEmpresas.getColumnModel().getColumn(5).setPreferredWidth(210);

        JScrollPane scroll = new JScrollPane(tablaEmpresas);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1));
        scroll.getViewport().setBackground(COLOR_TARJETA);
        tarjeta.add(scroll, BorderLayout.CENTER);
        panel.add(tarjeta, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // PÁGINA 4: REPORTES Y EVIDENCIAS
    // =========================================================================
    private JPanel crearPaginaReportes() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(COLOR_FONDO_LIENZO);
        panel.setBorder(new EmptyBorder(22, 28, 24, 28));

        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setOpaque(false);

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);

        JLabel lblTitulo = new JLabel("Repositorio de Reportes y Evidencias");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblSub = new JLabel("Historial documental de visitas concluidas. Haz doble clic en un documento para abrirlo.");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(COLOR_TEXTO_SECUND);

        textos.add(lblTitulo);
        textos.add(Box.createVerticalStrut(3));
        textos.add(lblSub);
        header.add(textos, BorderLayout.WEST);
        panel.add(header, BorderLayout.NORTH);

        TarjetaRedondeada tarjeta = new TarjetaRedondeada(12);
        tarjeta.setLayout(new BorderLayout(0, 14));
        tarjeta.setBorder(new EmptyBorder(18, 22, 18, 22));

        String[] cols = {"ID Visita", "Empresa", "Docente", "Fecha", "Carta Pres.", "Carta Agrad.", "Reporte Gral.", "Acuse Firmado"};
        modeloReportes = new DefaultTableModel(new Object[0][0], cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaReportes = new JTable(modeloReportes);
        tablaReportes.setRowHeight(44);
        tablaReportes.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tablaReportes.setShowVerticalLines(false);
        tablaReportes.setShowHorizontalLines(true);
        tablaReportes.setGridColor(new Color(0xEEF2F6));
        tablaReportes.setFillsViewportHeight(true);

        configurarEstiloTabla(tablaReportes, new int[]{
                SwingConstants.CENTER, SwingConstants.LEFT, SwingConstants.LEFT, SwingConstants.CENTER,
                SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER, SwingConstants.CENTER
        });

        // Doble clic para abrir PDFs
        tablaReportes.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tablaReportes.getSelectedRow();
                    int col = tablaReportes.getSelectedColumn();
                    if (row != -1 && col >= 4 && col <= 7) {
                        String path = (String) modeloReportes.getValueAt(row, col);
                        if (path != null && !path.isEmpty()) {
                            try {
                                File file = new File(path);
                                if (file.exists()) {
                                    Desktop.getDesktop().open(file);
                                } else {
                                    JOptionPane.showMessageDialog(null, "El archivo no se encuentra en la ruta especificada.", "Error", JOptionPane.ERROR_MESSAGE);
                                }
                            } catch (Exception ex) {
                                JOptionPane.showMessageDialog(null, "No se pudo abrir el PDF:\n" + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                            }
                        } else {
                            JOptionPane.showMessageDialog(null, "No hay archivo adjunto para esta columna.", "Información", JOptionPane.INFORMATION_MESSAGE);
                        }
                    }
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tablaReportes);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1));
        scroll.getViewport().setBackground(COLOR_TARJETA);
        tarjeta.add(scroll, BorderLayout.CENTER);
        panel.add(tarjeta, BorderLayout.CENTER);
        return panel;
    }

    // =========================================================================
    // UTILIDADES
    // =========================================================================
    private void configurarEstiloTabla(JTable tabla, int[] alineaciones) {
        JTableHeader header = tabla.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(new Color(0xF8FAFC));
        header.setForeground(new Color(0x475569));
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);

        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                int align = column < alineaciones.length ? alineaciones[column] : SwingConstants.LEFT;
                lbl.setHorizontalAlignment(align);
                lbl.setBackground(new Color(0xF8FAFC));
                lbl.setForeground(new Color(0x475569));
                lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, COLOR_BORDE_SUAVE),
                        new EmptyBorder(0, 12, 0, 12)
                ));
                return lbl;
            }
        });

        for (int i = 0; i < alineaciones.length && i < tabla.getColumnCount(); i++) {
            final int align = alineaciones[i];
            final int colIdx = i;
            tabla.getColumnModel().getColumn(i).setCellRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                    JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                    lbl.setHorizontalAlignment(align);
                    lbl.setBorder(new EmptyBorder(0, 12, 0, 12));
                    if (colIdx == 0) {
                        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
                        lbl.setForeground(COLOR_PRIMARIO_AZUL);
                    } else {
                        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
                        lbl.setForeground(COLOR_TEXTO_OSCURO);
                    }
                    return lbl;
                }
            });
        }
    }

    private Icon crearIconoInstitucional(int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_ACENTO_GUINDA);
                g2.fillRoundRect(x, y, size, size, 5, 5);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawLine(x + 5, y + 6, x + size - 5, y + 6);
                g2.drawLine(x + size / 2, y + 6, x + size / 2, y + size - 5);
                g2.dispose();
            }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    private Icon crearIconoLupa() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_TEXTO_SECUND);
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawOval(x + 2, y + 2, 9, 9);
                g2.drawLine(x + 10, y + 10, x + 14, y + 14);
                g2.dispose();
            }
            @Override public int getIconWidth() { return 16; }
            @Override public int getIconHeight() { return 16; }
        };
    }

    // =========================================================================
    // MÉTODOS LÓGICOS
    // =========================================================================
    public void cargarVisitasDesdeBD() {
        modeloVisitas.setRowCount(0);
        VisitaDAO dao = new VisitaDAO();
        for (Object[] fila : dao.obtenerTodasLasVisitas()) {
            modeloVisitas.addRow(fila);
        }
        actualizarKPIs();
    }

    private void actualizarKPIs() {
        int total = modeloVisitas.getRowCount();
        int p = 0, a = 0, c = 0;
        for (int i = 0; i < total; i++) {
            String est = String.valueOf(modeloVisitas.getValueAt(i, 5));
            if ("Pendiente".equals(est)) p++;
            else if ("Aceptada".equals(est)) a++;
            else if ("Concluida".equals(est)) c++;
        }
        lblKpiTotal.setText(String.valueOf(total));
        lblKpiPendientes.setText(String.valueOf(p));
        lblKpiAceptadas.setText(String.valueOf(a));
        lblKpiConcluidas.setText(String.valueOf(c));
    }

    private void aplicarFiltrosVisitas() {
        String texto = txtBuscarVisitas.getText().trim();
        List<RowFilter<Object, Object>> filtros = new ArrayList<>();
        if (!texto.isEmpty()) filtros.add(RowFilter.regexFilter("(?i)" + texto));
        if (!"TODAS".equals(filtroEstadoActual)) filtros.add(RowFilter.regexFilter("^" + filtroEstadoActual + "$", 5));

        if (filtros.isEmpty()) sorterVisitas.setRowFilter(null);
        else if (filtros.size() == 1) sorterVisitas.setRowFilter(filtros.get(0));
        else sorterVisitas.setRowFilter(RowFilter.andFilter(filtros));
    }

    private void abrirModalGestionVisita(int filaModelo) {
        int idVisita = Integer.parseInt(modeloVisitas.getValueAt(filaModelo, 0).toString().replace("V-", ""));
        String empresa = modeloVisitas.getValueAt(filaModelo, 1).toString();
        String estado = modeloVisitas.getValueAt(filaModelo, 5).toString();

        if ("Rechazada".equals(estado)) {
            JOptionPane.showMessageDialog(this, "Solicitud rechazada, no editable.", "Bloqueada", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new DialogoGestionVisita(this, coordinador, idVisita, empresa, estado).setVisible(true);
    }

    private void cargarPeriodos() {
        modeloPeriodos.setRowCount(0);
        LocalDate hoy = LocalDate.now();
        for (Periodo p : periodoService.obtenerTodosLosPeriodos()) {
            boolean activo = p.getFechaInicio() != null && p.getFechaFinalizacion() != null
                    && !hoy.isBefore(p.getFechaInicio().toLocalDate())
                    && !hoy.isAfter(p.getFechaFinalizacion().toLocalDate());
            modeloPeriodos.addRow(new Object[]{
                    p.getIdPeriodo(),
                    p.getFechaInicio(),
                    p.getFechaFinalizacion(),
                    activo ? "Activo" : "Finalizado"
            });
        }
    }

    private void guardarPeriodo() {
        try {
            String start = txtFechaInicio.getText().trim();
            String end = txtFechaFin.getText().trim();
            if (start.isEmpty() || end.isEmpty()) return;

            Periodo p = new Periodo();
            p.setFechaInicio(Date.valueOf(start));
            p.setFechaFinalizacion(Date.valueOf(end));

            String result = periodoService.configurarNuevoPeriodo(p);
            if ("OK".equals(result)) {
                JOptionPane.showMessageDialog(this, "Periodo guardado y activado.");
                txtFechaInicio.setText("");
                txtFechaFin.setText("");
                cargarPeriodos();
            } else {
                JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Formato de fecha incorrecto (YYYY-MM-DD).");
        }
    }

    private void cargarEmpresas() {
        modeloEmpresas.setRowCount(0);
        for (Empresa e : empresaDAO.obtenerTodas()) {
            modeloEmpresas.addRow(new Object[]{e.getIdEmpresa(), e.getNombre(), e.getCalle(), e.getNumeroExt(), e.getColonia(), e.getCorreo()});
        }
    }

    private void filtrarEmpresas() {
        String texto = txtBuscarEmpresas.getText().trim();
        if (texto.isEmpty()) {
            sorterEmpresas.setRowFilter(null);
        } else {
            sorterEmpresas.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
        }
    }

    private void agregarEmpresa() {
        JTextField txtNombre = new JTextField();
        JTextField txtCalle = new JTextField();
        JTextField txtNum = new JTextField();
        JTextField txtCol = new JTextField();
        JTextField txtCorreo = new JTextField();
        Object[] message = {
                "Nombre:", txtNombre,
                "Calle:", txtCalle,
                "Número:", txtNum,
                "Colonia:", txtCol,
                "Correo:", txtCorreo
        };
        if (JOptionPane.showConfirmDialog(this, message, "Nueva Empresa", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            Empresa emp = new Empresa();
            emp.setNombre(txtNombre.getText());
            emp.setCalle(txtCalle.getText());
            emp.setNumeroExt(txtNum.getText());
            emp.setColonia(txtCol.getText());
            emp.setCorreo(txtCorreo.getText());
            if (empresaDAO.agregarEmpresa(emp)) {
                cargarEmpresas();
            }
        }
    }

    private void cargarReportes() {
        modeloReportes.setRowCount(0);
        for (Object[] row : visitaService.obtenerVisitasParaReportes()) {
            modeloReportes.addRow(row);
        }
    }

    private JButton crearBotonNav(String texto, boolean activa) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        estilizarBotonNav(btn, activa);
        return btn;
    }

    private void estilizarBotonNav(JButton btn, boolean activa) {
        if (activa) {
            btn.setBackground(COLOR_ACENTO_GUINDA);
            btn.setForeground(Color.WHITE);
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; margin: 6,16,6,16");
        } else {
            btn.setBackground(COLOR_BARRA_OSCURA);
            btn.setForeground(new Color(0xCBD5E1));
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; hoverBackground: #1E293B; margin: 6,16,6,16");
        }
    }

    private void marcarPestanaActiva(JButton activa) {
        for (JButton b : botonesNav) estilizarBotonNav(b, b == activa);
    }

    private static class TarjetaRedondeada extends JPanel {
        private final int radio;
        public TarjetaRedondeada(int radio) { this.radio = radio; setOpaque(false); }
        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(COLOR_TARJETA);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio, radio);
            g2.setColor(COLOR_BORDE_SUAVE);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio, radio);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class TarjetaKpi extends JPanel {
        private final int radio;
        private final Color acento;
        TarjetaKpi(int radio, Color acento) {
            this.radio = radio;
            this.acento = acento;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(COLOR_TARJETA);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radio, radio);

            Shape clipOld = g2.getClip();
            g2.clip(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radio, radio));
            g2.setColor(acento);
            g2.fillRect(0, 0, getWidth(), 4);
            g2.setClip(clipOld);

            g2.setColor(COLOR_BORDE_SUAVE);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio, radio);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class RenderizadorEstadoPeriodo extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String estado = value != null ? value.toString() : "Finalizado";
            boolean esActivo = "Activo".equals(estado);
            Color fondo = esActivo ? COLOR_VERDE_FONDO : new Color(0xF1F5F9);
            Color texto = esActivo ? COLOR_VERDE_TEXTO : COLOR_TEXTO_SECUND;

            JPanel contenedor = new JPanel(new GridBagLayout());
            contenedor.setOpaque(true);
            contenedor.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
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
            pill.setForeground(texto);
            pill.setFont(new Font("SansSerif", Font.BOLD, 11));
            pill.setBorder(new EmptyBorder(4, 12, 4, 12));
            pill.setOpaque(false);
            contenedor.add(pill);
            return contenedor;
        }
    }

    private static class RenderizadorEstado extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String estado = value != null ? value.toString() : "Pendiente";
            Color fondo, texto;
            switch (estado) {
                case "Aceptada" -> { fondo = COLOR_VERDE_FONDO; texto = COLOR_VERDE_TEXTO; }
                case "Concluida" -> { fondo = COLOR_AZUL_FONDO; texto = COLOR_AZUL_TEXTO; }
                case "Rechazada" -> { fondo = COLOR_ROJO_FONDO; texto = COLOR_ROJO_TEXTO; }
                default -> { fondo = COLOR_AMBAR_FONDO; texto = COLOR_AMBAR_TEXTO; }
            }
            JPanel contenedor = new JPanel(new GridBagLayout());
            contenedor.setOpaque(true);
            contenedor.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            JLabel pill = new JLabel(estado) {
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(fondo);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setForeground(texto);
            pill.setFont(new Font("SansSerif", Font.BOLD, 11));
            pill.setBorder(new EmptyBorder(4, 12, 4, 12));
            pill.setOpaque(false);
            contenedor.add(pill);
            return contenedor;
        }
    }

    private static class RenderizadorStepTracker extends DefaultTableCellRenderer {
        private static final String[] ETAPAS = {"Solicitud", "Aprobación", "Registro", "Concluida"};
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String estado = value != null ? value.toString() : "Pendiente";
            JPanel panel = new JPanel() {
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int ancho = getWidth(), alto = getHeight();
                    int yCirculo = alto / 2 - 5, radio = 7;
                    int margen = 34, espacio = Math.max(40, (ancho - margen * 2) / 3);
                    int pasosActivos; Color colorActivo;
                    switch (estado) {
                        case "Aceptada" -> { pasosActivos = 2; colorActivo = COLOR_PASO_PROCESO; }
                        case "En Proceso" -> { pasosActivos = 3; colorActivo = COLOR_PASO_PROCESO; }
                        case "Concluida" -> { pasosActivos = 4; colorActivo = COLOR_PASO_ACTIVO; }
                        case "Rechazada" -> { pasosActivos = 2; colorActivo = COLOR_ROJO_TEXTO; }
                        default -> { pasosActivos = 1; colorActivo = COLOR_PASO_PROCESO; }
                    }
                    g2.setColor(COLOR_PASO_INACTIVO);
                    g2.setStroke(new BasicStroke(2.5f));
                    g2.drawLine(margen, yCirculo, margen + espacio * 3, yCirculo);
                    if (pasosActivos > 1) {
                        g2.setColor(colorActivo);
                        g2.drawLine(margen, yCirculo, margen + espacio * (pasosActivos - 1), yCirculo);
                    }
                    g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                    FontMetrics fm = g2.getFontMetrics();
                    for (int i = 0; i < ETAPAS.length; i++) {
                        int x = margen + i * espacio;
                        boolean completado = i < pasosActivos;
                        if (completado) {
                            g2.setColor(colorActivo);
                            g2.fillOval(x - radio, yCirculo - radio, radio * 2, radio * 2);
                            g2.setColor(Color.WHITE);
                            g2.setStroke(new BasicStroke(1.8f));
                            if ("Rechazada".equals(estado) && i == pasosActivos - 1) {
                                g2.drawLine(x - 3, yCirculo - 3, x + 3, yCirculo + 3);
                                g2.drawLine(x + 3, yCirculo - 3, x - 3, yCirculo + 3);
                            } else {
                                g2.drawLine(x - 3, yCirculo, x - 1, yCirculo + 3);
                                g2.drawLine(x - 1, yCirculo + 3, x + 4, yCirculo - 3);
                            }
                        } else {
                            g2.setColor(Color.WHITE);
                            g2.fillOval(x - radio, yCirculo - radio, radio * 2, radio * 2);
                            g2.setColor(COLOR_PASO_INACTIVO);
                            g2.setStroke(new BasicStroke(2f));
                            g2.drawOval(x - radio, yCirculo - radio, radio * 2, radio * 2);
                        }
                        g2.setColor(completado ? COLOR_TEXTO_OSCURO : COLOR_TEXTO_SECUND);
                        String etiqueta = ETAPAS[i];
                        g2.drawString(etiqueta, x - (fm.stringWidth(etiqueta) / 2), yCirculo + radio + 13);
                    }
                    g2.dispose();
                }
            };
            panel.setOpaque(true);
            panel.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return panel;
        }
    }
}
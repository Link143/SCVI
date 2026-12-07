package com.itpn.scvi.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.itpn.scvi.modelo.Docente;
import com.itpn.scvi.servicio.PeriodoService;
import com.itpn.scvi.servicio.VisitaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class VistaDocente extends JFrame {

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

    private enum EstadoPaso {
        BLOQUEADO, ACTIVO, COMPLETADO
    }

    private final Docente docente;
    private final List<JButton> botonesNav = new ArrayList<>();
    private final VisitaService visitaService;
    private final PeriodoService periodoService;

    private JLabel lblStatSolicitudes, lblStatAceptadas, lblStatReportes;
    private JLabel lblVisitaSeleccionada, lblEstadoVisitaSeleccionada, lblDetalleVisitaSeleccionada;

    private JPanel bannerAvisoReprogramacion;
    private JLabel lblTextoBannerReprogramacion;
    private boolean alertaInicialMostrada = false;

    private JButton btnActivarFormulario, btnHabilitarReporte, btnAdjuntarEvidencias;
    private JButton btnReprogramarVisita, btnVerCasosExcepcionales, btnEliminarSolicitud;

    private JTable tablaSolicitudes;
    private DefaultTableModel modeloTabla;
    private TableRowSorter<DefaultTableModel> sorter;
    private JTextField txtBuscar;

    public VistaDocente(Docente docente) {
        this.docente = docente;
        this.visitaService = new VisitaService();
        this.periodoService = new PeriodoService();

        configurarVentana();
        inicializarComponentes();
        actualizarTabla();
        establecerAccionesHabilitadas(false);
    }

    private void configurarVentana() {
        setTitle("SCVI - Docente | ITPN");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(COLOR_FONDO_LIENZO);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        add(crearBarraSuperior(), BorderLayout.NORTH);

        JPanel lienzo = new JPanel(new BorderLayout(0, 14));
        lienzo.setBackground(COLOR_FONDO_LIENZO);
        lienzo.setBorder(new EmptyBorder(18, 28, 22, 28));

        JPanel bloqueNorte = new JPanel();
        bloqueNorte.setLayout(new BoxLayout(bloqueNorte, BoxLayout.Y_AXIS));
        bloqueNorte.setOpaque(false);
        bloqueNorte.add(crearEncabezadoDocente());
        bloqueNorte.add(Box.createVerticalStrut(12));
        bloqueNorte.add(crearBannerReprogramacion());

        lienzo.add(bloqueNorte, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 14));
        centro.setOpaque(false);
        centro.add(crearBarraContextoDocente(), BorderLayout.NORTH);
        centro.add(crearAreaTrabajoDividida(), BorderLayout.CENTER);

        lienzo.add(centro, BorderLayout.CENTER);
        add(lienzo, BorderLayout.CENTER);
    }

    private JPanel crearBannerReprogramacion() {
        bannerAvisoReprogramacion = new JPanel(new BorderLayout(12, 0));
        bannerAvisoReprogramacion.setBackground(new Color(0xFEF3C7));
        bannerAvisoReprogramacion.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 4, 1, 1, new Color(0xD97706)),
                new EmptyBorder(10, 16, 10, 16)
        ));
        bannerAvisoReprogramacion.setVisible(false);

        lblTextoBannerReprogramacion = new JLabel();
        lblTextoBannerReprogramacion.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblTextoBannerReprogramacion.setForeground(new Color(0x92400E));

        JButton btnFiltrarReprog = new JButton("Ver solicitudes");
        btnFiltrarReprog.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnFiltrarReprog.setBackground(new Color(0xD97706));
        btnFiltrarReprog.setForeground(Color.WHITE);
        btnFiltrarReprog.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnFiltrarReprog.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; margin: 5,12,5,12");
        btnFiltrarReprog.addActionListener(e -> txtBuscar.setText("Reprogramacion"));

        bannerAvisoReprogramacion.add(lblTextoBannerReprogramacion, BorderLayout.CENTER);
        bannerAvisoReprogramacion.add(btnFiltrarReprog, BorderLayout.EAST);
        return bannerAvisoReprogramacion;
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

        JButton btnNavMisVisitas = crearBotonNav("Mis Visitas", true);
        btnNavMisVisitas.addActionListener(e -> {
            marcarPestanaActiva(btnNavMisVisitas);
            actualizarTabla();
            txtBuscar.setText("");
        });

        botonesNav.add(btnNavMisVisitas);
        izquierda.add(btnNavMisVisitas);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 11));
        derecha.setOpaque(false);

        String nombre = docente != null ? docente.getNombres() + " " + docente.getApellidoP() : "Docente";
        JLabel lblUsuario = new JLabel(nombre.trim() + "  •  Docente");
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
            com.itpn.scvi.util.ConexionDB.cerrarConexion();
            dispose();
            new LoginView().setVisible(true);
        });

        derecha.add(lblUsuario);
        derecha.add(btnSalir);

        contenido.add(izquierda, BorderLayout.WEST);
        contenido.add(derecha, BorderLayout.EAST);

        JPanel lineaGuinda = new JPanel();
        lineaGuinda.setBackground(COLOR_ACENTO_GUINDA);
        lineaGuinda.setPreferredSize(new Dimension(0, 3));

        barra.add(contenido, BorderLayout.CENTER);
        barra.add(lineaGuinda, BorderLayout.SOUTH);
        return barra;
    }

    private JPanel crearEncabezadoDocente() {
        JPanel encabezado = new JPanel(new BorderLayout(16, 0));
        encabezado.setOpaque(false);
        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);

        String academia = (docente != null && docente.getAcademia() != null) ? docente.getAcademia() : "Área Académica";
        JLabel lblTitulo = new JLabel("Mis Visitas Industriales");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblSubtitulo = new JLabel(academia);
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubtitulo.setForeground(COLOR_TEXTO_SECUND);

        textos.add(lblTitulo);
        textos.add(Box.createVerticalStrut(3));
        textos.add(lblSubtitulo);

        JButton btnSolicitar = new JButton("+ Solicitar visita");
        btnSolicitar.setPreferredSize(new Dimension(160, 38));
        btnSolicitar.setBackground(COLOR_PRIMARIO_AZUL);
        btnSolicitar.setForeground(Color.WHITE);
        btnSolicitar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnSolicitar.setFocusPainted(false);
        btnSolicitar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSolicitar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0");
        btnSolicitar.addActionListener(e -> abrirDialogoSolicitarVisita());

        boolean periodoAbierto = periodoService.obtenerPeriodoActivo() != null;
        if (!periodoAbierto) {
            btnSolicitar.setEnabled(false);
            btnSolicitar.setBackground(new Color(0x94A3B8));
            btnSolicitar.setText("Periodo cerrado");
        }

        encabezado.add(textos, BorderLayout.WEST);
        encabezado.add(btnSolicitar, BorderLayout.EAST);
        return encabezado;
    }

    private JPanel crearBarraContextoDocente() {
        JPanel barraContexto = new JPanel(new GridLayout(1, 4, 16, 0));
        barraContexto.setOpaque(false);

        lblStatSolicitudes = new JLabel("0");
        lblStatAceptadas = new JLabel("0");
        lblStatReportes = new JLabel("0");

        boolean periodoAbierto = periodoService.obtenerPeriodoActivo() != null;
        String estadoPeriodo = periodoAbierto ? "ABIERTO" : "CERRADO";
        Color colorPeriodo = periodoAbierto ? COLOR_VERDE_TEXTO : COLOR_ROJO_TEXTO;
        String detallePeriodo = periodoAbierto ? "Recepción de solicitudes activa" : "Fuera de fechas autorizadas";

        barraContexto.add(crearTarjetaMetricaTexto("PERIODO DE SOLICITUDES", estadoPeriodo, detallePeriodo, colorPeriodo));
        barraContexto.add(crearTarjetaMetricaNumero("MIS SOLICITUDES", lblStatSolicitudes, "Registradas", COLOR_PRIMARIO_AZUL));
        barraContexto.add(crearTarjetaMetricaNumero("VISITAS ACEPTADAS", lblStatAceptadas, "Autorizadas", COLOR_PASO_PROCESO));
        barraContexto.add(crearTarjetaMetricaNumero("REPORTES PENDIENTES", lblStatReportes, "Por entregar", new Color(0xD97706)));

        return barraContexto;
    }

    private JPanel crearTarjetaMetricaTexto(String etiqueta, String valor, String detalle, Color colorAcento) {
        TarjetaKpi card = new TarjetaKpi(12, colorAcento);
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(new EmptyBorder(14, 18, 13, 18));

        JLabel lblEtq = new JLabel(etiqueta);
        lblEtq.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblEtq.setForeground(COLOR_TEXTO_SECUND);

        JLabel lblVal = new JLabel(valor);
        lblVal.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblVal.setForeground(colorAcento);

        JLabel lblDet = new JLabel(detalle);
        lblDet.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDet.setForeground(COLOR_TEXTO_SECUND);

        card.add(lblEtq, BorderLayout.NORTH);
        card.add(lblVal, BorderLayout.CENTER);
        card.add(lblDet, BorderLayout.SOUTH);
        return card;
    }

    private JPanel crearTarjetaMetricaNumero(String etiqueta, JLabel lblNumero, String detalle, Color colorAcento) {
        TarjetaKpi card = new TarjetaKpi(12, colorAcento);
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(new EmptyBorder(14, 18, 13, 18));

        JLabel lblEtq = new JLabel(etiqueta);
        lblEtq.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblEtq.setForeground(COLOR_TEXTO_SECUND);

        lblNumero.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblNumero.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblDet = new JLabel(detalle);
        lblDet.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDet.setForeground(colorAcento);

        card.add(lblEtq, BorderLayout.NORTH);
        card.add(lblNumero, BorderLayout.CENTER);
        card.add(lblDet, BorderLayout.SOUTH);
        return card;
    }

    private JComponent crearAreaTrabajoDividida() {
        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        split.setOpaque(false);
        split.setBorder(null);
        split.setDividerSize(14);
        split.setResizeWeight(0.67);
        split.setLeftComponent(crearTarjetaTablaDocente());
        split.setRightComponent(crearPanelOperativoVisita());
        return split;
    }

    private JPanel crearTarjetaTablaDocente() {
        TarjetaRedondeada contenedor = new TarjetaRedondeada(12);
        contenedor.setLayout(new BorderLayout(0, 14));
        contenedor.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel superior = new JPanel(new BorderLayout(12, 0));
        superior.setOpaque(false);

        JLabel lblTituloTabla = new JLabel("Solicitudes Registradas");
        lblTituloTabla.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTituloTabla.setForeground(COLOR_TEXTO_OSCURO);

        txtBuscar = new JTextField();
        txtBuscar.setPreferredSize(new Dimension(250, 35));
        txtBuscar.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar folio, empresa o estado");
        txtBuscar.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, crearIconoLupa());
        txtBuscar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrarTabla(); }
            public void removeUpdate(DocumentEvent e) { filtrarTabla(); }
            public void changedUpdate(DocumentEvent e) { filtrarTabla(); }
        });

        superior.add(lblTituloTabla, BorderLayout.WEST);
        superior.add(txtBuscar, BorderLayout.EAST);
        contenedor.add(superior, BorderLayout.NORTH);

        String[] columnas = {"Folio", "Empresa", "Materia", "Fecha", "Estado", "Progreso"};
        modeloTabla = new DefaultTableModel(new Object[0][0], columnas) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        tablaSolicitudes = new JTable(modeloTabla) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(COLOR_TEXTO_SECUND);
                    g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
                    String mensaje = "Sin solicitudes registradas.";
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(mensaje, (getWidth() - fm.stringWidth(mensaje)) / 2, getHeight() / 2);
                    g2.dispose();
                }
            }
        };

        sorter = new TableRowSorter<>(modeloTabla);
        tablaSolicitudes.setRowSorter(sorter);
        tablaSolicitudes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaSolicitudes.setRowHeight(60);
        tablaSolicitudes.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tablaSolicitudes.setShowVerticalLines(false);
        tablaSolicitudes.setShowHorizontalLines(true);
        tablaSolicitudes.setGridColor(new Color(0xEEF2F6));
        tablaSolicitudes.setSelectionBackground(new Color(0xEFF6FF));
        tablaSolicitudes.setSelectionForeground(COLOR_TEXTO_OSCURO);
        tablaSolicitudes.setFillsViewportHeight(true);
        tablaSolicitudes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualizarResumenYPanelAcciones();
        });

        configurarEstiloTabla(tablaSolicitudes, new int[]{
                SwingConstants.CENTER,
                SwingConstants.LEFT,
                SwingConstants.LEFT,
                SwingConstants.CENTER,
                SwingConstants.CENTER,
                SwingConstants.CENTER
        });

        tablaSolicitudes.getColumnModel().getColumn(0).setPreferredWidth(72);
        tablaSolicitudes.getColumnModel().getColumn(1).setPreferredWidth(155);
        tablaSolicitudes.getColumnModel().getColumn(2).setPreferredWidth(210);
        tablaSolicitudes.getColumnModel().getColumn(3).setPreferredWidth(100);
        tablaSolicitudes.getColumnModel().getColumn(4).setPreferredWidth(115);
        tablaSolicitudes.getColumnModel().getColumn(5).setPreferredWidth(250);
        tablaSolicitudes.getColumnModel().getColumn(4).setCellRenderer(new RenderizadorEstado());
        tablaSolicitudes.getColumnModel().getColumn(5).setCellRenderer(new RenderizadorStepTracker());

        JScrollPane scroll = new JScrollPane(tablaSolicitudes);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1));
        scroll.getViewport().setBackground(COLOR_TARJETA);
        contenedor.add(scroll, BorderLayout.CENTER);
        return contenedor;
    }

    private JPanel crearPanelOperativoVisita() {
        TarjetaRedondeada panel = new TarjetaRedondeada(12);
        panel.setLayout(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));
        panel.setMinimumSize(new Dimension(350, 0));

        JPanel cabecera = new JPanel();
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        cabecera.setOpaque(false);

        JLabel lblEncabezadoPanel = new JLabel("Seguimiento de Visita");
        lblEncabezadoPanel.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblEncabezadoPanel.setForeground(COLOR_TEXTO_OSCURO);
        lblEncabezadoPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel fichaSeleccion = new JPanel();
        fichaSeleccion.setLayout(new BoxLayout(fichaSeleccion, BoxLayout.Y_AXIS));
        fichaSeleccion.setBackground(new Color(0xF8FAFC));
        fichaSeleccion.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1),
                new EmptyBorder(12, 14, 12, 14)
        ));
        fichaSeleccion.setAlignmentX(Component.LEFT_ALIGNMENT);
        fichaSeleccion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        lblVisitaSeleccionada = new JLabel("Ninguna visita seleccionada");
        lblVisitaSeleccionada.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblVisitaSeleccionada.setForeground(COLOR_PRIMARIO_AZUL);
        lblVisitaSeleccionada.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblDetalleVisitaSeleccionada = new JLabel("Selecciona una solicitud de la tabla");
        lblDetalleVisitaSeleccionada.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDetalleVisitaSeleccionada.setForeground(new Color(0x334155));
        lblDetalleVisitaSeleccionada.setAlignmentX(Component.LEFT_ALIGNMENT);

        lblEstadoVisitaSeleccionada = new JLabel("Estado: —");
        lblEstadoVisitaSeleccionada.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblEstadoVisitaSeleccionada.setForeground(COLOR_TEXTO_SECUND);
        lblEstadoVisitaSeleccionada.setAlignmentX(Component.LEFT_ALIGNMENT);

        fichaSeleccion.add(lblVisitaSeleccionada);
        fichaSeleccion.add(Box.createVerticalStrut(3));
        fichaSeleccion.add(lblDetalleVisitaSeleccionada);
        fichaSeleccion.add(Box.createVerticalStrut(4));
        fichaSeleccion.add(lblEstadoVisitaSeleccionada);

        cabecera.add(lblEncabezadoPanel);
        cabecera.add(Box.createVerticalStrut(10));
        cabecera.add(fichaSeleccion);

        panel.add(cabecera, BorderLayout.NORTH);

        JPanel listaAcciones = new JPanel();
        listaAcciones.setLayout(new BoxLayout(listaAcciones, BoxLayout.Y_AXIS));
        listaAcciones.setOpaque(false);

        JLabel lblPasosTitulo = new JLabel("ETAPAS DE LA VISITA");
        lblPasosTitulo.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblPasosTitulo.setForeground(COLOR_TEXTO_SECUND);
        lblPasosTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnReprogramarVisita = new JButton("Reprogramar solicitud");
        btnReprogramarVisita.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnReprogramarVisita.setForeground(Color.WHITE);
        btnReprogramarVisita.setBackground(new Color(0xD97706));
        btnReprogramarVisita.setFocusPainted(false);
        btnReprogramarVisita.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReprogramarVisita.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnReprogramarVisita.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnReprogramarVisita.setVisible(false);
        btnReprogramarVisita.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0");
        btnReprogramarVisita.addActionListener(e -> accionReprogramarVisita());

        btnActivarFormulario = crearBotonAccionDocente(1, "Activar formulario de alumnos", "Habilitar inscripción de alumnos");
        btnActivarFormulario.addActionListener(e -> accionActivarFormulario());

        btnHabilitarReporte = crearBotonAccionDocente(2, "Pase de lista y reporte", "Registrar asistencia de grupo");
        btnHabilitarReporte.addActionListener(e -> accionHabilitarReporte());

        btnAdjuntarEvidencias = crearBotonAccionDocente(3, "Adjuntar reporte y acuse PDF", "Subir documentación final");
        btnAdjuntarEvidencias.addActionListener(e -> accionAdjuntarEvidencias());

        btnVerCasosExcepcionales = new JButton("Casos excepcionales");
        btnVerCasosExcepcionales.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnVerCasosExcepcionales.setForeground(COLOR_PRIMARIO_AZUL);
        btnVerCasosExcepcionales.setBackground(new Color(0xEFF6FF));
        btnVerCasosExcepcionales.setFocusPainted(false);
        btnVerCasosExcepcionales.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVerCasosExcepcionales.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnVerCasosExcepcionales.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnVerCasosExcepcionales.setEnabled(false);
        btnVerCasosExcepcionales.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #BFDBFE; borderWidth: 1; hoverBackground: #DBEAFE");
        btnVerCasosExcepcionales.addActionListener(e -> accionVerCasosExcepcionales());

        btnEliminarSolicitud = new JButton("Eliminar solicitud");
        btnEliminarSolicitud.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnEliminarSolicitud.setForeground(new Color(0x991B1B));
        btnEliminarSolicitud.setBackground(new Color(0xFEF2F2));
        btnEliminarSolicitud.setFocusPainted(false);
        btnEliminarSolicitud.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEliminarSolicitud.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEliminarSolicitud.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btnEliminarSolicitud.setEnabled(false);
        btnEliminarSolicitud.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #FECACA; borderWidth: 1; hoverBackground: #FEE2E2");
        btnEliminarSolicitud.addActionListener(e -> accionEliminarSolicitud());

        listaAcciones.add(lblPasosTitulo);
        listaAcciones.add(Box.createVerticalStrut(8));
        listaAcciones.add(btnReprogramarVisita);
        listaAcciones.add(Box.createVerticalStrut(8));
        listaAcciones.add(btnActivarFormulario);
        listaAcciones.add(Box.createVerticalStrut(8));
        listaAcciones.add(btnHabilitarReporte);
        listaAcciones.add(Box.createVerticalStrut(8));
        listaAcciones.add(btnAdjuntarEvidencias);
        listaAcciones.add(Box.createVerticalStrut(10));
        listaAcciones.add(btnVerCasosExcepcionales);
        listaAcciones.add(Box.createVerticalStrut(8));
        listaAcciones.add(btnEliminarSolicitud);
        listaAcciones.add(Box.createVerticalGlue());

        panel.add(listaAcciones, BorderLayout.CENTER);

        JPanel pieNota = new JPanel(new BorderLayout());
        pieNota.setBackground(new Color(0xF8FAFC));
        pieNota.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1),
                new EmptyBorder(9, 12, 9, 12)
        ));
        JLabel lblNota = new JLabel("<html><body style='width:270px; color:#475569; font-size:11px;'>Las solicitudes marcadas en <b>Reprogramacion</b> requieren ajuste de fecha y horario para nueva revisión.</body></html>");
        pieNota.add(lblNota, BorderLayout.CENTER);
        panel.add(pieNota, BorderLayout.SOUTH);

        return panel;
    }

    private JButton crearBotonAccionDocente(int numeroPaso, String titulo, String descripcion) {
        JButton btn = new JButton();
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(14);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 68));
        btn.setPreferredSize(new Dimension(0, 68));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        aplicarEstiloPaso(btn, numeroPaso, titulo, descripcion, EstadoPaso.BLOQUEADO);
        return btn;
    }

    private void aplicarEstiloPaso(JButton btn, int numeroPaso, String titulo, String descripcion, EstadoPaso estado) {
        btn.setIcon(crearIconoPaso(numeroPaso, estado));
        String colorTitulo = switch (estado) {
            case ACTIVO -> "#0F172A";
            case COMPLETADO -> "#065F46";
            case BLOQUEADO -> "#64748B";
        };
        String colorDesc = switch (estado) {
            case ACTIVO -> "#475569";
            case COMPLETADO -> "#047857";
            case BLOQUEADO -> "#94A3B8";
        };
        btn.setText(
                "<html><div style='text-align:left;'>"
                        + "<div style='font-size:12.5px; font-weight:bold; color:" + colorTitulo + ";'>" + titulo + "</div>"
                        + "<div style='font-size:11px; color:" + colorDesc + "; margin-top:2px;'>" + descripcion + "</div>"
                        + "</div></html>"
        );

        switch (estado) {
            case ACTIVO -> {
                btn.setBackground(Color.WHITE);
                btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderColor: #1B396A; borderWidth: 1; hoverBackground: #EFF6FF; margin: 8,14,8,14");
            }
            case COMPLETADO -> {
                btn.setBackground(new Color(0xF0FDF4));
                btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderColor: #A7F3D0; borderWidth: 1; margin: 8,14,8,14");
            }
            case BLOQUEADO -> {
                btn.setBackground(new Color(0xF8FAFC));
                btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderColor: #E2E8F0; borderWidth: 1; margin: 8,14,8,14");
            }
        }
    }

    private Icon crearIconoPaso(int numero, EstadoPaso estado) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int d = 28;
                if (estado == EstadoPaso.COMPLETADO) {
                    g2.setColor(COLOR_PASO_ACTIVO);
                    g2.fillOval(x, y, d, d);
                    g2.setColor(Color.WHITE);
                    g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(x + 8, y + 14, x + 12, y + 18);
                    g2.drawLine(x + 12, y + 18, x + 20, y + 10);
                } else if (estado == EstadoPaso.ACTIVO) {
                    g2.setColor(COLOR_PRIMARIO_AZUL);
                    g2.fillOval(x, y, d, d);
                    g2.setColor(Color.WHITE);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                    String txt = String.valueOf(numero);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(txt, x + (d - fm.stringWidth(txt)) / 2, y + ((d - fm.getHeight()) / 2) + fm.getAscent());
                } else {
                    g2.setColor(new Color(0xE2E8F0));
                    g2.fillOval(x, y, d, d);
                    g2.setColor(COLOR_TEXTO_SECUND);
                    g2.setFont(new Font("SansSerif", Font.BOLD, 12));
                    String txt = String.valueOf(numero);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(txt, x + (d - fm.stringWidth(txt)) / 2, y + ((d - fm.getHeight()) / 2) + fm.getAscent());
                }
                g2.dispose();
            }
            @Override public int getIconWidth() { return 28; }
            @Override public int getIconHeight() { return 28; }
        };
    }

    public void actualizarTabla() {
        int filaVistaPrevia = tablaSolicitudes.getSelectedRow();
        String folioSeleccionado = null;
        if (filaVistaPrevia != -1) {
            int filaModeloPrevia = tablaSolicitudes.convertRowIndexToModel(filaVistaPrevia);
            folioSeleccionado = String.valueOf(modeloTabla.getValueAt(filaModeloPrevia, 0));
        }

        modeloTabla.setRowCount(0);
        List<Object[]> visitas = visitaService.obtenerVisitasDocente(docente.getIdDocente());
        List<String> foliosReprogramacion = new ArrayList<>();

        for (Object[] fila : visitas) {
            modeloTabla.addRow(fila);
            if ("Reprogramacion".equals(String.valueOf(fila[4]))) {
                foliosReprogramacion.add(fila[0] + " (" + fila[1] + ")");
            }
        }

        if (!foliosReprogramacion.isEmpty()) {
            String lista = String.join(", ", foliosReprogramacion);
            lblTextoBannerReprogramacion.setText("Reprogramación solicitada por Coordinación: " + lista);
            bannerAvisoReprogramacion.setVisible(true);

            if (!alertaInicialMostrada) {
                alertaInicialMostrada = true;
                SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                        this,
                        "Coordinación solicitó reprogramar las siguientes visitas:\n• " + String.join("\n• ", foliosReprogramacion),
                        "Reprogramación requerida",
                        JOptionPane.WARNING_MESSAGE
                ));
            }
        } else {
            bannerAvisoReprogramacion.setVisible(false);
        }

        if (folioSeleccionado != null) {
            for (int i = 0; i < modeloTabla.getRowCount(); i++) {
                if (folioSeleccionado.equals(String.valueOf(modeloTabla.getValueAt(i, 0)))) {
                    int filaVistaNueva = tablaSolicitudes.convertRowIndexToView(i);
                    if (filaVistaNueva != -1) {
                        tablaSolicitudes.setRowSelectionInterval(filaVistaNueva, filaVistaNueva);
                    }
                    break;
                }
            }
        }
        actualizarResumenYPanelAcciones();
    }

    private void actualizarResumenYPanelAcciones() {
        int total = modeloTabla.getRowCount();
        int aceptadas = 0;
        int reportesPorEntregar = 0;

        for (int i = 0; i < total; i++) {
            String est = String.valueOf(modeloTabla.getValueAt(i, 4));
            if ("Aceptada".equals(est)) {
                aceptadas++;
                reportesPorEntregar++;
            }
        }

        lblStatSolicitudes.setText(String.valueOf(total));
        lblStatAceptadas.setText(String.valueOf(aceptadas));
        lblStatReportes.setText(String.valueOf(reportesPorEntregar));

        int filaVista = tablaSolicitudes.getSelectedRow();
        if (filaVista == -1) {
            lblVisitaSeleccionada.setText("Ninguna visita seleccionada");
            lblDetalleVisitaSeleccionada.setText("Selecciona una solicitud de la tabla");
            lblEstadoVisitaSeleccionada.setText("Estado: —");
            btnReprogramarVisita.setVisible(false);
            btnVerCasosExcepcionales.setEnabled(false);
            btnEliminarSolicitud.setEnabled(false);
            establecerAccionesHabilitadas(false);
            return;
        }

        btnEliminarSolicitud.setEnabled(true);

        int filaModelo = tablaSolicitudes.convertRowIndexToModel(filaVista);
        String folio = String.valueOf(modeloTabla.getValueAt(filaModelo, 0));
        String empresa = String.valueOf(modeloTabla.getValueAt(filaModelo, 1));
        String materia = String.valueOf(modeloTabla.getValueAt(filaModelo, 2));
        String fecha = String.valueOf(modeloTabla.getValueAt(filaModelo, 3));
        String estado = String.valueOf(modeloTabla.getValueAt(filaModelo, 4));

        int idVisita = Integer.parseInt(folio.replace("V-", ""));

        lblVisitaSeleccionada.setText(folio + "  •  " + empresa);
        lblDetalleVisitaSeleccionada.setText(materia + "  •  " + fecha);
        lblEstadoVisitaSeleccionada.setText("Estado: " + estado);

        boolean esReprogramacion = "Reprogramacion".equals(estado);
        btnReprogramarVisita.setVisible(esReprogramacion);

        boolean esAceptada = "Aceptada".equals(estado);
        btnVerCasosExcepcionales.setEnabled(esAceptada || "Concluida".equals(estado));

        if (esAceptada || "Concluida".equals(estado)) {
            boolean[] pasos = visitaService.obtenerEstadoPasosVisita(idVisita);
            boolean esConcluida = "Concluida".equals(estado);

            boolean tieneForm = pasos[0] || esConcluida;
            boolean tieneRep = pasos[1] || esConcluida;
            boolean tieneEvidencias = pasos[2] || esConcluida;

            boolean hab1 = !tieneForm && !esConcluida;
            btnActivarFormulario.setEnabled(hab1);
            aplicarEstiloPaso(
                    btnActivarFormulario,
                    1,
                    tieneForm ? "Formulario activado" : "Activar formulario de alumnos",
                    tieneForm ? "Alumnos habilitados" : "Habilitar inscripción de alumnos",
                    tieneForm ? EstadoPaso.COMPLETADO : (hab1 ? EstadoPaso.ACTIVO : EstadoPaso.BLOQUEADO)
            );

            boolean hab2 = tieneForm && !tieneRep && !esConcluida;
            btnHabilitarReporte.setEnabled(hab2);
            aplicarEstiloPaso(
                    btnHabilitarReporte,
                    2,
                    tieneRep ? "Reporte habilitado" : "Pase de lista y reporte",
                    tieneRep ? "Asistencia registrada" : "Registrar asistencia de grupo",
                    tieneRep ? EstadoPaso.COMPLETADO : (hab2 ? EstadoPaso.ACTIVO : EstadoPaso.BLOQUEADO)
            );

            boolean hab3 = tieneRep && !tieneEvidencias && !esConcluida;
            btnAdjuntarEvidencias.setEnabled(hab3);
            aplicarEstiloPaso(
                    btnAdjuntarEvidencias,
                    3,
                    tieneEvidencias ? "Evidencias adjuntadas" : "Adjuntar reporte y acuse PDF",
                    tieneEvidencias ? "Documentación enviada" : "Subir documentación final",
                    tieneEvidencias ? EstadoPaso.COMPLETADO : (hab3 ? EstadoPaso.ACTIVO : EstadoPaso.BLOQUEADO)
            );

        } else {
            establecerAccionesHabilitadas(false);
        }
    }

    private void establecerAccionesHabilitadas(boolean habilitado) {
        btnActivarFormulario.setEnabled(habilitado);
        btnHabilitarReporte.setEnabled(habilitado);
        btnAdjuntarEvidencias.setEnabled(habilitado);

        EstadoPaso estadoVisual = habilitado ? EstadoPaso.ACTIVO : EstadoPaso.BLOQUEADO;
        aplicarEstiloPaso(btnActivarFormulario, 1, "Activar formulario de alumnos", "Habilitar inscripción de alumnos", estadoVisual);
        aplicarEstiloPaso(btnHabilitarReporte, 2, "Pase de lista y reporte", "Registrar asistencia de grupo", estadoVisual);
        aplicarEstiloPaso(btnAdjuntarEvidencias, 3, "Adjuntar reporte y acuse PDF", "Subir documentación final", estadoVisual);
    }

    private void filtrarTabla() {
        String texto = txtBuscar.getText().trim();
        if (texto.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + texto));
        }
    }

    private void abrirDialogoSolicitarVisita() {
        DialogoNuevaVisita dialogo = new DialogoNuevaVisita(this, docente);
        dialogo.setVisible(true);
    }

    private void accionReprogramarVisita() {
        int idVisita = obtenerIdVisitaSeleccionada();
        if (idVisita == -1) return;

        Object[] datosActuales = visitaService.obtenerDatosVisitaParaReprogramar(idVisita);
        String fechaActual = datosActuales != null && datosActuales[0] != null ? datosActuales[0].toString() : "";
        String horaActual = datosActuales != null && datosActuales[1] != null ? datosActuales[1].toString() : "09:00";
        if (horaActual.length() >= 5) horaActual = horaActual.substring(0, 5);
        String propositoActual = datosActuales != null && datosActuales[2] != null ? datosActuales[2].toString() : "";

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel lblInfo = new JLabel("<html><body style='width:340px;'>Actualiza la fecha y horario de la visita <b>V-" + idVisita + "</b> para su revisión.</body></html>");
        JTextField txtFecha = new JTextField(fechaActual, 15);
        JTextField txtHora = new JTextField(horaActual, 15);
        JTextArea txtProp = new JTextArea(propositoActual, 3, 25);
        txtProp.setLineWrap(true);
        txtProp.setWrapStyleWord(true);

        panel.add(lblInfo);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Nueva fecha (AAAA-MM-DD):"));
        panel.add(txtFecha);
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("Nueva hora (HH:MM, 08:00 - 16:00):"));
        panel.add(txtHora);
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("Observaciones / Motivo:"));
        panel.add(new JScrollPane(txtProp));

        int opt = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Reprogramar Visita V-" + idVisita,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (opt == JOptionPane.OK_OPTION) {
            try {
                Date nuevaFecha = Date.valueOf(txtFecha.getText().trim());
                String hRaw = txtHora.getText().trim();
                if (hRaw.length() == 5) hRaw += ":00";
                Time nuevaHora = Time.valueOf(hRaw);

                String res = visitaService.reprogramarVisita(idVisita, docente.getIdDocente(), nuevaFecha, nuevaHora, txtProp.getText());
                if ("OK".equals(res)) {
                    JOptionPane.showMessageDialog(this, "Solicitud V-" + idVisita + " reprogramada y enviada a Coordinación.", "Solicitud enviada", JOptionPane.INFORMATION_MESSAGE);
                    actualizarTabla();
                } else {
                    JOptionPane.showMessageDialog(this, res, "Validación", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "Formato inválido. Usa AAAA-MM-DD para la fecha y HH:MM para la hora.", "Error de formato", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void accionVerCasosExcepcionales() {
        int idVisita = obtenerIdVisitaSeleccionada();
        if (idVisita == -1) return;

        List<Object[]> casos = visitaService.obtenerCasosExcepcionalesVisita(idVisita);
        if (casos.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay casos excepcionales registrados en la visita V-" + idVisita + ".", "Casos excepcionales", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String[] cols = {"No. Control", "Alumno", "NSS", "Observación / Caso Excepcional"};
        DefaultTableModel mod = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Object[] c : casos) mod.addRow(c);

        JTable tbl = new JTable(mod);
        tbl.setRowHeight(32);
        tbl.getColumnModel().getColumn(0).setPreferredWidth(90);
        tbl.getColumnModel().getColumn(1).setPreferredWidth(180);
        tbl.getColumnModel().getColumn(2).setPreferredWidth(100);
        tbl.getColumnModel().getColumn(3).setPreferredWidth(280);

        JScrollPane sp = new JScrollPane(tbl);
        sp.setPreferredSize(new Dimension(660, 220));
        JOptionPane.showMessageDialog(this, sp, "Casos Excepcionales • V-" + idVisita, JOptionPane.INFORMATION_MESSAGE);
    }

    private void accionActivarFormulario() {
        int idVisita = obtenerIdVisitaSeleccionada();
        if (idVisita == -1) return;

        String resultado = visitaService.activarFormularioVisita(idVisita, docente.getIdDocente());
        if ("OK".equals(resultado)) {
            JOptionPane.showMessageDialog(this, "Formulario activado correctamente.", "Confirmación", JOptionPane.INFORMATION_MESSAGE);
            actualizarTabla();
        } else {
            JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void accionHabilitarReporte() {
        int idVisita = obtenerIdVisitaSeleccionada();
        if (idVisita == -1) return;
        DialogoPaseLista dialogo = new DialogoPaseLista(this, docente, idVisita);
        dialogo.setVisible(true);
    }

    private void accionAdjuntarEvidencias() {
        int idVisita = obtenerIdVisitaSeleccionada();
        if (idVisita == -1) return;
        DialogoAdjuntarEvidencias dialogo = new DialogoAdjuntarEvidencias(this, docente, idVisita);
        dialogo.setVisible(true);
    }

    private void accionEliminarSolicitud() {
        int idVisita = obtenerIdVisitaSeleccionada();
        if (idVisita == -1) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Eliminar permanentemente la solicitud V-" + idVisita + "?",
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            String resultado = visitaService.eliminarVisita(idVisita);
            if ("OK".equals(resultado)) {
                JOptionPane.showMessageDialog(this, "Solicitud V-" + idVisita + " eliminada.", "Solicitud eliminada", JOptionPane.INFORMATION_MESSAGE);
                actualizarTabla();
            } else {
                JOptionPane.showMessageDialog(this, resultado, "No se pudo eliminar", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private int obtenerIdVisitaSeleccionada() {
        int fila = tablaSolicitudes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona una visita de la tabla.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return -1;
        }
        int filaModelo = tablaSolicitudes.convertRowIndexToModel(fila);
        String folio = modeloTabla.getValueAt(filaModelo, 0).toString();
        return Integer.parseInt(folio.replace("V-", ""));
    }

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

    private static class RenderizadorStepTracker extends DefaultTableCellRenderer {
        private static final String[] ETAPAS = {"Solicitud", "Aprobación", "Registro", "Concluida"};
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            String estado = value != null ? value.toString() : "Pendiente";
            JPanel panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    int ancho = getWidth(), alto = getHeight();
                    int yCirculo = alto / 2 - 5, radio = 7;
                    int margen = 30, espacio = Math.max(34, (ancho - margen * 2) / 3);
                    int pasosActivos; Color colorActivo;
                    switch (estado) {
                        case "Aceptada" -> { pasosActivos = 2; colorActivo = COLOR_PASO_PROCESO; }
                        case "En Proceso" -> { pasosActivos = 3; colorActivo = COLOR_PASO_PROCESO; }
                        case "Concluida" -> { pasosActivos = 4; colorActivo = COLOR_PASO_ACTIVO; }
                        case "Rechazada" -> { pasosActivos = 2; colorActivo = COLOR_ROJO_TEXTO; }
                        case "Reprogramacion" -> { pasosActivos = 2; colorActivo = new Color(0xD97706); }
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

package com.itpn.scvi.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.itpn.scvi.modelo.Alumno;
import com.itpn.scvi.servicio.VisitaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class VistaAlumno extends JFrame {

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

    private final Alumno alumno;
    private final VisitaService visitaService;
    private final List<JButton> botonesNav = new ArrayList<>();

    private JLabel lblValorNss;
    private JPanel panelTarjetas;
    private CardLayout cardLayout;
    private JPanel panelContenido;
    private DefaultTableModel modeloReportes;

    public VistaAlumno(Alumno alumno) {
        this.alumno = alumno;
        this.visitaService = new VisitaService();
        configurarVentana();
        inicializarComponentes();
        cargarTarjetasDeVisita();
    }

    private void configurarVentana() {
        setTitle("SCVI - Alumno | ITPN");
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

        panelContenido.add(crearPaginaVisitas(), "VISITAS");
        panelContenido.add(crearPaginaReportes(), "REPORTES");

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

        JButton btnNavVisitas = crearBotonNav("Mis Visitas", true);
        btnNavVisitas.addActionListener(e -> {
            marcarPestanaActiva(btnNavVisitas);
            cardLayout.show(panelContenido, "VISITAS");
            cargarTarjetasDeVisita();
        });

        JButton btnNavReportes = crearBotonNav("Mis Reportes", false);
        btnNavReportes.addActionListener(e -> {
            marcarPestanaActiva(btnNavReportes);
            cardLayout.show(panelContenido, "REPORTES");
            cargarTablaReportes();
        });

        botonesNav.add(btnNavVisitas);
        botonesNav.add(btnNavReportes);
        izquierda.add(btnNavVisitas);
        izquierda.add(btnNavReportes);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 11));
        derecha.setOpaque(false);

        String nombre = alumno != null ? alumno.getNombres() + " " + alumno.getApellidoP() : "Alumno";
        JLabel lblUsuario = new JLabel(nombre.trim() + "  •  Alumno");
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

    private JPanel crearPaginaVisitas() {
        JPanel lienzo = new JPanel(new BorderLayout(0, 18));
        lienzo.setBackground(COLOR_FONDO_LIENZO);
        lienzo.setBorder(new EmptyBorder(22, 28, 24, 28));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel lblTitulo = new JLabel("Visitas Industriales");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblSub = new JLabel("Registro y seguimiento de visitas asignadas");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(COLOR_TEXTO_SECUND);

        header.add(lblTitulo);
        header.add(Box.createVerticalStrut(3));
        header.add(lblSub);
        lienzo.add(header, BorderLayout.NORTH);

        JPanel contenidoCentral = new JPanel(new BorderLayout(20, 0));
        contenidoCentral.setOpaque(false);

        JPanel columnaIzquierda = new JPanel(new BorderLayout());
        columnaIzquierda.setOpaque(false);
        columnaIzquierda.setPreferredSize(new Dimension(310, 0));
        columnaIzquierda.add(crearPanelPerfil(), BorderLayout.NORTH);

        contenidoCentral.add(columnaIzquierda, BorderLayout.WEST);
        contenidoCentral.add(crearPanelTarjetas(), BorderLayout.CENTER);

        lienzo.add(contenidoCentral, BorderLayout.CENTER);
        return lienzo;
    }

    private JPanel crearPaginaReportes() {
        JPanel lienzo = new JPanel(new BorderLayout(0, 18));
        lienzo.setBackground(COLOR_FONDO_LIENZO);
        lienzo.setBorder(new EmptyBorder(22, 28, 24, 28));

        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setOpaque(false);

        JLabel lblTitulo = new JLabel("Historial de Reportes");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblTitulo.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblSub = new JLabel("Visitas concluidas con reporte entregado");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSub.setForeground(COLOR_TEXTO_SECUND);

        header.add(lblTitulo);
        header.add(Box.createVerticalStrut(3));
        header.add(lblSub);
        lienzo.add(header, BorderLayout.NORTH);

        TarjetaRedondeada tarjeta = new TarjetaRedondeada(12);
        tarjeta.setLayout(new BorderLayout(0, 12));
        tarjeta.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel lblTablaTitulo = new JLabel("Reportes Entregados");
        lblTablaTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTablaTitulo.setForeground(COLOR_TEXTO_OSCURO);
        tarjeta.add(lblTablaTitulo, BorderLayout.NORTH);

        String[] columnas = {"Folio", "Empresa", "Fecha de la Visita"};
        modeloReportes = new DefaultTableModel(new Object[0][0], columnas) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable tabla = new JTable(modeloReportes) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(COLOR_TEXTO_SECUND);
                    g2.setFont(new Font("SansSerif", Font.PLAIN, 14));
                    String mensaje = "Sin reportes registrados.";
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(mensaje, (getWidth() - fm.stringWidth(mensaje)) / 2, getHeight() / 2);
                    g2.dispose();
                }
            }
        };
        tabla.setRowHeight(44);
        tabla.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tabla.setShowVerticalLines(false);
        tabla.setShowHorizontalLines(true);
        tabla.setGridColor(new Color(0xEEF2F6));
        tabla.setFillsViewportHeight(true);

        configurarEstiloTabla(tabla, new int[]{
                SwingConstants.CENTER,
                SwingConstants.LEFT,
                SwingConstants.CENTER
        });

        tabla.getColumnModel().getColumn(0).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(380);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(160);

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1));
        scroll.getViewport().setBackground(COLOR_TARJETA);
        tarjeta.add(scroll, BorderLayout.CENTER);
        lienzo.add(tarjeta, BorderLayout.CENTER);
        return lienzo;
    }

    private JPanel crearPanelPerfil() {
        TarjetaRedondeada panel = new TarjetaRedondeada(12);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(22, 22, 22, 22));

        JLabel lblTituloPerfil = new JLabel("DATOS DEL ALUMNO");
        lblTituloPerfil.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTituloPerfil.setForeground(COLOR_TEXTO_SECUND);
        lblTituloPerfil.setAlignmentX(Component.LEFT_ALIGNMENT);

        String apellidoM = (alumno != null && alumno.getApellidoM() != null && !alumno.getApellidoM().isBlank())
                ? " " + alumno.getApellidoM().trim() : "";
        String nombreCompleto = alumno != null
                ? (alumno.getNombres() + " " + alumno.getApellidoP() + apellidoM).trim()
                : "Alumno";
        String noControl = alumno != null ? String.valueOf(alumno.getIdAlumno()) : "—";

        JPanel filaIdentidad = new JPanel(new BorderLayout(12, 0));
        filaIdentidad.setOpaque(false);
        filaIdentidad.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaIdentidad.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel lblAvatar = new JLabel(crearIconoAvatar(obtenerIniciales(nombreCompleto), 42));

        JPanel textosNombre = new JPanel();
        textosNombre.setLayout(new BoxLayout(textosNombre, BoxLayout.Y_AXIS));
        textosNombre.setOpaque(false);

        JLabel lblNombre = new JLabel(nombreCompleto);
        lblNombre.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblNombre.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblCuenta = new JLabel("No. Control: " + noControl);
        lblCuenta.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblCuenta.setForeground(COLOR_TEXTO_SECUND);

        textosNombre.add(lblNombre);
        textosNombre.add(Box.createVerticalStrut(2));
        textosNombre.add(lblCuenta);

        filaIdentidad.add(lblAvatar, BorderLayout.WEST);
        filaIdentidad.add(textosNombre, BorderLayout.CENTER);

        JSeparator sep = new JSeparator();
        sep.setForeground(COLOR_BORDE_SUAVE);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        String carrera = (alumno != null && alumno.getCarrera() != null && !alumno.getCarrera().isBlank())
                ? alumno.getCarrera() : "—";
        String grupo = (alumno != null && alumno.getGrupo() != null && !alumno.getGrupo().isBlank())
                ? alumno.getGrupo() : "—";
        String semestre = alumno != null ? alumno.getSemestre() + "° Semestre" : "—";
        String nssTexto = (alumno != null && alumno.getNss() != null && !alumno.getNss().isBlank())
                ? alumno.getNss() : "Sin registrar";

        lblValorNss = new JLabel(nssTexto);
        lblValorNss.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblValorNss.setForeground(COLOR_PRIMARIO_AZUL);

        panel.add(lblTituloPerfil);
        panel.add(Box.createVerticalStrut(14));
        panel.add(filaIdentidad);
        panel.add(Box.createVerticalStrut(16));
        panel.add(sep);
        panel.add(Box.createVerticalStrut(16));

        panel.add(crearBloqueCampo("Carrera", carrera));
        panel.add(Box.createVerticalStrut(12));
        panel.add(crearBloqueCampo("Semestre", semestre));
        panel.add(Box.createVerticalStrut(12));
        panel.add(crearBloqueCampo("Grupo", grupo));
        panel.add(Box.createVerticalStrut(12));
        panel.add(crearBloqueCampoDinamico("Número de Seguro Social (NSS)", lblValorNss));
        panel.add(Box.createVerticalStrut(18));

        JPanel cardPoliticas = new JPanel();
        cardPoliticas.setLayout(new BoxLayout(cardPoliticas, BoxLayout.Y_AXIS));
        cardPoliticas.setBackground(new Color(0xF8FAFC));
        cardPoliticas.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1),
                new EmptyBorder(12, 12, 12, 12)
        ));
        cardPoliticas.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPolTit = new JLabel("CASOS EXCEPCIONALES");
        lblPolTit.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblPolTit.setForeground(COLOR_ACENTO_GUINDA);
        lblPolTit.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPolDesc = new JLabel("<html><body style='width:230px; color:#475569; font-size:11px;'>En caso de condición médica, alergia o permiso especial de Coordinación, indícalo al registrarte en la visita.</body></html>");
        lblPolDesc.setAlignmentX(Component.LEFT_ALIGNMENT);

        cardPoliticas.add(lblPolTit);
        cardPoliticas.add(Box.createVerticalStrut(4));
        cardPoliticas.add(lblPolDesc);
        panel.add(cardPoliticas);

        return panel;
    }

    private JPanel crearBloqueCampo(String etiqueta, String valor) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblEtq = new JLabel(etiqueta);
        lblEtq.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblEtq.setForeground(COLOR_TEXTO_SECUND);

        JLabel lblVal = new JLabel(valor);
        lblVal.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblVal.setForeground(COLOR_TEXTO_OSCURO);

        p.add(lblEtq);
        p.add(Box.createVerticalStrut(2));
        p.add(lblVal);
        return p;
    }

    private JPanel crearBloqueCampoDinamico(String etiqueta, JLabel lblValor) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblEtq = new JLabel(etiqueta);
        lblEtq.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblEtq.setForeground(COLOR_TEXTO_SECUND);

        p.add(lblEtq);
        p.add(Box.createVerticalStrut(2));
        p.add(lblValor);
        return p;
    }

    private JPanel crearPanelTarjetas() {
        TarjetaRedondeada contenedor = new TarjetaRedondeada(12);
        contenedor.setLayout(new BorderLayout(0, 14));
        contenedor.setBorder(new EmptyBorder(20, 22, 20, 22));

        JPanel cabecera = new JPanel();
        cabecera.setLayout(new BoxLayout(cabecera, BoxLayout.Y_AXIS));
        cabecera.setOpaque(false);

        JLabel lblTitulo = new JLabel("Visitas Asignadas");
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblTitulo.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblSub = new JLabel("Inscripción y entrega de reportes por visita");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSub.setForeground(COLOR_TEXTO_SECUND);

        cabecera.add(lblTitulo);
        cabecera.add(Box.createVerticalStrut(2));
        cabecera.add(lblSub);
        contenedor.add(cabecera, BorderLayout.NORTH);

        panelTarjetas = new JPanel();
        panelTarjetas.setLayout(new BoxLayout(panelTarjetas, BoxLayout.Y_AXIS));
        panelTarjetas.setOpaque(false);

        JScrollPane scroll = new JScrollPane(panelTarjetas);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        contenedor.add(scroll, BorderLayout.CENTER);
        return contenedor;
    }

    public void cargarTarjetasDeVisita() {
        panelTarjetas.removeAll();
        List<Object[]> datosBD = visitaService.obtenerVisitasAlumno(alumno.getIdAlumno());

        if (datosBD.isEmpty()) {
            JPanel panelVacio = new JPanel();
            panelVacio.setLayout(new BoxLayout(panelVacio, BoxLayout.Y_AXIS));
            panelVacio.setBackground(new Color(0xF8FAFC));
            panelVacio.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1),
                    new EmptyBorder(36, 28, 36, 28)
            ));
            panelVacio.setAlignmentX(Component.CENTER_ALIGNMENT);
            panelVacio.setMaximumSize(new Dimension(520, 180));

            JLabel lblIcono = new JLabel(crearIconoCarpetaVacia(36));
            lblIcono.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblVacioTitulo = new JLabel("Sin visitas asignadas");
            lblVacioTitulo.setFont(new Font("SansSerif", Font.BOLD, 14));
            lblVacioTitulo.setForeground(COLOR_TEXTO_OSCURO);
            lblVacioTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblVacioDesc = new JLabel("<html><div style='text-align:center; width:380px;'>Las visitas habilitadas para tu grupo aparecerán aquí.</div></html>");
            lblVacioDesc.setFont(new Font("SansSerif", Font.PLAIN, 12));
            lblVacioDesc.setForeground(COLOR_TEXTO_SECUND);
            lblVacioDesc.setAlignmentX(Component.CENTER_ALIGNMENT);

            panelVacio.add(lblIcono);
            panelVacio.add(Box.createVerticalStrut(12));
            panelVacio.add(lblVacioTitulo);
            panelVacio.add(Box.createVerticalStrut(6));
            panelVacio.add(lblVacioDesc);

            panelTarjetas.add(Box.createVerticalStrut(48));
            panelTarjetas.add(panelVacio);
        } else {
            for (Object[] fila : datosBD) {
                int idVisita = (int) fila[0];
                String empresa = (String) fila[1];
                String materia = (String) fila[2];
                String fecha = (String) fila[3];
                boolean inscrito = (boolean) fila[4];
                boolean asistio = (boolean) fila[5];
                boolean reporteLleno = (boolean) fila[6];
                String casoExcepcional = fila.length > 8 ? (String) fila[8] : null;

                panelTarjetas.add(crearTarjetaVisita(idVisita, empresa, materia, fecha, inscrito, asistio, reporteLleno, casoExcepcional));
                panelTarjetas.add(Box.createVerticalStrut(12));
            }
        }
        panelTarjetas.revalidate();
        panelTarjetas.repaint();
    }

    private JPanel crearTarjetaVisita(int idVisita, String empresa, String materia, String fecha,
                                      boolean inscrito, boolean asistio, boolean reporteLleno, String casoExcepcional) {
        Color colorAcento = reporteLleno ? new Color(0x10B981) : COLOR_PRIMARIO_AZUL;
        TarjetaVisita tarjeta = new TarjetaVisita(10, colorAcento);
        tarjeta.setLayout(new BorderLayout(16, 0));
        tarjeta.setBorder(new EmptyBorder(16, 22, 16, 20));
        tarjeta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 124));

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setOpaque(false);

        JLabel lblEmpresa = new JLabel(empresa);
        lblEmpresa.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblEmpresa.setForeground(COLOR_TEXTO_OSCURO);

        JLabel lblMateria = new JLabel(materia);
        lblMateria.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblMateria.setForeground(new Color(0x334155));

        JLabel lblMeta = new JLabel("Folio: V-" + idVisita + "   •   Fecha: " + fecha);
        lblMeta.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblMeta.setForeground(COLOR_TEXTO_SECUND);

        infoPanel.add(lblEmpresa);
        infoPanel.add(Box.createVerticalStrut(3));
        infoPanel.add(lblMateria);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(lblMeta);

        JPanel centroPanel = new JPanel();
        centroPanel.setLayout(new BoxLayout(centroPanel, BoxLayout.Y_AXIS));
        centroPanel.setOpaque(false);
        centroPanel.setBorder(new EmptyBorder(2, 0, 0, 0));

        JLabel lblForm = crearBadge(inscrito ? "Registro: Completado" : "Registro: Pendiente",
                inscrito ? COLOR_VERDE_FONDO : COLOR_AMBAR_FONDO,
                inscrito ? COLOR_VERDE_TEXTO : COLOR_AMBAR_TEXTO);
        centroPanel.add(lblForm);
        centroPanel.add(Box.createVerticalStrut(5));

        if (asistio) {
            JLabel lblRep = crearBadge(reporteLleno ? "Reporte: Enviado" : "Reporte: Pendiente",
                    reporteLleno ? COLOR_VERDE_FONDO : COLOR_AMBAR_FONDO,
                    reporteLleno ? COLOR_VERDE_TEXTO : COLOR_AMBAR_TEXTO);
            centroPanel.add(lblRep);
            centroPanel.add(Box.createVerticalStrut(5));
        }

        if (casoExcepcional != null && !casoExcepcional.isBlank()) {
            JLabel lblCaso = crearBadge("Caso excepcional", new Color(0xDBEAFE), new Color(0x1E40AF));
            lblCaso.setToolTipText(casoExcepcional);
            centroPanel.add(lblCaso);
        }

        JPanel derechaPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        derechaPanel.setOpaque(false);

        if (inscrito) {
            JButton btnCaso = new JButton("Caso excepcional");
            btnCaso.setFont(new Font("SansSerif", Font.BOLD, 12));
            btnCaso.setBackground(new Color(0xEFF6FF));
            btnCaso.setForeground(COLOR_PRIMARIO_AZUL);
            btnCaso.setFocusPainted(false);
            btnCaso.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnCaso.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #BFDBFE; borderWidth: 1; margin: 8,12,8,12");
            btnCaso.addActionListener(e -> abrirModalCasoExcepcional(idVisita, casoExcepcional));
            derechaPanel.add(btnCaso);
        }

        JButton btnAccion = new JButton();
        btnAccion.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnAccion.setFocusPainted(false);
        btnAccion.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAccion.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; margin: 8,16,8,16");

        if (!inscrito) {
            btnAccion.setText("Llenar formulario");
            btnAccion.setBackground(COLOR_PRIMARIO_AZUL);
            btnAccion.setForeground(Color.WHITE);
            btnAccion.addActionListener(e -> abrirModalFormulario(idVisita));
        } else if (asistio && !reporteLleno) {
            btnAccion.setText("Llenar reporte");
            btnAccion.setBackground(COLOR_ACENTO_GUINDA);
            btnAccion.setForeground(Color.WHITE);
            btnAccion.addActionListener(e -> {
                DialogoReporteAlumno dialogo = new DialogoReporteAlumno(this, alumno, idVisita);
                dialogo.setVisible(true);
            });
        } else if (reporteLleno) {
            btnAccion.setText("Completado");
            btnAccion.setEnabled(false);
        } else {
            btnAccion.setText("Registrado");
            btnAccion.setEnabled(false);
        }

        derechaPanel.add(btnAccion);

        tarjeta.add(infoPanel, BorderLayout.WEST);
        tarjeta.add(centroPanel, BorderLayout.CENTER);
        tarjeta.add(derechaPanel, BorderLayout.EAST);
        return tarjeta;
    }

    private JLabel crearBadge(String texto, Color fondo, Color colorTexto) {
        JLabel badge = new JLabel(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setForeground(colorTexto);
        badge.setFont(new Font("SansSerif", Font.BOLD, 11));
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));
        return badge;
    }

    private void abrirModalFormulario(int idVisita) {
        String nssActual = (alumno != null && alumno.getNss() != null) ? alumno.getNss() : "";

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField txtNss = new JTextField(nssActual, 18);
        JComboBox<String> cbTipoCaso = new JComboBox<>(new String[]{
                "Ninguno",
                "Condición médica / Alergia",
                "Traslado autorizado por Coordinación",
                "Situación académica especial",
                "Otro"
        });
        JTextField txtDetalleCaso = new JTextField(24);
        txtDetalleCaso.setEnabled(false);

        cbTipoCaso.addActionListener(e -> {
            boolean esNinguno = cbTipoCaso.getSelectedIndex() == 0;
            txtDetalleCaso.setEnabled(!esNinguno);
            if (esNinguno) txtDetalleCaso.setText("");
        });

        panel.add(new JLabel("NSS (11 dígitos):"));
        panel.add(txtNss);
        panel.add(Box.createVerticalStrut(10));
        panel.add(new JLabel("Caso excepcional (opcional):"));
        panel.add(cbTipoCaso);
        panel.add(Box.createVerticalStrut(6));
        panel.add(new JLabel("Observaciones / Detalle:"));
        panel.add(txtDetalleCaso);

        int opcion = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Registro a Visita • V-" + idVisita,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (opcion != JOptionPane.OK_OPTION) return;

        String casoFinal = null;
        if (cbTipoCaso.getSelectedIndex() > 0) {
            String tipo = String.valueOf(cbTipoCaso.getSelectedItem());
            String det = txtDetalleCaso.getText().trim();
            casoFinal = det.isEmpty() ? tipo : tipo + ": " + det;
        }

        String resultado = visitaService.registrarNssAlumno(alumno.getIdAlumno(), idVisita, txtNss.getText().trim(), casoFinal);

        if ("OK".equals(resultado)) {
            alumno.setNss(txtNss.getText().trim());
            lblValorNss.setText(txtNss.getText().trim());
            JOptionPane.showMessageDialog(this, "Registro completado.", "Confirmación", JOptionPane.INFORMATION_MESSAGE);
            cargarTarjetasDeVisita();
        } else {
            JOptionPane.showMessageDialog(this, resultado, "Validación", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirModalCasoExcepcional(int idVisita, String casoActual) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel lblPolitica = new JLabel("<html><body style='width:340px; color:#475569; font-size:11px;'>"
                + "Indica si cuentas con alguna condición médica, alergia o permiso especial de Coordinación "
                + "(deja en blanco para eliminar el registro).</body></html>");

        JTextArea txtCaso = new JTextArea(casoActual != null ? casoActual : "", 3, 26);
        txtCaso.setLineWrap(true);
        txtCaso.setWrapStyleWord(true);

        panel.add(lblPolitica);
        panel.add(Box.createVerticalStrut(8));
        panel.add(new JLabel("Observación:"));
        panel.add(new JScrollPane(txtCaso));

        int opt = JOptionPane.showConfirmDialog(
                this,
                panel,
                "Caso Excepcional • V-" + idVisita,
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (opt == JOptionPane.OK_OPTION) {
            String res = visitaService.actualizarCasoExcepcional(alumno.getIdAlumno(), idVisita, txtCaso.getText());
            if ("OK".equals(res)) {
                JOptionPane.showMessageDialog(this, "Información guardada.", "Confirmación", JOptionPane.INFORMATION_MESSAGE);
                cargarTarjetasDeVisita();
            } else {
                JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cargarTablaReportes() {
        modeloReportes.setRowCount(0);
        for (Object[] fila : visitaService.obtenerHistorialReportesAlumno(alumno.getIdAlumno())) {
            modeloReportes.addRow(fila);
        }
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

    private String obtenerIniciales(String nombre) {
        if (nombre == null || nombre.isBlank()) return "AL";
        String[] partes = nombre.trim().split("\\s+");
        if (partes.length == 1) return partes[0].substring(0, Math.min(2, partes[0].length())).toUpperCase();
        return (partes[0].substring(0, 1) + partes[1].substring(0, 1)).toUpperCase();
    }

    private Icon crearIconoAvatar(String iniciales, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_PRIMARIO_AZUL);
                g2.fillOval(x, y, size, size);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(iniciales, x + (size - fm.stringWidth(iniciales)) / 2, y + ((size - fm.getHeight()) / 2) + fm.getAscent());
                g2.dispose();
            }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
    }

    private Icon crearIconoCarpetaVacia(int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xE2E8F0));
                g2.fillRoundRect(x + 3, y + 6, size - 6, size - 10, 8, 8);
                g2.setColor(new Color(0x94A3B8));
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawRoundRect(x + 3, y + 6, size - 6, size - 10, 8, 8);
                g2.drawLine(x + 10, y + 15, x + size - 10, y + 15);
                g2.drawLine(x + 10, y + 21, x + size - 14, y + 21);
                g2.dispose();
            }
            @Override public int getIconWidth() { return size; }
            @Override public int getIconHeight() { return size; }
        };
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

    private static class TarjetaVisita extends JPanel {
        private final int radio;
        private final Color acento;
        TarjetaVisita(int radio, Color acento) {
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
            g2.fillRect(0, 0, 5, getHeight());
            g2.setClip(clipOld);

            g2.setColor(COLOR_BORDE_SUAVE);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radio, radio);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}

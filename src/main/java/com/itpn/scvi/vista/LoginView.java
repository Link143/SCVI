package com.itpn.scvi.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.itpn.scvi.modelo.Alumno;
import com.itpn.scvi.modelo.Coordinacion;
import com.itpn.scvi.modelo.Docente;
import com.itpn.scvi.modelo.Usuario;
import com.itpn.scvi.servicio.UsuarioService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.net.URL;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;


public class LoginView extends JFrame {

    private static final Color COLOR_BARRA_OSCURA  = new Color(0x0B1220);
    private static final Color COLOR_PANEL_LATERAL = new Color(0x0F172A);
    private static final Color COLOR_ACENTO_GUINDA = new Color(0x881337);
    private static final Color COLOR_PRIMARIO_AZUL = new Color(0x1B396A);
    private static final Color COLOR_FONDO_LIENZO  = new Color(0xF1F5F9);
    private static final Color COLOR_TARJETA       = Color.WHITE;
    private static final Color COLOR_BORDE_SUAVE   = new Color(0xCBD5E1);
    private static final Color COLOR_TEXTO_OSCURO  = new Color(0x0F172A);
    private static final Color COLOR_TEXTO_SECUND  = new Color(0x64748B);

    private static final int ANCHO_TARJETA   = 1180;
    private static final int ALTO_TARJETA    = 640;
    private static final int ANCHO_PANEL_IZQ = 470;
    private static final int MAX_INTENTOS    = 3;

    private JTextField txtUsuario;
    private JPasswordField txtContrasena;
    private JCheckBox chkMostrarPassword;
    private JButton btnIngresar;
    private JLabel lblEstado;
    private int intentosFallidos = 0;
    private final UsuarioService usuarioService;

    public LoginView() {
        this.usuarioService = new UsuarioService();
        configurarVentana();
        inicializarComponentes();
    }

    private void configurarVentana() {
        setTitle("SCVI - Iniciar Sesión | ITPN");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(COLOR_FONDO_LIENZO);
        setLayout(new BorderLayout());
    }

    private void inicializarComponentes() {
        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(COLOR_BARRA_OSCURA);
        barraSuperior.setPreferredSize(new Dimension(0, 54));

        JPanel contenidoBarra = new JPanel(new BorderLayout());
        contenidoBarra.setOpaque(false);
        contenidoBarra.setBorder(new EmptyBorder(0, 28, 0, 28));

        JLabel lblMarca = new JLabel("SCVI  •  ITPN");
        lblMarca.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblMarca.setForeground(Color.WHITE);
        lblMarca.setIcon(crearIconoInstitucional(18));
        lblMarca.setIconTextGap(10);

        JLabel lblSistema = new JLabel("Instituto Tecnológico de Piedras Negras");
        lblSistema.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSistema.setForeground(new Color(0x94A3B8));

        contenidoBarra.add(lblMarca, BorderLayout.WEST);
        contenidoBarra.add(lblSistema, BorderLayout.EAST);

        JPanel lineaGuinda = new JPanel();
        lineaGuinda.setBackground(COLOR_ACENTO_GUINDA);
        lineaGuinda.setPreferredSize(new Dimension(0, 3));

        barraSuperior.add(contenidoBarra, BorderLayout.CENTER);
        barraSuperior.add(lineaGuinda, BorderLayout.SOUTH);
        add(barraSuperior, BorderLayout.NORTH);

        JPanel lienzoCentral = new JPanel(new GridBagLayout());
        lienzoCentral.setBackground(COLOR_FONDO_LIENZO);

        ContenedorLogin tarjetaPrincipal = new ContenedorLogin();
        tarjetaPrincipal.setPreferredSize(new Dimension(ANCHO_TARJETA, ALTO_TARJETA));
        tarjetaPrincipal.setLayout(new BorderLayout());

        tarjetaPrincipal.add(crearPanelIdentidad(), BorderLayout.WEST);
        tarjetaPrincipal.add(crearPanelFormulario(), BorderLayout.CENTER);

        lienzoCentral.add(tarjetaPrincipal);
        add(lienzoCentral, BorderLayout.CENTER);

        if (getRootPane() != null) {
            getRootPane().setDefaultButton(btnIngresar);
        }
    }

    private JPanel crearPanelIdentidad() {
        JPanel panelIzq = new JPanel(new BorderLayout());
        panelIzq.setPreferredSize(new Dimension(ANCHO_PANEL_IZQ, 0));
        panelIzq.setOpaque(false);

        JPanel franjaGuinda = new JPanel();
        franjaGuinda.setBackground(COLOR_ACENTO_GUINDA);
        franjaGuinda.setPreferredSize(new Dimension(6, 0));
        panelIzq.add(franjaGuinda, BorderLayout.WEST);

        JPanel cuerpo = new JPanel();
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(new EmptyBorder(52, 46, 46, 46));

        JLabel lblLogo = new JLabel(cargarLogoITPN(82, 82));
        lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);


        JLabel lblTecNM = new JLabel("TECNOLÓGICO NACIONAL DE MÉXICO");
        lblTecNM.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblTecNM.setForeground(new Color(0x94A3B8));
        lblTecNM.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPlantel = new JLabel("Instituto Tecnológico de Piedras Negras");
        lblPlantel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lblPlantel.setForeground(new Color(0xE2E8F0));
        lblPlantel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x1E293B));
        sep.setBackground(new Color(0x1E293B));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSiglas = new JLabel("SCVI");
        lblSiglas.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblSiglas.setForeground(new Color(0xF87171));
        lblSiglas.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTituloApp = new JLabel("<html><body style='width:310px;'>Sistema de Control de<br>Visitas Industriales</body></html>");
        lblTituloApp.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblTituloApp.setForeground(Color.WHITE);
        lblTituloApp.setAlignmentX(Component.LEFT_ALIGNMENT);

        cuerpo.add(lblLogo);
        cuerpo.add(Box.createVerticalStrut(28));
        cuerpo.add(lblTecNM);
        cuerpo.add(Box.createVerticalStrut(6));
        cuerpo.add(lblPlantel);
        cuerpo.add(Box.createVerticalStrut(28));
        cuerpo.add(sep);
        cuerpo.add(Box.createVerticalStrut(28));
        cuerpo.add(lblSiglas);
        cuerpo.add(Box.createVerticalStrut(6));
        cuerpo.add(lblTituloApp);
        cuerpo.add(Box.createVerticalGlue());

        JLabel lblDepto = new JLabel("<html><body style='width:340px;'>Departamento de Gestión Tecnológica y Vinculación<br><span style='color:#64748B;'>Piedras Negras, Coahuila</span></body></html>");
        lblDepto.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblDepto.setForeground(new Color(0x94A3B8));
        lblDepto.setAlignmentX(Component.LEFT_ALIGNMENT);
        cuerpo.add(lblDepto);

        panelIzq.add(cuerpo, BorderLayout.CENTER);
        return panelIzq;
    }

    private JPanel crearPanelFormulario() {
        JPanel tarjetaLogin = new JPanel(new GridBagLayout());
        tarjetaLogin.setOpaque(false);
        tarjetaLogin.setBorder(new EmptyBorder(54, 72, 54, 72));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        JLabel lblBienvenida = new JLabel("Iniciar sesión");
        lblBienvenida.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblBienvenida.setForeground(COLOR_TEXTO_OSCURO);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 6, 0);
        tarjetaLogin.add(lblBienvenida, gbc);

        JLabel lblSubtitulo = new JLabel("Acceso al portal institucional");
        lblSubtitulo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        lblSubtitulo.setForeground(COLOR_TEXTO_SECUND);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 34, 0);
        tarjetaLogin.add(lblSubtitulo, gbc);

        JLabel lblUsuario = new JLabel("ID de Usuario");
        lblUsuario.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblUsuario.setForeground(new Color(0x334155));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 8, 0);
        tarjetaLogin.add(lblUsuario, gbc);

        txtUsuario = new JTextField();
        txtUsuario.setPreferredSize(new Dimension(0, 46));
        txtUsuario.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtUsuario.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Clave de usuario");
        txtUsuario.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");
        txtUsuario.addActionListener(e -> txtContrasena.requestFocusInWindow());
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 22, 0);
        tarjetaLogin.add(txtUsuario, gbc);

        JLabel lblContrasena = new JLabel("Contraseña");
        lblContrasena.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblContrasena.setForeground(new Color(0x334155));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 8, 0);
        tarjetaLogin.add(lblContrasena, gbc);

        txtContrasena = new JPasswordField();
        txtContrasena.setPreferredSize(new Dimension(0, 46));
        txtContrasena.setFont(new Font("SansSerif", Font.PLAIN, 14));
        txtContrasena.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "••••••••");
        txtContrasena.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 12, 0);
        tarjetaLogin.add(txtContrasena, gbc);

        chkMostrarPassword = new JCheckBox("Mostrar contraseña");
        chkMostrarPassword.setOpaque(false);
        chkMostrarPassword.setFont(new Font("SansSerif", Font.PLAIN, 13));
        chkMostrarPassword.setForeground(COLOR_TEXTO_SECUND);
        chkMostrarPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkMostrarPassword.addActionListener(e ->
                txtContrasena.setEchoChar(chkMostrarPassword.isSelected() ? (char) 0 : '•')
        );
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 10, 0);
        tarjetaLogin.add(chkMostrarPassword, gbc);

        lblEstado = new JLabel(" ");
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblEstado.setForeground(COLOR_ACENTO_GUINDA);
        lblEstado.setPreferredSize(new Dimension(0, 22));
        gbc.gridy = 7;
        gbc.insets = new Insets(4, 0, 14, 0);
        tarjetaLogin.add(lblEstado, gbc);

        btnIngresar = new JButton("Ingresar");
        btnIngresar.setPreferredSize(new Dimension(0, 48));
        btnIngresar.setBackground(COLOR_PRIMARIO_AZUL);
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFont(new Font("SansSerif", Font.BOLD, 14));
        btnIngresar.setFocusPainted(false);
        btnIngresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnIngresar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; hoverBackground: #152C52");
        btnIngresar.addActionListener(this::realizarLogin);
        gbc.gridy = 8;
        gbc.insets = new Insets(4, 0, 0, 0);
        tarjetaLogin.add(btnIngresar, gbc);

        return tarjetaLogin;
    }

    private Icon obtenerLogoITPN(int size) {
        URL recursoLogo = LoginView.class.getResource("/logo_itpn.png");
        if (recursoLogo != null) {
            Image img = new ImageIcon(recursoLogo).getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
            return new ImageIcon(img);
        }
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(new Color(0x1E293B));
                g2.fillRoundRect(x, y, size, size, 18, 18);

                g2.setColor(new Color(0x334155));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(x, y, size - 1, size - 1, 18, 18);

                // Escudo institucional estilizado
                int cx = x + size / 2;
                int top = y + 14;
                int w = size - 32;
                int h = size - 28;
                Polygon escudo = new Polygon(
                        new int[]{cx - w / 2, cx + w / 2, cx + w / 2, cx, cx - w / 2},
                        new int[]{top, top, top + (int) (h * 0.65), top + h, top + (int) (h * 0.65)},
                        5
                );
                g2.setColor(COLOR_PRIMARIO_AZUL);
                g2.fillPolygon(escudo);
                g2.setColor(new Color(0x94A3B8));
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawPolygon(escudo);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("SansSerif", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                String siglas = "ITPN";
                g2.drawString(siglas, cx - fm.stringWidth(siglas) / 2, top + (int) (h * 0.48));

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

    private static class ContenedorLogin extends JPanel {
        ContenedorLogin() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(COLOR_TARJETA);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

            Shape clipAnterior = g2.getClip();
            g2.clip(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 16, 16));
            g2.setColor(COLOR_PANEL_LATERAL);
            g2.fillRect(0, 0, ANCHO_PANEL_IZQ, getHeight());
            g2.setClip(clipAnterior);

            g2.setColor(COLOR_BORDE_SUAVE);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void realizarLogin(ActionEvent e) {
        String idTexto = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());

        if (idTexto.isEmpty() || contrasena.isEmpty()) {
            lblEstado.setText("Ingresa tu usuario y contraseña.");
            return;
        }

        int idUsuario;
        try {
            idUsuario = Integer.parseInt(idTexto);
        } catch (NumberFormatException ex) {
            lblEstado.setText("El ID de usuario debe ser numérico.");
            return;
        }

        btnIngresar.setEnabled(false);
        btnIngresar.setText("Verificando...");

        new Thread(() -> {
            try {
                Usuario usuario = usuarioService.autenticar(idUsuario, contrasena);

                SwingUtilities.invokeLater(() -> {
                    if (usuario != null) {
                        LoginView.this.dispose();
                        if (usuario instanceof Coordinacion) {
                            new VistaCoordinador((Coordinacion) usuario).setVisible(true);
                        } else if (usuario instanceof Docente) {
                            new VistaDocente((Docente) usuario).setVisible(true);
                        } else if (usuario instanceof Alumno) {
                            new VistaAlumno((Alumno) usuario).setVisible(true);
                        }
                    } else {
                        intentosFallidos++;
                        int restantes = MAX_INTENTOS - intentosFallidos;
                        if (restantes <= 0) {
                            lblEstado.setText("Acceso bloqueado por múltiples intentos.");
                            btnIngresar.setText("Bloqueado");
                        } else {
                            btnIngresar.setEnabled(true);
                            btnIngresar.setText("Ingresar");
                            lblEstado.setText("Credenciales incorrectas. Intentos restantes: " + restantes);
                        }
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    btnIngresar.setEnabled(true);
                    btnIngresar.setText("Ingresar");
                    lblEstado.setText("No se pudo conectar con el servidor.");
                    JOptionPane.showMessageDialog(LoginView.this, "No se pudo establecer conexión con la base de datos.", "Error de conexión", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }

    private Icon cargarLogoITPN(int maxAncho, int maxAlto) {
        try (var stream = getClass().getResourceAsStream("/img/logo_itpn.png")) {
            if (stream != null) {
                BufferedImage original = ImageIO.read(stream);
                if (original != null) {
                    double escala = Math.min(
                            (double) maxAncho / original.getWidth(),
                            (double) maxAlto / original.getHeight()
                    );
                    int anchoFinal = Math.max(1, (int) Math.round(original.getWidth() * escala));
                    int altoFinal = Math.max(1, (int) Math.round(original.getHeight() * escala));

                    BufferedImage escalada = new BufferedImage(anchoFinal, altoFinal, BufferedImage.TYPE_INT_ARGB);
                    Graphics2D g2 = escalada.createGraphics();
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.drawImage(original, 0, 0, anchoFinal, altoFinal, null);
                    g2.dispose();

                    return new ImageIcon(escalada);
                }
            }
        } catch (Exception ignored) {
        }
        return new ImageIcon(new BufferedImage(maxAncho, maxAlto, BufferedImage.TYPE_INT_ARGB));
    }


}

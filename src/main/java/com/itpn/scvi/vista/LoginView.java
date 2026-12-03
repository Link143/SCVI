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

public class LoginView extends JFrame {

    private static final Color COLOR_BARRA_OSCURA = new Color(0x0B1220);
    private static final Color COLOR_PANEL_LATERAL = new Color(0x0F172A);
    private static final Color COLOR_ACENTO_GUINDA  = new Color(0x881337);
    private static final Color COLOR_PRIMARIO_AZUL  = new Color(0x1B396A);
    private static final Color COLOR_FONDO_LIENZO   = new Color(0xF1F5F9);
    private static final Color COLOR_TARJETA        = Color.WHITE;
    private static final Color COLOR_BORDE_SUAVE    = new Color(0xCBD5E1);
    private static final Color COLOR_TEXTO_OSCURO   = new Color(0x0F172A);
    private static final Color COLOR_TEXTO_SECUND   = new Color(0x64748B);

    private static final int MAX_INTENTOS = 3;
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
        // Barra superior institucional compacta con acento guinda
        JPanel barraSuperior = new JPanel(new BorderLayout());
        barraSuperior.setBackground(COLOR_BARRA_OSCURA);
        barraSuperior.setPreferredSize(new Dimension(0, 52));

        JPanel contenidoBarra = new JPanel(new BorderLayout());
        contenidoBarra.setOpaque(false);
        contenidoBarra.setBorder(new EmptyBorder(0, 26, 0, 26));

        JLabel lblMarca = new JLabel("SCVI  •  ITPN");
        lblMarca.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblMarca.setForeground(Color.WHITE);
        lblMarca.setIcon(crearIconoInstitucional(18));
        lblMarca.setIconTextGap(10);

        JLabel lblSistema = new JLabel("Sistema de Control de Visitas Industriales");
        lblSistema.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSistema.setForeground(new Color(0x94A3B8));

        contenidoBarra.add(lblMarca, BorderLayout.WEST);
        contenidoBarra.add(lblSistema, BorderLayout.EAST);

        JPanel lineaGuinda = new JPanel();
        lineaGuinda.setBackground(COLOR_ACENTO_GUINDA);
        lineaGuinda.setPreferredSize(new Dimension(0, 3));

        barraSuperior.add(contenidoBarra, BorderLayout.CENTER);
        barraSuperior.add(lineaGuinda, BorderLayout.SOUTH);
        add(barraSuperior, BorderLayout.NORTH);

        // Lienzo central
        JPanel lienzoCentral = new JPanel(new GridBagLayout());
        lienzoCentral.setBackground(COLOR_FONDO_LIENZO);

        // Contenedor principal dividido (Identidad izquierda + Formulario derecha)
        ContenedorLogin tarjetaPrincipal = new ContenedorLogin();
        tarjetaPrincipal.setPreferredSize(new Dimension(880, 470));
        tarjetaPrincipal.setLayout(new BorderLayout());

        tarjetaPrincipal.add(crearPanelIdentidad(), BorderLayout.WEST);
        tarjetaPrincipal.add(crearPanelFormulario(), BorderLayout.CENTER);

        lienzoCentral.add(tarjetaPrincipal);
        add(lienzoCentral, BorderLayout.CENTER);

        // Permitir enviar formulario con Enter
        if (getRootPane() != null) {
            getRootPane().setDefaultButton(btnIngresar);
        }
    }

    private JPanel crearPanelIdentidad() {
        JPanel panelIzq = new JPanel(new BorderLayout());
        panelIzq.setPreferredSize(new Dimension(370, 0));
        panelIzq.setOpaque(false);

        // Franja vertical guinda en el borde izquierdo
        JPanel franjaGuinda = new JPanel();
        franjaGuinda.setBackground(COLOR_ACENTO_GUINDA);
        franjaGuinda.setPreferredSize(new Dimension(5, 0));
        panelIzq.add(franjaGuinda, BorderLayout.WEST);

        JPanel cuerpo = new JPanel();
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(new EmptyBorder(38, 34, 34, 34));

        JLabel lblTecNM = new JLabel("TECNOLÓGICO NACIONAL DE MÉXICO");
        lblTecNM.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTecNM.setForeground(new Color(0x94A3B8));
        lblTecNM.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPlantel = new JLabel("Instituto Tecnológico de Piedras Negras");
        lblPlantel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblPlantel.setForeground(new Color(0xE2E8F0));
        lblPlantel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTituloApp = new JLabel("<html><body style='width:225px;'>Control de<br>Visitas Industriales</body></html>");
        lblTituloApp.setFont(new Font("SansSerif", Font.BOLD, 23));
        lblTituloApp.setForeground(Color.WHITE);
        lblTituloApp.setAlignmentX(Component.LEFT_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x1E293B));
        sep.setBackground(new Color(0x1E293B));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblRolesTitulo = new JLabel("PERFILES DE ACCESO");
        lblRolesTitulo.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblRolesTitulo.setForeground(new Color(0x64748B));
        lblRolesTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        cuerpo.add(lblTecNM);
        cuerpo.add(Box.createVerticalStrut(4));
        cuerpo.add(lblPlantel);
        cuerpo.add(Box.createVerticalStrut(24));
        cuerpo.add(lblTituloApp);
        cuerpo.add(Box.createVerticalStrut(22));
        cuerpo.add(sep);
        cuerpo.add(Box.createVerticalStrut(20));
        cuerpo.add(lblRolesTitulo);
        cuerpo.add(Box.createVerticalStrut(12));
        cuerpo.add(crearItemPerfil("Coordinación Académica", "Evaluación de solicitudes y periodos"));
        cuerpo.add(Box.createVerticalStrut(10));
        cuerpo.add(crearItemPerfil("Personal Docente", "Registro de visitas, listas y evidencias"));
        cuerpo.add(Box.createVerticalStrut(10));
        cuerpo.add(crearItemPerfil("Comunidad Estudiantil", "Inscripción con NSS y reportes de visita"));
        cuerpo.add(Box.createVerticalGlue());

        JLabel lblDepto = new JLabel("<html><body style='width:275px;'>Departamento de Gestión Tecnológica y Vinculación</body></html>");
        lblDepto.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblDepto.setForeground(new Color(0x64748B));
        lblDepto.setAlignmentX(Component.LEFT_ALIGNMENT);
        cuerpo.add(lblDepto);

        panelIzq.add(cuerpo, BorderLayout.CENTER);
        return panelIzq;
    }

    private JPanel crearItemPerfil(String titulo, String desc) {
        JPanel item = new JPanel();
        item.setLayout(new BoxLayout(item, BoxLayout.Y_AXIS));
        item.setOpaque(false);
        item.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblT = new JLabel("•  " + titulo);
        lblT.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblT.setForeground(new Color(0xF1F5F9));
        lblT.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblD = new JLabel("    " + desc);
        lblD.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblD.setForeground(new Color(0x94A3B8));
        lblD.setAlignmentX(Component.LEFT_ALIGNMENT);

        item.add(lblT);
        item.add(Box.createVerticalStrut(1));
        item.add(lblD);
        return item;
    }

    private JPanel crearPanelFormulario() {
        JPanel tarjetaLogin = new JPanel(new GridBagLayout());
        tarjetaLogin.setOpaque(false);
        tarjetaLogin.setBorder(new EmptyBorder(38, 48, 38, 48));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        JLabel lblBienvenida = new JLabel("Iniciar sesión");
        lblBienvenida.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblBienvenida.setForeground(COLOR_TEXTO_OSCURO);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        tarjetaLogin.add(lblBienvenida, gbc);

        JLabel lblInstruccion = new JLabel("Ingresa tu clave de usuario institucional y contraseña");
        lblInstruccion.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblInstruccion.setForeground(COLOR_TEXTO_SECUND);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 24, 0);
        tarjetaLogin.add(lblInstruccion, gbc);

        JLabel lblUsuario = new JLabel("ID de Usuario");
        lblUsuario.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblUsuario.setForeground(new Color(0x334155));
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        tarjetaLogin.add(lblUsuario, gbc);

        txtUsuario = new JTextField();
        txtUsuario.setPreferredSize(new Dimension(0, 40));
        txtUsuario.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtUsuario.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ingresa tu número de usuario");
        txtUsuario.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");
        txtUsuario.addActionListener(e -> txtContrasena.requestFocusInWindow());
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 16, 0);
        tarjetaLogin.add(txtUsuario, gbc);

        JLabel lblContrasena = new JLabel("Contraseña");
        lblContrasena.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblContrasena.setForeground(new Color(0x334155));
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        tarjetaLogin.add(lblContrasena, gbc);

        txtContrasena = new JPasswordField();
        txtContrasena.setPreferredSize(new Dimension(0, 40));
        txtContrasena.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtContrasena.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ingresa tu contraseña");
        txtContrasena.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 8, 0);
        tarjetaLogin.add(txtContrasena, gbc);

        chkMostrarPassword = new JCheckBox("Mostrar contraseña");
        chkMostrarPassword.setOpaque(false);
        chkMostrarPassword.setFont(new Font("SansSerif", Font.PLAIN, 12));
        chkMostrarPassword.setForeground(COLOR_TEXTO_SECUND);
        chkMostrarPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chkMostrarPassword.addActionListener(e ->
                txtContrasena.setEchoChar(chkMostrarPassword.isSelected() ? (char) 0 : '•')
        );
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 8, 0);
        tarjetaLogin.add(chkMostrarPassword, gbc);

        lblEstado = new JLabel(" ");
        lblEstado.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblEstado.setForeground(COLOR_ACENTO_GUINDA);
        lblEstado.setPreferredSize(new Dimension(0, 20));
        gbc.gridy = 7;
        gbc.insets = new Insets(2, 0, 10, 0);
        tarjetaLogin.add(lblEstado, gbc);

        btnIngresar = new JButton("Ingresar al sistema");
        btnIngresar.setPreferredSize(new Dimension(0, 42));
        btnIngresar.setBackground(COLOR_PRIMARIO_AZUL);
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnIngresar.setFocusPainted(false);
        btnIngresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnIngresar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; hoverBackground: #152C52");
        btnIngresar.addActionListener(this::realizarLogin);
        gbc.gridy = 8;
        gbc.insets = new Insets(4, 0, 0, 0);
        tarjetaLogin.add(btnIngresar, gbc);

        return tarjetaLogin;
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

            // Fondo blanco total con esquinas redondeadas
            g2.setColor(COLOR_TARJETA);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);

            // Panel izquierdo oscuro recortado dentro del borde redondeado
            Shape clipAnterior = g2.getClip();
            g2.clip(new java.awt.geom.RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 14, 14));
            g2.setColor(COLOR_PANEL_LATERAL);
            g2.fillRect(0, 0, 370, getHeight());
            g2.setClip(clipAnterior);

            // Borde exterior sutil
            g2.setColor(COLOR_BORDE_SUAVE);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private void realizarLogin(ActionEvent e) {
        String idTexto = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());

        if (idTexto.isEmpty() || contrasena.isEmpty()) {
            lblEstado.setText("Completa todos los campos.");
            return;
        }

        int idUsuario;
        try {
            idUsuario = Integer.parseInt(idTexto);
        } catch (NumberFormatException ex) {
            lblEstado.setText("El ID debe ser un número entero.");
            return;
        }

        btnIngresar.setEnabled(false);
        btnIngresar.setText("Validando...");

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
                            lblEstado.setText("Límite de intentos alcanzado.");
                            btnIngresar.setText("Bloqueado");
                        } else {
                            btnIngresar.setEnabled(true);
                            btnIngresar.setText("Ingresar al sistema");
                            lblEstado.setText("Credenciales incorrectas. Restantes: " + restantes);
                        }
                    }
                });
            } catch (Exception ex) {
                SwingUtilities.invokeLater(() -> {
                    btnIngresar.setEnabled(true);
                    btnIngresar.setText("Ingresar al sistema");
                    lblEstado.setText("Error de conexión.");
                    JOptionPane.showMessageDialog(LoginView.this, "Revisa tu conexión a la BD.", "Error", JOptionPane.ERROR_MESSAGE);
                });
            }
        }).start();
    }
}

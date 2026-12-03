package com.itpn.scvi.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.itpn.scvi.modelo.Docente;
import com.itpn.scvi.servicio.VisitaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DialogoPaseLista extends JDialog {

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

    private Map<Integer, JCheckBox> checkboxesAlumnos;
    private JLabel lblContador;
    private JButton btnGuardar;

    public DialogoPaseLista(VistaDocente padre, Docente docente, int idVisita) {
        super(padre, "Pase de Lista", true);
        this.vistaPadre = padre;
        this.idVisita = idVisita;
        this.visitaService = new VisitaService();
        this.checkboxesAlumnos = new HashMap<>();

        setSize(540, 580);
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

        JLabel lblTitulo = new JLabel("Pase de Lista  •  Visita V-" + idVisita);
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel lblSub = new JLabel("Verifica la asistencia para habilitar el reporte individual a los alumnos");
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

        // Contenedor central
        JPanel panelCentral = new JPanel(new BorderLayout(0, 12));
        panelCentral.setBackground(COLOR_FONDO_LIENZO);
        panelCentral.setBorder(new EmptyBorder(18, 24, 18, 24));

        // Barra superior de conteo y selección rápida
        JPanel barraHerramientas = new JPanel(new BorderLayout(10, 0));
        barraHerramientas.setOpaque(false);

        lblContador = new JLabel("Asistentes marcados: 0 de 0");
        lblContador.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblContador.setForeground(COLOR_TEXTO_OSCURO);

        JPanel accionesRapidas = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        accionesRapidas.setOpaque(false);

        JButton btnTodos = new JButton("Marcar todos");
        btnTodos.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnTodos.setForeground(COLOR_PRIMARIO_AZUL);
        btnTodos.setBackground(Color.WHITE);
        btnTodos.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTodos.putClientProperty(FlatClientProperties.STYLE, "arc: 6; borderColor: #CBD5E1; borderWidth: 1; margin: 4,10,4,10");
        btnTodos.addActionListener(e -> seleccionarTodos(true));

        JButton btnNinguno = new JButton("Desmarcar");
        btnNinguno.setFont(new Font("SansSerif", Font.PLAIN, 11));
        btnNinguno.setForeground(COLOR_TEXTO_SECUND);
        btnNinguno.setBackground(Color.WHITE);
        btnNinguno.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNinguno.putClientProperty(FlatClientProperties.STYLE, "arc: 6; borderColor: #CBD5E1; borderWidth: 1; margin: 4,10,4,10");
        btnNinguno.addActionListener(e -> seleccionarTodos(false));

        accionesRapidas.add(btnTodos);
        accionesRapidas.add(btnNinguno);

        barraHerramientas.add(lblContador, BorderLayout.WEST);
        barraHerramientas.add(accionesRapidas, BorderLayout.EAST);
        panelCentral.add(barraHerramientas, BorderLayout.NORTH);

        // Tarjeta lista de alumnos
        JPanel tarjetaLista = new JPanel(new BorderLayout());
        tarjetaLista.setBackground(COLOR_TARJETA);
        tarjetaLista.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1));

        JPanel panelLista = new JPanel();
        panelLista.setLayout(new BoxLayout(panelLista, BoxLayout.Y_AXIS));
        panelLista.setBackground(COLOR_TARJETA);

        List<Object[]> alumnos = visitaService.obtenerAlumnosInscritos(idVisita);

        if (alumnos.isEmpty()) {
            JPanel vacio = new JPanel(new GridBagLayout());
            vacio.setOpaque(false);
            vacio.setBorder(new EmptyBorder(40, 20, 40, 20));
            JLabel lblVacio = new JLabel("No hay alumnos inscritos registrados en esta visita.");
            lblVacio.setFont(new Font("SansSerif", Font.PLAIN, 13));
            lblVacio.setForeground(COLOR_TEXTO_SECUND);
            vacio.add(lblVacio);
            panelLista.add(vacio);
        } else {
            for (Object[] al : alumnos) {
                int idAlumno = (int) al[0];
                String nombre = (String) al[1];
                boolean yaAsistio = (boolean) al[2];

                JPanel filaAlumno = new JPanel(new BorderLayout(10, 0));
                filaAlumno.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
                filaAlumno.setPreferredSize(new Dimension(0, 48));
                filaAlumno.setBackground(yaAsistio ? new Color(0xEFF6FF) : COLOR_TARJETA);
                filaAlumno.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xEEF2F6)),
                        new EmptyBorder(6, 14, 6, 14)
                ));

                JCheckBox chk = new JCheckBox(nombre);
                chk.setOpaque(false);
                chk.setFont(new Font("SansSerif", Font.BOLD, 13));
                chk.setForeground(COLOR_TEXTO_OSCURO);
                chk.setFocusPainted(false);
                chk.setCursor(new Cursor(Cursor.HAND_CURSOR));
                chk.setSelected(yaAsistio);

                JLabel lblId = new JLabel("ID: " + idAlumno);
                lblId.setFont(new Font("SansSerif", Font.BOLD, 11));
                lblId.setForeground(COLOR_TEXTO_SECUND);

                chk.addItemListener(e -> {
                    filaAlumno.setBackground(chk.isSelected() ? new Color(0xEFF6FF) : COLOR_TARJETA);
                    actualizarContador();
                });

                checkboxesAlumnos.put(idAlumno, chk);
                filaAlumno.add(chk, BorderLayout.CENTER);
                filaAlumno.add(lblId, BorderLayout.EAST);
                panelLista.add(filaAlumno);
            }
        }

        actualizarContador();

        JScrollPane scrollLista = new JScrollPane(panelLista);
        scrollLista.setBorder(null);
        scrollLista.getViewport().setBackground(COLOR_TARJETA);
        scrollLista.getVerticalScrollBar().setUnitIncrement(12);
        tarjetaLista.add(scrollLista, BorderLayout.CENTER);

        panelCentral.add(tarjetaLista, BorderLayout.CENTER);
        add(panelCentral, BorderLayout.CENTER);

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

        btnGuardar = new JButton("Guardar Asistencia");
        btnGuardar.setBackground(COLOR_PRIMARIO_AZUL);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; margin: 7,18,7,18");
        btnGuardar.addActionListener(e -> guardarAsistencia());

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void seleccionarTodos(boolean estado) {
        for (JCheckBox chk : checkboxesAlumnos.values()) {
            chk.setSelected(estado);
        }
        actualizarContador();
    }

    private void actualizarContador() {
        int total = checkboxesAlumnos.size();
        int marcados = 0;
        for (JCheckBox chk : checkboxesAlumnos.values()) {
            if (chk.isSelected()) marcados++;
        }
        lblContador.setText("Asistentes marcados: " + marcados + " de " + total);
    }

    private void guardarAsistencia() {
        boolean exitoTotal = true;
        int contador = 0;

        for (Map.Entry<Integer, JCheckBox> entry : checkboxesAlumnos.entrySet()) {
            int idAlumno = entry.getKey();
            boolean asistio = entry.getValue().isSelected();

            if (visitaService.actualizarAsistencia(idVisita, idAlumno, asistio)) {
                contador++;
            } else {
                exitoTotal = false;
            }
        }

        if (exitoTotal) {
            JOptionPane.showMessageDialog(this, "Asistencia guardada correctamente (" + contador + " alumnos procesados).", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            vistaPadre.actualizarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Ocurrió un error al guardar algunos registros.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}

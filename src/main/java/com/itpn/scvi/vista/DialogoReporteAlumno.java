package com.itpn.scvi.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.itpn.scvi.modelo.Alumno;
import com.itpn.scvi.servicio.VisitaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DialogoReporteAlumno extends JDialog {

    private static final Color COLOR_BARRA_OSCURA = new Color(0x0B1220);
    private static final Color COLOR_PRIMARIO_AZUL  = new Color(0x1B396A);
    private static final Color COLOR_FONDO_LIENZO   = new Color(0xF1F5F9);
    private static final Color COLOR_TEXTO_OSCURO   = new Color(0x0F172A);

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

        setSize(600, 540);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO_LIENZO);

        inicializarComponentes();
    }

    private void inicializarComponentes() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(COLOR_BARRA_OSCURA);
        barra.setPreferredSize(new Dimension(0, 50));
        JLabel lblTitulo = new JLabel("  Reporte Individual - Visita V-" + idVisita);
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));
        barra.add(lblTitulo, BorderLayout.WEST);
        add(barra, BorderLayout.NORTH);

        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBackground(COLOR_FONDO_LIENZO);
        panelForm.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        gbc.gridy = 0; gbc.weighty = 0;
        JLabel lblInfo = new JLabel("<html><body style='width: 480px;'>Al enviar este reporte, el docente podrá cerrar su flujo operativo. Tu reporte servirá como evidencia de cumplimiento del proceso.</body></html>");
        lblInfo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblInfo.setForeground(new Color(0x475569));
        panelForm.add(lblInfo, gbc);

        gbc.gridy = 1; gbc.weighty = 0;
        JLabel lblInc = new JLabel("Incidentes ocurridos durante la visita:");
        lblInc.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblInc.setForeground(COLOR_TEXTO_OSCURO);
        panelForm.add(lblInc, gbc);

        gbc.gridy = 2; gbc.weighty = 0.5;
        txtIncidentes = new JTextArea();
        txtIncidentes.setLineWrap(true);
        txtIncidentes.setWrapStyleWord(true);
        txtIncidentes.setBorder(BorderFactory.createLineBorder(new Color(0xDCE3EC)));
        panelForm.add(new JScrollPane(txtIncidentes), gbc);

        gbc.gridy = 3; gbc.weighty = 0;
        JLabel lblApr = new JLabel("Aprendizajes obtenidos:");
        lblApr.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblApr.setForeground(COLOR_TEXTO_OSCURO);
        panelForm.add(lblApr, gbc);

        gbc.gridy = 4; gbc.weighty = 0.5;
        txtAprendizajes = new JTextArea();
        txtAprendizajes.setLineWrap(true);
        txtAprendizajes.setWrapStyleWord(true);
        txtAprendizajes.setBorder(BorderFactory.createLineBorder(new Color(0xDCE3EC)));
        panelForm.add(new JScrollPane(txtAprendizajes), gbc);

        add(panelForm, BorderLayout.CENTER);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
        panelBotones.setBackground(COLOR_FONDO_LIENZO);

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #CBD5E1; borderWidth: 1; margin: 6,15,6,15");
        btnCancelar.addActionListener(e -> dispose());

        JButton btnGuardar = new JButton("Enviar Reporte");
        btnGuardar.setBackground(COLOR_PRIMARIO_AZUL);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; margin: 6,15,6,15");
        btnGuardar.addActionListener(e -> guardarReporte());

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void guardarReporte() {
        String incidentes = txtIncidentes.getText().trim();
        String aprendizajes = txtAprendizajes.getText().trim();

        // Validamos que escriba algo en ambos campos para que se tome como "llenado"
        if (incidentes.isEmpty() || aprendizajes.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debes llenar ambos campos para enviar tu reporte.", "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // CORRECCIÓN: Enviamos solo 2 parámetros. El texto NO se guarda en la BD (solo la bandera BIT)
        String resultado = visitaService.guardarReporteAlumno(idVisita, alumno.getIdAlumno());

        if ("OK".equals(resultado)) {
            JOptionPane.showMessageDialog(this, "Reporte enviado correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            vistaPadre.cargarTarjetasDeVisita();
        } else {
            JOptionPane.showMessageDialog(this, resultado, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
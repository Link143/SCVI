package com.itpn.scvi.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.itpn.scvi.modelo.Coordinacion;
import com.itpn.scvi.servicio.VisitaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

public class DialogoGestionVisita extends JDialog {

    private static final Color COLOR_BARRA_OSCURA = new Color(0x0B1220);
    private static final Color COLOR_ACENTO_GUINDA  = new Color(0x881337);
    private static final Color COLOR_PRIMARIO_AZUL  = new Color(0x1B396A);
    private static final Color COLOR_FONDO_LIENZO   = new Color(0xF1F5F9);
    private static final Color COLOR_TARJETA        = Color.WHITE;
    private static final Color COLOR_BORDE_SUAVE    = new Color(0xDCE3EC);
    private static final Color COLOR_TEXTO_OSCURO   = new Color(0x0F172A);
    private static final Color COLOR_TEXTO_SECUND   = new Color(0x64748B);
    private static final Color COLOR_VERDE          = new Color(0x059669);
    private static final Color COLOR_ROJO           = new Color(0xDC2626);

    private final int idVisita;
    private final String empresa;
    private final String estadoActual;
    private final Coordinacion coordinador;
    private final VisitaService visitaService;
    private final VistaCoordinador vistaPadre;

    private JComboBox<String> cbEstado;
    private JLabel lblResumenLogistico;
    private JLabel lblEstadoAviso;
    private JButton btnGuardar;

    public DialogoGestionVisita(VistaCoordinador padre, Coordinacion coordinador, int idVisita, String empresa, String estadoActual) {
        super(padre, "Expediente de Visita", true);
        this.vistaPadre = padre;
        this.coordinador = coordinador;
        this.idVisita = idVisita;
        this.empresa = empresa;
        this.estadoActual = estadoActual;
        this.visitaService = new VisitaService();

        setSize(600, 560);
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO_LIENZO);

        inicializarComponentes();
    }

    private void inicializarComponentes() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(COLOR_BARRA_OSCURA);
        barra.setPreferredSize(new Dimension(0, 62));

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);
        textos.setBorder(new EmptyBorder(10, 24, 10, 24));

        JLabel lblTitulo = new JLabel("Expediente de Visita  •  V-" + idVisita);
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel lblSub = new JLabel("Dictamen de solicitud, notificación logística a Transporte y cierre de expediente");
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

        JPanel cuerpo = new JPanel();
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setBackground(COLOR_FONDO_LIENZO);
        cuerpo.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel cardResumen = new JPanel(new BorderLayout(12, 0));
        cardResumen.setBackground(COLOR_TARJETA);
        cardResumen.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1),
                new EmptyBorder(14, 18, 14, 18)
        ));
        cardResumen.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        cardResumen.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel infoEmpresa = new JPanel();
        infoEmpresa.setLayout(new BoxLayout(infoEmpresa, BoxLayout.Y_AXIS));
        infoEmpresa.setOpaque(false);

        JLabel lblEtqEmp = new JLabel("EMPRESA DESTINO");
        lblEtqEmp.setFont(new Font("SansSerif", Font.BOLD, 10));
        lblEtqEmp.setForeground(COLOR_TEXTO_SECUND);

        JLabel lblNomEmp = new JLabel(empresa);
        lblNomEmp.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblNomEmp.setForeground(COLOR_TEXTO_OSCURO);

        infoEmpresa.add(lblEtqEmp);
        infoEmpresa.add(Box.createVerticalStrut(3));
        infoEmpresa.add(lblNomEmp);

        JPanel contBadge = new JPanel(new GridBagLayout());
        contBadge.setOpaque(false);
        contBadge.add(crearPillEstado(estadoActual));

        cardResumen.add(infoEmpresa, BorderLayout.CENTER);
        cardResumen.add(contBadge, BorderLayout.EAST);
        cuerpo.add(cardResumen);
        cuerpo.add(Box.createVerticalStrut(14));

        if ("Rechazada".equals(estadoActual)) {
            JPanel cardRechazada = new JPanel(new BorderLayout(12, 0));
            cardRechazada.setBackground(new Color(0xFEF2F2));
            cardRechazada.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 4, 1, 1, COLOR_ROJO),
                    new EmptyBorder(16, 18, 16, 18)
            ));
            cardRechazada.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblAviso = new JLabel("<html><body style='width: 460px; color:#991B1B;'>"
                    + "<div style='font-size:13px; font-weight:bold; margin-bottom:6px;'>Solicitud rechazada (estado bloqueado)</div>"
                    + "<div style='font-size:12px;'>Por regla de integridad de la base de datos, no se permite modificar el estado de una visita rechazada.<br><br>"
                    + "Si deseas depurar este registro del historial, puedes eliminarlo desde el botón inferior.</div>"
                    + "</body></html>");
            cardRechazada.add(lblAviso, BorderLayout.CENTER);
            cuerpo.add(cardRechazada);

        } else if (!"Aceptada".equals(estadoActual) && !"Concluida".equals(estadoActual)) {
            JPanel cardDecision = new JPanel();
            cardDecision.setLayout(new BoxLayout(cardDecision, BoxLayout.Y_AXIS));
            cardDecision.setBackground(COLOR_TARJETA);
            cardDecision.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1),
                    new EmptyBorder(16, 18, 18, 18)
            ));
            cardDecision.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblSec = new JLabel("DICTAMEN DE COORDINACIÓN");
            lblSec.setFont(new Font("SansSerif", Font.BOLD, 10));
            lblSec.setForeground(COLOR_PRIMARIO_AZUL);
            lblSec.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblNuevoEst = crearLabel("Selecciona la resolución para esta solicitud:");
            lblNuevoEst.setAlignmentX(Component.LEFT_ALIGNMENT);

            cbEstado = new JComboBox<>(new String[]{"Aceptada", "Rechazada", "Reprogramacion"});
            cbEstado.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            cbEstado.setPreferredSize(new Dimension(0, 38));
            cbEstado.setAlignmentX(Component.LEFT_ALIGNMENT);
            cbEstado.putClientProperty(FlatClientProperties.STYLE, "arc: 8");

            Object[] datosLogistica = visitaService.obtenerAvisoTransporte(idVisita);
            String textoDatosLogistica;
            if (datosLogistica != null) {
                String dir = String.valueOf(datosLogistica[1]);
                String fecha = String.valueOf(datosLogistica[2]);
                String hora = String.valueOf(datosLogistica[3]);
                int totalAlumnos = (int) datosLogistica[4];
                String carrera = datosLogistica[5] != null ? String.valueOf(datosLogistica[5]) : "General";
                String grupo = datosLogistica[6] != null ? String.valueOf(datosLogistica[6]) : "—";
                int semestre = datosLogistica[7] != null ? (int) datosLogistica[7] : 0;

                textoDatosLogistica = "<html><body style='width: 450px; color:#1E293B; font-size:11.5px;'>"
                        + "<b>Dirección:</b> " + dir + "<br>"
                        + "<b>Fecha y Hora:</b> " + fecha + " a las " + hora + " hrs<br>"
                        + "<b>Grupo / Alumnos estimados:</b> " + carrera + " (" + grupo + ", " + semestre + "° sem.) — <b>" + totalAlumnos + " alumnos</b>"
                        + "</body></html>";
            } else {
                textoDatosLogistica = "<html><body style='width: 450px; color:#475569; font-size:11.5px;'>"
                        + "Se enviarán dirección de la empresa, hora y cantidad de alumnos al Área de Transporte."
                        + "</body></html>";
            }

            JPanel panelAvisoTransporte = new JPanel();
            panelAvisoTransporte.setLayout(new BoxLayout(panelAvisoTransporte, BoxLayout.Y_AXIS));
            panelAvisoTransporte.setBackground(new Color(0xEFF6FF));
            panelAvisoTransporte.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xBFDBFE), 1),
                    new EmptyBorder(12, 14, 14, 14)
            ));
            panelAvisoTransporte.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblTituloAviso = crearLabel("Notificación Automática al Área de Transporte");
            lblTituloAviso.setForeground(new Color(0x1E3A8A));
            lblTituloAviso.setAlignmentX(Component.LEFT_ALIGNMENT);

            lblResumenLogistico = new JLabel(textoDatosLogistica);
            lblResumenLogistico.setAlignmentX(Component.LEFT_ALIGNMENT);

            lblEstadoAviso = new JLabel("Al aprobar, el sistema emitirá automáticamente este aviso logístico (sin asignar autobuses directamente).");
            lblEstadoAviso.setFont(new Font("SansSerif", Font.PLAIN, 11));
            lblEstadoAviso.setForeground(new Color(0x1E40AF));
            lblEstadoAviso.setAlignmentX(Component.LEFT_ALIGNMENT);

            cbEstado.addActionListener((ActionEvent e) -> {
                String sel = (String) cbEstado.getSelectedItem();
                if ("Aceptada".equals(sel)) {
                    panelAvisoTransporte.setBackground(new Color(0xEFF6FF));
                    lblTituloAviso.setText("Notificación Automática al Área de Transporte");
                    lblTituloAviso.setForeground(new Color(0x1E3A8A));
                    lblEstadoAviso.setText("Al aprobar, el sistema emitirá automáticamente este aviso logístico (sin asignar autobuses directamente).");
                    lblEstadoAviso.setForeground(new Color(0x1E40AF));
                } else if ("Reprogramacion".equals(sel)) {
                    panelAvisoTransporte.setBackground(new Color(0xFFFBEB));
                    lblTituloAviso.setText("Aviso de Reprogramación al Docente");
                    lblTituloAviso.setForeground(new Color(0x92400E));
                    lblEstadoAviso.setText("Se notificará automáticamente al docente para que ajuste fecha/hora y reenvíe la solicitud.");
                    lblEstadoAviso.setForeground(new Color(0xB45309));
                } else {
                    panelAvisoTransporte.setBackground(new Color(0xFEF2F2));
                    lblTituloAviso.setText("Solicitud Rechazada");
                    lblTituloAviso.setForeground(new Color(0x991B1B));
                    lblEstadoAviso.setText("No se emitirá aviso al Área de Transporte y la solicitud quedará cerrada.");
                    lblEstadoAviso.setForeground(new Color(0x991B1B));
                }
            });

            panelAvisoTransporte.add(lblTituloAviso);
            panelAvisoTransporte.add(Box.createVerticalStrut(6));
            panelAvisoTransporte.add(lblResumenLogistico);
            panelAvisoTransporte.add(Box.createVerticalStrut(8));
            panelAvisoTransporte.add(lblEstadoAviso);

            cardDecision.add(lblSec);
            cardDecision.add(Box.createVerticalStrut(8));
            cardDecision.add(lblNuevoEst);
            cardDecision.add(Box.createVerticalStrut(6));
            cardDecision.add(cbEstado);
            cardDecision.add(Box.createVerticalStrut(14));
            cardDecision.add(panelAvisoTransporte);

            cuerpo.add(cardDecision);

        } else if ("Aceptada".equals(estadoActual)) {
            boolean[] pasosDocente = visitaService.obtenerEstadoPasosVisita(idVisita);
            boolean paso1 = pasosDocente != null && pasosDocente.length >= 1 && pasosDocente[0];
            boolean paso2 = pasosDocente != null && pasosDocente.length >= 2 && pasosDocente[1];
            boolean paso3 = pasosDocente != null && pasosDocente.length >= 3 && pasosDocente[2];
            boolean listaParaConcluir = paso1 && paso2 && paso3;

            JPanel cardCurso = new JPanel(new BorderLayout(12, 0));
            cardCurso.setBackground(listaParaConcluir ? new Color(0xF0FDF4) : new Color(0xFFFBEB));
            cardCurso.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 4, 1, 1, listaParaConcluir ? COLOR_VERDE : new Color(0xD97706)),
                    new EmptyBorder(16, 18, 16, 18)
            ));
            cardCurso.setAlignmentX(Component.LEFT_ALIGNMENT);

            String tituloCard = listaParaConcluir
                    ? "Expediente completo y listo para cierre"
                    : "En espera de seguimiento por parte del docente";
            String descCard = listaParaConcluir
                    ? "El docente completó las 3 etapas y adjuntó el acuse firmado. Ya puedes concluir el expediente."
                    : "El botón <b>Concluir Expediente</b> permanecerá bloqueado hasta que el docente termine sus 3 etapas y suba el acuse:";
            String colorTexto = listaParaConcluir ? "#065F46" : "#92400E";

            String listaPasosHtml = "<div style='margin-top:8px; font-size:12px; line-height:1.6;'>"
                    + (paso1 ? "&#10004; <b>Paso 1:</b> Formulario de alumnos activado" : "&#9203; <b>Paso 1:</b> Activar formulario de alumnos <i>(Pendiente)</i>") + "<br>"
                    + (paso2 ? "&#10004; <b>Paso 2:</b> Pase de lista y asistencia registrados" : "&#9203; <b>Paso 2:</b> Pase de lista y reporte <i>(Pendiente)</i>") + "<br>"
                    + (paso3 ? "&#10004; <b>Paso 3:</b> Acuse firmado y Reporte General PDF adjuntados" : "&#9203; <b>Paso 3:</b> Adjuntar reporte y acuse PDF <i>(Pendiente)</i>")
                    + "</div>";

            JLabel lblAviso = new JLabel("<html><body style='width: 460px; color:" + colorTexto + ";'>"
                    + "<div style='font-size:13px; font-weight:bold; margin-bottom:6px;'>" + tituloCard + "</div>"
                    + "<div style='font-size:12px;'>" + descCard + "</div>"
                    + listaPasosHtml
                    + "</body></html>");
            cardCurso.add(lblAviso, BorderLayout.CENTER);
            cuerpo.add(cardCurso);

        } else {
            JPanel cardConcluida = new JPanel(new BorderLayout(12, 0));
            cardConcluida.setBackground(new Color(0xEFF6FF));
            cardConcluida.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(1, 4, 1, 1, COLOR_PRIMARIO_AZUL),
                    new EmptyBorder(16, 18, 16, 18)
            ));
            cardConcluida.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblAviso = new JLabel("<html><body style='width: 460px; color:#1E3A8A;'>"
                    + "<div style='font-size:13px; font-weight:bold; margin-bottom:6px;'>Expediente concluido exitosamente</div>"
                    + "<div style='font-size:12px;'>La visita ha sido cerrada y su Reporte General en PDF se encuentra disponible en la pestaña de Reportes / Evidencias.</div>"
                    + "</body></html>");
            cardConcluida.add(lblAviso, BorderLayout.CENTER);
            cuerpo.add(cardConcluida);
        }

        add(cuerpo, BorderLayout.CENTER);

        JPanel barraInferior = new JPanel(new BorderLayout());
        barraInferior.setBackground(COLOR_TARJETA);
        barraInferior.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, COLOR_BORDE_SUAVE));

        JPanel panelIzq = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        panelIzq.setOpaque(false);

        JButton btnEliminar = new JButton("Eliminar Solicitud");
        btnEliminar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnEliminar.setForeground(new Color(0x991B1B));
        btnEliminar.setBackground(new Color(0xFEF2F2));
        btnEliminar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #FECACA; borderWidth: 1; hoverBackground: #FEE2E2; margin: 7,14,7,14");
        btnEliminar.addActionListener(e -> eliminarVisita());
        panelIzq.add(btnEliminar);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        panelBotones.setOpaque(false);

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCerrar.setForeground(COLOR_TEXTO_OSCURO);
        btnCerrar.setBackground(Color.WHITE);
        btnCerrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #CBD5E1; borderWidth: 1; margin: 7,16,7,16");
        btnCerrar.addActionListener(e -> dispose());
        panelBotones.add(btnCerrar);

        if ("Aceptada".equals(estadoActual)) {
            boolean listaParaConcluir = visitaService.puedeConcluirVisita(idVisita);
            btnGuardar = new JButton("Concluir Expediente");
            btnGuardar.setBackground(listaParaConcluir ? COLOR_VERDE : new Color(0x94A3B8));
            btnGuardar.setForeground(Color.WHITE);
            btnGuardar.setFont(new Font("SansSerif", Font.BOLD, 12));
            btnGuardar.setEnabled(listaParaConcluir);
            btnGuardar.setToolTipText(listaParaConcluir
                    ? "Cerrar definitivamente el expediente de la visita"
                    : "Bloqueado: el docente debe completar sus 3 etapas y subir el acuse PDF");
            btnGuardar.setCursor(new Cursor(listaParaConcluir ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; margin: 7,18,7,18");
            btnGuardar.addActionListener(e -> concluirVisita());
            panelBotones.add(btnGuardar);
        } else if (!"Concluida".equals(estadoActual) && !"Rechazada".equals(estadoActual)) {
            btnGuardar = new JButton("Guardar Evaluación");
            btnGuardar.setBackground(COLOR_PRIMARIO_AZUL);
            btnGuardar.setForeground(Color.WHITE);
            btnGuardar.setFont(new Font("SansSerif", Font.BOLD, 12));
            btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; margin: 7,18,7,18");
            btnGuardar.addActionListener(e -> guardarEvaluacion());
            panelBotones.add(btnGuardar);
        }

        barraInferior.add(panelIzq, BorderLayout.WEST);
        barraInferior.add(panelBotones, BorderLayout.EAST);
        add(barraInferior, BorderLayout.SOUTH);
    }

    private JLabel crearPillEstado(String estado) {
        Color fondo, texto;
        switch (estado) {
            case "Aceptada" -> { fondo = new Color(0xD1FAE5); texto = new Color(0x065F46); }
            case "Concluida" -> { fondo = new Color(0xDBEAFE); texto = new Color(0x1E40AF); }
            case "Rechazada" -> { fondo = new Color(0xFEE2E2); texto = new Color(0x991B1B); }
            default -> { fondo = new Color(0xFEF3C7); texto = new Color(0x92400E); }
        }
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
        pill.setFont(new Font("SansSerif", Font.BOLD, 12));
        pill.setBorder(new EmptyBorder(5, 12, 5, 12));
        return pill;
    }

    private JLabel crearLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(COLOR_TEXTO_OSCURO);
        return lbl;
    }

    private void guardarEvaluacion() {
        String nuevoEstado = (String) cbEstado.getSelectedItem();
        String resultado = visitaService.evaluarSolicitudConAvisoTransporte(idVisita, nuevoEstado, coordinador.getIdCoordinacion());

        if ("OK".equals(resultado)) {
            if ("Aceptada".equals(nuevoEstado)) {
                Object[] aviso = visitaService.obtenerAvisoTransporte(idVisita);
                String detalleAviso = (aviso != null)
                        ? "\n\nNOTIFICACIÓN AUTOMÁTICA AL ÁREA DE TRANSPORTE:"
                        + "\n• Empresa: " + aviso[0]
                        + "\n• Dirección: " + aviso[1]
                        + "\n• Fecha y hora: " + aviso[2] + " — " + aviso[3] + " hrs"
                        + "\n• Cantidad de alumnos: " + aviso[4] + " estudiantes"
                        : "\n\nSe emitió el aviso logístico al Área de Transporte.";
                JOptionPane.showMessageDialog(this, "Visita autorizada correctamente." + detalleAviso, "Autorización y Aviso a Transporte", JOptionPane.INFORMATION_MESSAGE);
            } else if ("Reprogramacion".equals(nuevoEstado)) {
                JOptionPane.showMessageDialog(this, "Solicitud marcada para Reprogramación.\nSe ha enviado el aviso al docente para que actualice la fecha/hora y la reenvíe.", "Aviso Enviado al Docente", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Evaluación guardada correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
            dispose();
            vistaPadre.cargarVisitasDesdeBD();
        } else {
            JOptionPane.showMessageDialog(this, resultado, "Validación de Base de Datos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void concluirVisita() {
        String pendiente = visitaService.obtenerDetallePendienteDocente(idVisita);
        if (pendiente != null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No se puede concluir la visita todavía.\n" + pendiente,
                    "Expediente Incompleto",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (JOptionPane.showConfirmDialog(this, "¿Estás seguro de concluir esta visita?", "Confirmar Cierre", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String res = visitaService.concluirVisitaYGenerarPDF(idVisita, coordinador.getIdCoordinacion());

            if ("OK".equals(res)) {
                JOptionPane.showMessageDialog(this, "Visita concluida correctamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                vistaPadre.cargarVisitasDesdeBD();
            } else {
                JOptionPane.showMessageDialog(this, res, "Validación de Base de Datos", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void eliminarVisita() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas eliminar la solicitud V-" + idVisita + " (" + empresa + ")?",
                "Confirmar Eliminación",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            String res = visitaService.eliminarVisita(idVisita);
            if ("OK".equals(res)) {
                JOptionPane.showMessageDialog(this, "Solicitud V-" + idVisita + " eliminada correctamente.", "Eliminada", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                vistaPadre.cargarVisitasDesdeBD();
            } else {
                JOptionPane.showMessageDialog(this, res, "Operación Bloqueada por Trigger", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}

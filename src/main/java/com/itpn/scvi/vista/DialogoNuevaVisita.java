package com.itpn.scvi.vista;

import com.formdev.flatlaf.FlatClientProperties;
import com.itpn.scvi.modelo.Docente;
import com.itpn.scvi.modelo.Empresa;
import com.itpn.scvi.modelo.Materia;
import com.itpn.scvi.modelo.Periodo;
import com.itpn.scvi.modelo.Visita;
import com.itpn.scvi.servicio.PeriodoService;
import com.itpn.scvi.servicio.VisitaService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DialogoNuevaVisita extends JDialog {

    private static final Color COLOR_BARRA_OSCURA = new Color(0x0B1220);
    private static final Color COLOR_ACENTO_GUINDA  = new Color(0x881337);
    private static final Color COLOR_PRIMARIO_AZUL  = new Color(0x1B396A);
    private static final Color COLOR_FONDO_LIENZO   = new Color(0xF1F5F9);
    private static final Color COLOR_TARJETA        = Color.WHITE;
    private static final Color COLOR_BORDE_SUAVE    = new Color(0xDCE3EC);
    private static final Color COLOR_TEXTO_OSCURO   = new Color(0x0F172A);
    private static final Color COLOR_TEXTO_SECUND   = new Color(0x64748B);

    private JComboBox<Empresa> cbEmpresas;
    private JComboBox<Materia> cbMaterias;
    private JComboBox<String> cbCarrera, cbGrupo;
    private JComboBox<Integer> cbSemestre;
    private JTextField txtAcademia, txtFecha, txtHora;
    private JTextArea txtProposito;
    private JButton btnGuardar;

    private final Docente docente;
    private final VisitaService visitaService;
    private final PeriodoService periodoService;
    private final VistaDocente vistaPadre;

    public DialogoNuevaVisita(VistaDocente padre, Docente docente) {
        super(padre, "Nueva Solicitud de Visita", true);
        this.vistaPadre = padre;
        this.docente = docente;
        this.visitaService = new VisitaService();
        this.periodoService = new PeriodoService();

        setSize(680, 760);
        setMinimumSize(new Dimension(620, 700));
        setLocationRelativeTo(padre);
        setLayout(new BorderLayout());
        getContentPane().setBackground(COLOR_FONDO_LIENZO);

        inicializarComponentes();
        cargarDatosCombos();
    }

    private void inicializarComponentes() {
        add(crearCabeceraDialogo(
                "Registro de Nueva Solicitud de Visita",
                "Completa la información académica, destino y horario propuesto"
        ), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel();
        cuerpo.setLayout(new BoxLayout(cuerpo, BoxLayout.Y_AXIS));
        cuerpo.setBackground(COLOR_FONDO_LIENZO);
        cuerpo.setBorder(new EmptyBorder(18, 24, 18, 24));

        // --- TARJETA 1: DATOS ACADÉMICOS ---
        TarjetaSeccion cardAcademica = new TarjetaSeccion();
        cardAcademica.setLayout(new GridBagLayout());
        GridBagConstraints g1 = crearGbcBase();

        g1.gridx = 0; g1.gridy = 0; g1.gridwidth = 2;
        cardAcademica.add(crearTituloSeccion("1. INFORMACIÓN ACADÉMICA"), g1);

        g1.gridwidth = 1; g1.gridy = 1; g1.gridx = 0;
        cardAcademica.add(crearLabel("Academia:"), g1);
        g1.gridx = 1;
        cardAcademica.add(crearLabel("Carrera (Autocompletada):"), g1);

        g1.gridy = 2; g1.gridx = 0;
        txtAcademia = new JTextField(docente.getAcademia());
        txtAcademia.setEditable(false);
        txtAcademia.setPreferredSize(new Dimension(0, 36));
        txtAcademia.setBackground(new Color(0xF8FAFC));
        txtAcademia.setForeground(new Color(0x475569));
        txtAcademia.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        cardAcademica.add(txtAcademia, g1);

        g1.gridx = 1;
        cbCarrera = new JComboBox<>(new String[]{"ISC", "IGE", "II", "IE", "CP", "IM"});
        cbCarrera.setPreferredSize(new Dimension(0, 36));
        cbCarrera.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        cbCarrera.setEnabled(false);
        cbCarrera.setBackground(new Color(0xF8FAFC));
        cardAcademica.add(cbCarrera, g1);

        g1.gridy = 3; g1.gridx = 0;
        cardAcademica.add(crearLabel("Grupo:"), g1);
        g1.gridx = 1;
        cardAcademica.add(crearLabel("Semestre:"), g1);

        g1.gridy = 4; g1.gridx = 0;
        cbGrupo = new JComboBox<>(new String[]{"GM1", "GV1"});
        cbGrupo.setPreferredSize(new Dimension(0, 36));
        cbGrupo.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        cardAcademica.add(cbGrupo, g1);

        g1.gridx = 1;
        cbSemestre = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12});
        cbSemestre.setSelectedIndex(4);
        cbSemestre.setPreferredSize(new Dimension(0, 36));
        cbSemestre.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        cardAcademica.add(cbSemestre, g1);

        g1.gridy = 5; g1.gridx = 0; g1.gridwidth = 2;
        cardAcademica.add(crearLabel("Materia vinculada:"), g1);

        g1.gridy = 6;
        cbMaterias = new JComboBox<>();
        cbMaterias.setPreferredSize(new Dimension(0, 36));
        cbMaterias.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        cardAcademica.add(cbMaterias, g1);

        // --- TARJETA 2: DESTINO Y PROGRAMACIÓN ---
        TarjetaSeccion cardLogistica = new TarjetaSeccion();
        cardLogistica.setLayout(new GridBagLayout());
        GridBagConstraints g2 = crearGbcBase();

        g2.gridx = 0; g2.gridy = 0; g2.gridwidth = 2;
        JPanel barraSec2 = new JPanel(new BorderLayout());
        barraSec2.setOpaque(false);
        barraSec2.add(crearTituloSeccion("2. EMPRESA RECEPTORA Y HORARIO"), BorderLayout.WEST);

        JLabel badgeHorario = new JLabel("Horario permitido: 08:00 – 16:00 hrs");
        badgeHorario.setFont(new Font("SansSerif", Font.BOLD, 11));
        badgeHorario.setForeground(new Color(0x1E40AF));
        badgeHorario.setOpaque(true);
        badgeHorario.setBackground(new Color(0xDBEAFE));
        badgeHorario.setBorder(new EmptyBorder(3, 8, 3, 8));
        barraSec2.add(badgeHorario, BorderLayout.EAST);
        cardLogistica.add(barraSec2, g2);

        g2.gridy = 1; g2.gridx = 0; g2.gridwidth = 2;
        cardLogistica.add(crearLabel("Empresa (Destino):"), g2);

        g2.gridy = 2;
        cbEmpresas = new JComboBox<>();
        cbEmpresas.setPreferredSize(new Dimension(0, 36));
        cbEmpresas.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        cardLogistica.add(cbEmpresas, g2);

        g2.gridwidth = 1; g2.gridy = 3; g2.gridx = 0;
        cardLogistica.add(crearLabel("Fecha de la visita (YYYY-MM-DD):"), g2);
        g2.gridx = 1;
        cardLogistica.add(crearLabel("Hora de inicio (HH:MM):"), g2);

        g2.gridy = 4; g2.gridx = 0;
        txtFecha = new JTextField();
        txtFecha.setPreferredSize(new Dimension(0, 36));
        txtFecha.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. 2026-12-10");
        txtFecha.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");
        cardLogistica.add(txtFecha, g2);

        g2.gridx = 1;
        txtHora = new JTextField();
        txtHora.setPreferredSize(new Dimension(0, 36));
        txtHora.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. 10:00");
        txtHora.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 1; focusedBorderColor: #1B396A");
        cardLogistica.add(txtHora, g2);

        // --- TARJETA 3: PROPÓSITO ---
        TarjetaSeccion cardProposito = new TarjetaSeccion();
        cardProposito.setLayout(new BorderLayout(0, 8));

        JPanel headProp = new JPanel(new BorderLayout(0, 2));
        headProp.setOpaque(false);
        headProp.add(crearTituloSeccion("3. OBJETIVO ACADÉMICO"), BorderLayout.NORTH);
        headProp.add(crearLabel("Propósito / Objetivo de la visita:"), BorderLayout.SOUTH);
        cardProposito.add(headProp, BorderLayout.NORTH);

        txtProposito = new JTextArea(4, 20);
        txtProposito.setLineWrap(true);
        txtProposito.setWrapStyleWord(true);
        txtProposito.setFont(new Font("SansSerif", Font.PLAIN, 13));
        txtProposito.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane scrollProp = new JScrollPane(txtProposito);
        scrollProp.setBorder(BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1));
        cardProposito.add(scrollProp, BorderLayout.CENTER);

        cuerpo.add(cardAcademica);
        cuerpo.add(Box.createVerticalStrut(12));
        cuerpo.add(cardLogistica);
        cuerpo.add(Box.createVerticalStrut(12));
        cuerpo.add(cardProposito);

        JScrollPane scrollPrincipal = new JScrollPane(cuerpo);
        scrollPrincipal.setBorder(null);
        scrollPrincipal.getViewport().setBackground(COLOR_FONDO_LIENZO);
        scrollPrincipal.getVerticalScrollBar().setUnitIncrement(14);
        add(scrollPrincipal, BorderLayout.CENTER);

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

        btnGuardar = new JButton("Guardar Solicitud");
        btnGuardar.setBackground(COLOR_PRIMARIO_AZUL);
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderWidth: 0; margin: 7,18,7,18");
        btnGuardar.addActionListener(e -> guardarVisita());

        panelBotones.add(btnCancelar);
        panelBotones.add(btnGuardar);
        add(panelBotones, BorderLayout.SOUTH);
    }

    private void autocompletarCarrera() {
        String academia = normalizarTexto(docente.getAcademia());
        if (academia.contains("sistemas")) cbCarrera.setSelectedItem("ISC");
        else if (academia.contains("industrial")) cbCarrera.setSelectedItem("II");
        else if (academia.contains("electrica")) cbCarrera.setSelectedItem("IE");
        else if (academia.contains("economico")) cbCarrera.setSelectedItem("IGE");
        else if (academia.contains("basicas")) cbCarrera.setSelectedItem("IM");
    }

    private JPanel crearCabeceraDialogo(String titulo, String subtitulo) {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(COLOR_BARRA_OSCURA);
        barra.setPreferredSize(new Dimension(0, 62));

        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);
        textos.setBorder(new EmptyBorder(10, 24, 10, 24));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel lblSub = new JLabel(subtitulo);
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
        return barra;
    }

    private GridBagConstraints crearGbcBase() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.weightx = 1.0;
        return gbc;
    }

    private JLabel crearTituloSeccion(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 10));
        lbl.setForeground(COLOR_PRIMARIO_AZUL);
        return lbl;
    }

    private JLabel crearLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(COLOR_TEXTO_OSCURO);
        return lbl;
    }

    private static class TarjetaSeccion extends JPanel {
        TarjetaSeccion() {
            setBackground(COLOR_TARJETA);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDE_SUAVE, 1),
                    new EmptyBorder(14, 16, 16, 16)
            ));
            setAlignmentX(Component.LEFT_ALIGNMENT);
        }
    }

    private void cargarDatosCombos() {
        autocompletarCarrera();

        List<Empresa> empresas = new com.itpn.scvi.dao.EmpresaDAO().obtenerTodas();
        for (Empresa e : empresas) {
            cbEmpresas.addItem(e);
        }

        String carreraAsignada = String.valueOf(cbCarrera.getSelectedItem());
        List<Materia> todasLasMaterias = visitaService.obtenerMateriasDisponibles();
        List<Materia> materiasFiltradas = new ArrayList<>();

        for (Materia m : todasLasMaterias) {
            if (esMateriaDeCarrera(m, carreraAsignada)) {
                materiasFiltradas.add(m);
            }
        }

        List<Materia> listaFinal = materiasFiltradas.isEmpty() ? todasLasMaterias : materiasFiltradas;
        for (Materia m : listaFinal) {
            cbMaterias.addItem(m);
        }
    }

    private boolean esMateriaDeCarrera(Materia m, String carrera) {
        if (m == null || carrera == null) return false;
        String nombreRaw = (m.getNombre() != null && !m.getNombre().isBlank()) ? m.getNombre() : m.toString();
        String nombre = normalizarTexto(nombreRaw);

        return switch (carrera.toUpperCase(Locale.ROOT)) {
            case "ISC" -> nombre.contains("ingenieria de software")
                    || nombre.contains("base de datos");
            case "IE" -> nombre.contains("diodos y transistores")
                    || nombre.contains("maquinas electricas");
            case "IGE" -> nombre.contains("gestion de costos")
                    || nombre.contains("mercadotecnia");
            case "CP" -> nombre.contains("macroeconomia")
                    || nombre.contains("contabilidad avanzada");
            case "II" -> nombre.contains("almacenes")
                    || nombre.contains("inventarios")
                    || nombre.contains("ergonomia");
            case "IM" -> nombre.contains("analisis de fluidos")
                    || nombre.contains("termodinamica")
                    || nombre.contains("mecanismos");
            default -> true;
        };
    }

    private String normalizarTexto(String texto) {
        if (texto == null) return "";
        String sinAcentos = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase(Locale.ROOT).trim();
    }

    private void guardarVisita() {
        try {
            Empresa empSeleccionada = (Empresa) cbEmpresas.getSelectedItem();
            Materia matSeleccionada = (Materia) cbMaterias.getSelectedItem();

            if (empSeleccionada == null || matSeleccionada == null) {
                JOptionPane.showMessageDialog(this, "Debes seleccionar una empresa y una materia.", "Atención", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String fechaStr = txtFecha.getText().trim();
            String horaStr = txtHora.getText().trim();
            String proposito = txtProposito.getText().trim();

            if (fechaStr.isEmpty() || horaStr.isEmpty() || proposito.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Todos los campos son obligatorios.", "Atención", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Date fecha = Date.valueOf(fechaStr);
            if (horaStr.length() == 5) horaStr += ":00";
            Time hora = Time.valueOf(horaStr);

            Time horaApertura = Time.valueOf("08:00:00");
            Time horaCierre = Time.valueOf("16:00:00");
            if (hora.before(horaApertura) || hora.after(horaCierre)) {
                JOptionPane.showMessageDialog(this,
                        "Las visitas solo pueden agendarse entre las 08:00 y las 16:00 horas.",
                        "Horario no permitido", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Periodo periodoActivo = periodoService.obtenerPeriodoActivo();
            if (periodoActivo == null) {
                JOptionPane.showMessageDialog(this, "No hay un periodo activo.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Visita v = new Visita();
            v.setFecha(fecha);
            v.setHora(hora);
            v.setProposito(proposito);
            v.setIdDocente(docente.getIdDocente());
            v.setIdEmpresa(empSeleccionada.getIdEmpresa());
            v.setIdMateria(matSeleccionada.getIdMateria());
            v.setIdPeriodo(periodoActivo.getIdPeriodo());

            v.setCarrera(String.valueOf(cbCarrera.getSelectedItem()));
            v.setGrupo(String.valueOf(cbGrupo.getSelectedItem()));
            v.setSemestre((Integer) cbSemestre.getSelectedItem());

            boolean exito = visitaService.registrarNuevaVisita(v);

            if (exito) {
                JOptionPane.showMessageDialog(this, "Solicitud registrada exitosamente.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                vistaPadre.actualizarTabla();
            } else {
                JOptionPane.showMessageDialog(this, "Error al guardar. Verifica los datos.", "Error", JOptionPane.ERROR_MESSAGE);
            }

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this,
                    "Formato de fecha u hora incorrecto.\nUsa YYYY-MM-DD (Ej. 2026-11-25) y HH:MM (Ej. 10:30).",
                    "Error de Formato", JOptionPane.ERROR_MESSAGE);
        }
    }
}

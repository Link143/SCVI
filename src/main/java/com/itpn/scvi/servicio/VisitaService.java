package com.itpn.scvi.servicio;

import com.itpn.scvi.dao.PeriodoDAO;
import com.itpn.scvi.dao.VisitaDAO;
import com.itpn.scvi.dao.UsuarioDAO;
import com.itpn.scvi.modelo.Materia;
import com.itpn.scvi.modelo.Periodo;
import com.itpn.scvi.modelo.Visita;

import java.sql.Date;
import java.util.List;

public class VisitaService {
    private final VisitaDAO visitaDAO;
    private final PeriodoDAO periodoDAO;
    private final UsuarioDAO usuarioDAO;

    public VisitaService() {
        this.visitaDAO = new VisitaDAO();
        this.periodoDAO = new PeriodoDAO();
        this.usuarioDAO = new UsuarioDAO();
    }

    public boolean registrarNuevaVisita(Visita v) {
        Periodo periodoActivo = periodoDAO.obtenerPeriodoActivo();
        if (periodoActivo == null) return false;
        v.setIdPeriodo(periodoActivo.getIdPeriodo());
        return visitaDAO.registrarVisita(v);
    }

    public List<Materia> obtenerMateriasDisponibles() { return visitaDAO.obtenerMaterias(); }
    public List<Object[]> obtenerVisitasDocente(int idDocente) { return visitaDAO.obtenerVisitasPorDocente(idDocente); }
    public List<Object[]> obtenerTodasLasVisitas() { return visitaDAO.obtenerTodasLasVisitas(); }
    public boolean[] obtenerEstadoPasosVisita(int idVisita) { return visitaDAO.obtenerEstadoPasos(idVisita); }

    public String activarFormularioVisita(int idVisita, int idDocente) {
        return visitaDAO.activarFormularioVisita(idVisita, idDocente) ? "OK" : "Error al activar el formulario.";
    }

    public boolean guardarTransporte(int idVisita, String chofer, int capacidad) { return visitaDAO.guardarTransporte(idVisita, chofer, capacidad); }
    public List<Object[]> obtenerAlumnosInscritos(int idVisita) { return visitaDAO.obtenerAlumnosInscritos(idVisita); }
    public boolean actualizarAsistencia(int idVisita, int idAlumno, boolean asistio) { return visitaDAO.actualizarAsistencia(idVisita, idAlumno, asistio); }

    public String guardarEvidenciasYGenerarReporte(int idVisita, String rutaAcuse) {
        if (rutaAcuse == null || rutaAcuse.trim().isEmpty()) return "Error: Debes adjuntar el acuse firmado.";
        String rutaReporteGen = visitaDAO.generarYGuardarReporteGeneral(idVisita);
        if (rutaReporteGen == null) return "Error al generar automáticamente el Reporte General en PDF.";
        return visitaDAO.guardarEvidenciasPDF(idVisita, rutaReporteGen, rutaAcuse) ? "OK" : "Error al guardar las evidencias.";
    }

    public String evaluarSolicitud(int idVisita, String nuevoEstado, int idCoordinacion, String rutaPres, String rutaAgra) {
        return visitaDAO.evaluarVisita(idVisita, nuevoEstado, idCoordinacion, rutaPres, rutaAgra) ? "OK" : "Error al guardar la evaluación.";
    }

    public String concluirVisita(int idVisita, int idCoordinacion) {
        return visitaDAO.concluirVisita(idVisita, idCoordinacion) ? "OK" : "Error al concluir la visita.";
    }

    public List<Object[]> obtenerVisitasAlumno(int idAlumno) { return visitaDAO.obtenerVisitasAlumno(idAlumno); }

    public String registrarNssAlumno(int idAlumno, String nss) {
        if (nss == null || !nss.matches("\\d{11}")) return "Error: El NSS debe tener 11 dígitos.";
        return visitaDAO.registrarNssAlumno(idAlumno, nss) ? "OK" : "Error al registrar el NSS.";
    }

    public String guardarReporteAlumno(int idVisita, int idAlumno, String incidentes, String aprendizajes) {
        if (incidentes == null || incidentes.trim().isEmpty() || aprendizajes == null || aprendizajes.trim().isEmpty()) return "Error: Campos vacíos.";
        return visitaDAO.guardarReporteAlumno(idVisita, idAlumno, incidentes, aprendizajes) ? "OK" : "Error al guardar el reporte.";
    }

    public List<Object[]> obtenerHistorialReportesAlumno(int idAlumno) { return visitaDAO.obtenerHistorialReportesAlumno(idAlumno); }

    public String evaluarSolicitudYGenerarPDF(int idVisita, String nuevoEstado, int idCoordinacion) {
        boolean exito = visitaDAO.evaluarVisita(idVisita, nuevoEstado, idCoordinacion, "", "");
        if (exito && "Aceptada".equals(nuevoEstado)) {
            String rutaPdf = visitaDAO.generarYGuardarCartaPresentacion(idVisita);
            if (rutaPdf != null) visitaDAO.actualizarRutaCartaPresentacion(idVisita, rutaPdf);
        }
        return exito ? "OK" : "Error al guardar la evaluación.";
    }

    public String concluirVisitaYGenerarPDF(int idVisita, int idCoordinacion) {
        boolean exito = visitaDAO.concluirVisita(idVisita, idCoordinacion);
        if (exito) {
            String rutaPdf = visitaDAO.generarYGuardarCartaAgradecimiento(idVisita);
            if (rutaPdf != null) visitaDAO.actualizarRutaCartaAgradecimiento(idVisita, rutaPdf);
            return "OK";
        }
        return "Error al concluir la visita.";
    }

    public String evaluarSolicitudConTransporte(int idVisita, String nuevoEstado, int idCoordinacion, String nombreChofer) {
        int capacidadFija = 18;
        boolean exito = visitaDAO.asignarTransporteYEvaluar(idVisita, nuevoEstado, idCoordinacion, nombreChofer, capacidadFija);
        if (exito && "Aceptada".equals(nuevoEstado)) {
            String rutaPdf = visitaDAO.generarYGuardarCartaPresentacion(idVisita);
            if (rutaPdf != null) visitaDAO.actualizarRutaCartaPresentacion(idVisita, rutaPdf);
        }
        return exito ? "OK" : "Error al guardar la evaluación y transporte.";
    }

    public String registrarNssAlumno(int idAlumno, int idVisita, String nss) {
        if (nss == null || !nss.matches("\\d{11}")) return "Error: El NSS debe tener 11 dígitos.";
        return visitaDAO.registrarAlumnoVisita(idAlumno, idVisita, nss) ? "OK" : "Error al registrar el NSS.";
    }

    public List<Object[]> obtenerVisitasParaReportes() { return visitaDAO.obtenerVisitasParaReportes(); }

    // --- NUEVOS MÉTODOS DE LOS SPs ---
    public int contarVisitasPorEstado(String estado) {
        return visitaDAO.contarVisitasPorEstado(estado);
    }

    public boolean actualizarPeriodo(int idPeriodo, Date fechaInicio, Date fechaFin) {
        return periodoDAO.actualizarPeriodo(idPeriodo, fechaInicio, fechaFin);
    }

    public boolean registrarAlumno(String nss, String carrera, String grupo, int semestre, int usuarioId) {
        return usuarioDAO.registrarAlumno(nss, carrera, grupo, semestre, usuarioId);
    }
}
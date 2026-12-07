package com.itpn.scvi.servicio;

import com.itpn.scvi.dao.PeriodoDAO;
import com.itpn.scvi.dao.VisitaDAO;
import com.itpn.scvi.dao.UsuarioDAO;
import com.itpn.scvi.modelo.Materia;
import com.itpn.scvi.modelo.Periodo;
import com.itpn.scvi.modelo.Visita;

import java.sql.Date;
import java.sql.Time;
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

    public String eliminarVisita(int idVisita) {
        return visitaDAO.eliminarVisita(idVisita);
    }

    public List<Materia> obtenerMateriasDisponibles() { return visitaDAO.obtenerMaterias(); }
    public List<Object[]> obtenerVisitasDocente(int idDocente) { return visitaDAO.obtenerVisitasPorDocente(idDocente); }
    public List<Object[]> obtenerTodasLasVisitas() { return visitaDAO.obtenerTodasLasVisitas(); }
    public boolean[] obtenerEstadoPasosVisita(int idVisita) { return visitaDAO.obtenerEstadoPasos(idVisita); }

    public boolean puedeConcluirVisita(int idVisita) {
        boolean[] pasos = obtenerEstadoPasosVisita(idVisita);
        return pasos != null && pasos.length >= 3 && pasos[0] && pasos[1] && pasos[2];
    }

    public String obtenerDetallePendienteDocente(int idVisita) {
        boolean[] pasos = obtenerEstadoPasosVisita(idVisita);
        if (pasos == null || pasos.length < 3) {
            return "El docente aún no ha completado las etapas de seguimiento de la visita.";
        }
        if (!pasos[0]) {
            return "Paso 1 pendiente: El docente aún no ha activado el formulario de inscripción para los alumnos.";
        }
        if (!pasos[1]) {
            return "Paso 2 pendiente: El docente aún no ha registrado el pase de lista y asistencia del grupo.";
        }
        if (!pasos[2]) {
            return "Paso 3 pendiente: El docente aún no ha adjuntado el acuse firmado ni generado el Reporte General en PDF.";
        }
        return null;
    }

    public String activarFormularioVisita(int idVisita, int idDocente) {
        return visitaDAO.activarFormularioVisita(idVisita, idDocente) ? "OK" : "Error al activar el formulario.";
    }

    public List<Object[]> obtenerAlumnosInscritos(int idVisita) { return visitaDAO.obtenerAlumnosInscritos(idVisita); }
    public List<Object[]> obtenerCasosExcepcionalesVisita(int idVisita) { return visitaDAO.obtenerCasosExcepcionalesVisita(idVisita); }
    public boolean actualizarAsistencia(int idVisita, int idAlumno, boolean asistio) { return visitaDAO.actualizarAsistencia(idVisita, idAlumno, asistio); }

    public String guardarEvidenciasYGenerarReporte(int idVisita, String rutaAcuse) {
        if (rutaAcuse == null || rutaAcuse.trim().isEmpty()) {
            return "Error: Debes seleccionar el acuse firmado en PDF para generar el reporte final.";
        }
        String rutaReporteGen = visitaDAO.generarYGuardarReporteGeneral(idVisita);
        if (rutaReporteGen == null) {
            return "Error al generar automáticamente el Reporte General en PDF.";
        }
        return visitaDAO.guardarReporteGeneralPDF(idVisita, rutaReporteGen) ? "OK" : "Error al guardar el reporte en la base de datos.";
    }

    public String evaluarSolicitud(int idVisita, String nuevoEstado, int idCoordinacion) {
        return visitaDAO.evaluarVisitaConMensaje(idVisita, nuevoEstado, idCoordinacion);
    }

    public String evaluarSolicitudConAvisoTransporte(int idVisita, String nuevoEstado, int idCoordinacion) {
        return visitaDAO.evaluarVisitaConMensaje(idVisita, nuevoEstado, idCoordinacion);
    }

    public Object[] obtenerDatosVisitaParaReprogramar(int idVisita) {
        return visitaDAO.obtenerDatosVisitaParaReprogramar(idVisita);
    }

    public String reprogramarVisita(int idVisita, int idDocente, Date nuevaFecha, Time nuevaHora, String nuevoProposito) {
        if (nuevaFecha == null || nuevaHora == null) {
            return "Debes indicar una fecha y hora válidas.";
        }
        Time minHora = Time.valueOf("08:00:00");
        Time maxHora = Time.valueOf("16:00:00");
        if (nuevaHora.before(minHora) || nuevaHora.after(maxHora)) {
            return "El horario de visita debe estar entre las 08:00 y las 16:00 hrs.";
        }
        if (nuevoProposito == null || nuevoProposito.trim().isEmpty()) {
            return "El propósito de la visita no puede quedar vacío.";
        }
        return visitaDAO.reprogramarVisitaConMensaje(idVisita, idDocente, nuevaFecha, nuevaHora, nuevoProposito.trim());
    }

    public String concluirVisita(int idVisita, int idCoordinacion) {
        String pendiente = obtenerDetallePendienteDocente(idVisita);
        if (pendiente != null) {
            return "No se puede concluir la visita todavía.\n" + pendiente;
        }
        return visitaDAO.concluirVisita(idVisita, idCoordinacion) ? "OK" : "Error al concluir la visita.";
    }

    public List<Object[]> obtenerVisitasAlumno(int idAlumno) { return visitaDAO.obtenerVisitasAlumno(idAlumno); }

    public String registrarNssAlumno(int idAlumno, String nss) {
        if (nss == null || !nss.matches("\\d{11}")) return "Error: El NSS debe tener 11 dígitos.";
        return visitaDAO.registrarNssAlumno(idAlumno, nss) ? "OK" : "Error al registrar el NSS.";
    }

    public String registrarNssAlumno(int idAlumno, int idVisita, String nss) {
        return registrarNssAlumno(idAlumno, idVisita, nss, null);
    }

    public String registrarNssAlumno(int idAlumno, int idVisita, String nss, String casoExcepcional) {
        if (nss == null || !nss.matches("\\d{11}")) return "Error: El NSS debe tener 11 dígitos.";
        return visitaDAO.registrarAlumnoVisita(idAlumno, idVisita, nss, casoExcepcional) ? "OK" : "Error al registrar el NSS y la inscripción.";
    }

    public String actualizarCasoExcepcional(int idAlumno, int idVisita, String casoExcepcional) {
        return visitaDAO.actualizarCasoExcepcional(idAlumno, idVisita, casoExcepcional)
                ? "OK"
                : "Error: Asegúrate de estar inscrito en la visita antes de registrar un caso excepcional.";
    }

    public String guardarReporteAlumno(int idVisita, int idAlumno) {
        return visitaDAO.guardarReporteAlumno(idVisita, idAlumno) ? "OK" : "Error al guardar el reporte.";
    }

    public List<Object[]> obtenerHistorialReportesAlumno(int idAlumno) { return visitaDAO.obtenerHistorialReportesAlumno(idAlumno); }

    public String concluirVisitaYGenerarPDF(int idVisita, int idCoordinacion) {
        String pendiente = obtenerDetallePendienteDocente(idVisita);
        if (pendiente != null) {
            return "No se puede concluir la visita todavía.\n" + pendiente;
        }
        return visitaDAO.concluirVisitaConMensaje(idVisita, idCoordinacion);
    }

    public List<Object[]> obtenerVisitasParaReportes() { return visitaDAO.obtenerVisitasParaReportes(); }

    public int contarVisitasPorEstado(String estado) {
        return visitaDAO.contarVisitasPorEstado(estado);
    }

    public boolean actualizarPeriodo(int idPeriodo, Date fechaInicio, Date fechaFin) {
        return periodoDAO.actualizarPeriodo(idPeriodo, fechaInicio, fechaFin);
    }

    public boolean registrarAlumno(String nss, String carrera, String grupo, int semestre, int usuarioId) {
        return usuarioDAO.registrarAlumno(nss, carrera, grupo, semestre, usuarioId);
    }

    public Object[] obtenerAvisoTransporte(int idVisita) {
        return visitaDAO.obtenerDatosAvisoTransporte(idVisita);
    }
}

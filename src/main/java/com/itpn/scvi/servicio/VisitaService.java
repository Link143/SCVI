package com.itpn.scvi.servicio;

import com.itpn.scvi.dao.PeriodoDAO;
import com.itpn.scvi.dao.VisitaDAO;
import com.itpn.scvi.modelo.Materia;
import com.itpn.scvi.modelo.Periodo;
import com.itpn.scvi.modelo.Visita;
import java.util.List;

public class VisitaService {
    private final VisitaDAO visitaDAO;
    private final PeriodoDAO periodoDAO;

    public VisitaService() {
        this.visitaDAO = new VisitaDAO();
        this.periodoDAO = new PeriodoDAO();
    }

    // Método adaptado para recibir el objeto completo y devolver boolean
    public boolean registrarNuevaVisita(Visita v) {
        Periodo periodoActivo = periodoDAO.obtenerPeriodoActivo();
        if (periodoActivo == null) {
            return false; // No hay periodo abierto
        }
        v.setIdPeriodo(periodoActivo.getIdPeriodo());
        return visitaDAO.registrarVisita(v);
    }

    public List<Materia> obtenerMateriasDisponibles() {
        return visitaDAO.obtenerMaterias();
    }

    public List<Object[]> obtenerVisitasDocente(int idDocente) {
        return visitaDAO.obtenerVisitasPorDocente(idDocente);
    }

    public List<Object[]> obtenerTodasLasVisitas() {
        return visitaDAO.obtenerTodasLasVisitas();
    }

    public boolean[] obtenerEstadoPasosVisita(int idVisita) {
        return visitaDAO.obtenerEstadoPasos(idVisita);
    }

    public String activarFormularioVisita(int idVisita, int idDocente) {
        boolean exito = visitaDAO.activarFormularioVisita(idVisita, idDocente);
        return exito ? "OK" : "Error al activar el formulario de la visita en la base de datos.";
    }


    public boolean guardarTransporte(int idVisita, String chofer, int capacidad) {
        return visitaDAO.guardarTransporte(idVisita, chofer, capacidad);
    }

    public List<Object[]> obtenerAlumnosInscritos(int idVisita) {
        return visitaDAO.obtenerAlumnosInscritos(idVisita);
    }

    public boolean actualizarAsistencia(int idVisita, int idAlumno, boolean asistio) {
        return visitaDAO.actualizarAsistencia(idVisita, idAlumno, asistio);
    }

    public String guardarEvidenciasPDF(int idVisita, String rutaReporte, String rutaAcuse) {
        if (rutaReporte == null || rutaReporte.trim().isEmpty() || rutaAcuse == null || rutaAcuse.trim().isEmpty()) {
            return "Error: Debes adjuntar ambos documentos PDF.";
        }
        boolean exito = visitaDAO.guardarEvidenciasPDF(idVisita, rutaReporte, rutaAcuse);
        return exito ? "OK" : "Error al guardar las evidencias.";
    }

    public String evaluarSolicitud(int idVisita, String nuevoEstado, int idCoordinacion, String rutaPres, String rutaAgra) {
        boolean exito = visitaDAO.evaluarVisita(idVisita, nuevoEstado, idCoordinacion, rutaPres, rutaAgra);
        return exito ? "OK" : "Error al guardar la evaluación.";
    }

    public String concluirVisita(int idVisita, int idCoordinacion) {
        boolean exito = visitaDAO.concluirVisita(idVisita, idCoordinacion);
        return exito ? "OK" : "Error al concluir la visita.";
    }

    public List<Object[]> obtenerVisitasAlumno(int idAlumno) {
        return visitaDAO.obtenerVisitasAlumno(idAlumno);
    }

    public String registrarNssAlumno(int idAlumno, String nss) {
        if (nss == null || !nss.matches("\\d{11}")) {
            return "Error: El NSS debe tener exactamente 11 dígitos numéricos.";
        }
        boolean exito = visitaDAO.registrarNssAlumno(idAlumno, nss);
        return exito ? "OK" : "Error al registrar el NSS.";
    }

    public String guardarReporteAlumno(int idVisita, int idAlumno, String incidentes, String aprendizajes) {
        if (incidentes == null || incidentes.trim().isEmpty() || aprendizajes == null || aprendizajes.trim().isEmpty()) {
            return "Error: Debes llenar todos los campos del reporte.";
        }
        boolean exito = visitaDAO.guardarReporteAlumno(idVisita, idAlumno, incidentes, aprendizajes);
        return exito ? "OK" : "Error al guardar el reporte.";
    }

    public List<Object[]> obtenerHistorialReportesAlumno(int idAlumno) {
        return visitaDAO.obtenerHistorialReportesAlumno(idAlumno);
    }

    public String evaluarSolicitudYGenerarPDF(int idVisita, String nuevoEstado, int idCoordinacion) {
        // 1. Actualizamos el estado en la BD
        boolean exito = visitaDAO.evaluarVisita(idVisita, nuevoEstado, idCoordinacion, "", "");

        if (exito && "Aceptada".equals(nuevoEstado)) {
            // 2. Si fue aceptada, generamos el PDF
            // (Necesitamos un método en el DAO que nos devuelva la Visita, Empresa, Docente y Materia)
            String rutaPdf = visitaDAO.generarYGuardarCartaPresentacion(idVisita);
            if (rutaPdf != null) {
                visitaDAO.actualizarRutaCartaPresentacion(idVisita, rutaPdf);
            }
        }

        return exito ? "OK" : "Error al guardar la evaluación.";
    }


    public String concluirVisitaYGenerarPDF(int idVisita, int idCoordinacion) {
        // 1. Actualizamos el estado en la BD a 'Concluida'
        boolean exito = visitaDAO.concluirVisita(idVisita, idCoordinacion);

        if (exito) {
            // 2. Generamos el PDF de Agradecimiento
            String rutaPdf = visitaDAO.generarYGuardarCartaAgradecimiento(idVisita);
            if (rutaPdf != null) {
                visitaDAO.actualizarRutaCartaAgradecimiento(idVisita, rutaPdf);
            }
            return "OK";
        }
        return "Error al concluir la visita.";
    }

    public String evaluarSolicitudConTransporte(int idVisita, String nuevoEstado, int idCoordinacion, String nombreChofer) {
        // Capacidad fija para las Vans (18 pasajeros)
        int capacidadFija = 18;
        boolean exito = visitaDAO.asignarTransporteYEvaluar(idVisita, nuevoEstado, idCoordinacion, nombreChofer, capacidadFija);
        return exito ? "OK" : "Error al guardar la evaluación y transporte.";
    }


    public String registrarNssAlumno(int idAlumno, int idVisita, String nss) {
        if (nss == null || !nss.matches("\\d{11}")) {
            return "Error: El NSS debe tener exactamente 11 dígitos numéricos.";
        }
        boolean exito = visitaDAO.registrarAlumnoVisita(idAlumno, idVisita, nss);
        return exito ? "OK" : "Error al registrar el NSS.";
    }

    public List<Object[]> obtenerVisitasParaReportes() {
        return visitaDAO.obtenerVisitasParaReportes();
    }

}
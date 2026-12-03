package com.itpn.scvi.dao;

import com.itpn.scvi.modelo.Docente;
import com.itpn.scvi.modelo.Empresa;
import com.itpn.scvi.modelo.Materia;
import com.itpn.scvi.modelo.Visita;
import com.itpn.scvi.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VisitaDAO {

    // Método para registrar visita usando el SP
    public boolean registrarVisita(Visita v) {
        String sql = "{call sp_CrearVisita (?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {

            cstmt.setDate(1, v.getFecha());
            cstmt.setTime(2, v.getHora());
            cstmt.setString(3, v.getProposito());
            cstmt.setInt(4, v.getIdDocente());
            cstmt.setInt(5, v.getIdEmpresa());
            cstmt.setInt(6, v.getIdMateria());
            cstmt.setInt(7, v.getIdPeriodo());

            cstmt.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al crear visita (SP): " + e.getMessage());
            return false;
        }
    }

    // Obtener visitas para el docente
    public List<Object[]> obtenerVisitasPorDocente(int idDocente) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT v.idVisita, e.nombre as empresa, m.nombre as materia, v.fecha, v.estado " +
                "FROM Visita v " +
                "INNER JOIN Empresa e ON v.idEmpresa = e.idEmpresa " +
                "INNER JOIN Materia m ON v.idMateria = m.idMateria " +
                "WHERE v.idDocente = ? ORDER BY v.fecha DESC";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idDocente);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{
                            "V-" + rs.getInt("idVisita"),
                            rs.getString("empresa"),
                            rs.getString("materia"),
                            rs.getDate("fecha").toString(),
                            rs.getString("estado"),
                            rs.getString("estado")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener visitas: " + e.getMessage());
        }
        return lista;
    }

    // Obtener todas las visitas (para Coordinación)
    public List<Object[]> obtenerTodasLasVisitas() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT v.idVisita, e.nombre as empresa, u.nombres + ' ' + u.apellidoP as docente, " +
                "m.nombre as materia, v.fecha, v.estado " +
                "FROM Visita v " +
                "INNER JOIN Empresa e ON v.idEmpresa = e.idEmpresa " +
                "INNER JOIN Materia m ON v.idMateria = m.idMateria " +
                "INNER JOIN Docente d ON v.idDocente = d.idDocente " +
                "INNER JOIN Usuario u ON d.idUsuario = u.idUsuario " +
                "ORDER BY v.fecha DESC";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{
                        "V-" + rs.getInt("idVisita"),
                        rs.getString("empresa"),
                        rs.getString("docente"),
                        rs.getString("materia"),
                        rs.getDate("fecha").toString(),
                        rs.getString("estado"),
                        rs.getString("estado")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todas las visitas: " + e.getMessage());
        }
        return lista;
    }

    // Obtener todas las materias para el ComboBox
    public List<Materia> obtenerMaterias() {
        List<Materia> lista = new ArrayList<>();
        String sql = "SELECT idMateria, nombre FROM Materia ORDER BY nombre";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Materia m = new Materia();
                m.setIdMateria(rs.getInt("idMateria"));
                m.setNombre(rs.getString("nombre"));
                lista.add(m);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener materias: " + e.getMessage());
        }
        return lista;
    }

    public boolean guardarTransporte(int idVisita, Date fecha, Time hora, String lugar, int cant, int idDocente) {
        return true;
    }

    // Consulta real de los alumnos que asistieron a la visita (asistio = 1)
    public List<Object[]> obtenerAlumnosRegistrados(int idVisita) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT a.idAlumno, u.nombres + ' ' + u.apellidoP AS alumno, a.nss, av.asistio " +
                "FROM Alumno_Visita av " +
                "INNER JOIN Alumno a ON av.idAlumno = a.idAlumno " +
                "INNER JOIN Usuario u ON a.idUsuario = u.idUsuario " +
                "WHERE av.idVisita = ? AND av.asistio = 1 " +
                "ORDER BY u.apellidoP, u.nombres";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{
                            rs.getInt("idAlumno"),
                            rs.getString("alumno"),
                            rs.getString("nss"),
                            rs.getBoolean("asistio")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener alumnos asistentes: " + e.getMessage());
        }
        return lista;
    }

    public boolean habilitarReporteVisita(int idVisita, int idDocente, String asistentes, String desc) {
        return true;
    }

    // Método para guardar el transporte (V2.0)
    public boolean guardarTransporte(int idVisita, String nombreChofer, int capacidad) {
        String sqlInsert = "INSERT INTO Transporte (nombreChofer, capacidad, idCoordinacion) VALUES (?, ?, 1)";
        String sqlUpdate = "UPDATE Visita SET idTransporte = ? WHERE idVisita = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConexion();
            conn.setAutoCommit(false);

            int idTransporteGenerado = -1;
            try (PreparedStatement pstmtInsert = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                pstmtInsert.setString(1, nombreChofer);
                pstmtInsert.setInt(2, capacidad);
                pstmtInsert.executeUpdate();

                try (ResultSet rs = pstmtInsert.getGeneratedKeys()) {
                    if (rs.next()) idTransporteGenerado = rs.getInt(1);
                }
            }

            if (idTransporteGenerado != -1) {
                try (PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdate)) {
                    pstmtUpdate.setInt(1, idTransporteGenerado);
                    pstmtUpdate.setInt(2, idVisita);
                    pstmtUpdate.executeUpdate();
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) { try { conn.rollback(); } catch (SQLException ex) { } }
            System.err.println("Error al guardar transporte: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) { try { conn.setAutoCommit(true); } catch (SQLException ex) { } }
        }
    }

    // Obtener los alumnos inscritos en la visita para el pase de lista
    public List<Object[]> obtenerAlumnosInscritos(int idVisita) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT a.idAlumno, u.nombres + ' ' + u.apellidoP AS alumno, av.asistio " +
                "FROM Alumno_Visita av " +
                "INNER JOIN Alumno a ON av.idAlumno = a.idAlumno " +
                "INNER JOIN Usuario u ON a.idUsuario = u.idUsuario " +
                "WHERE av.idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{
                            rs.getInt("idAlumno"),
                            rs.getString("alumno"),
                            rs.getBoolean("asistio")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener alumnos inscritos: " + e.getMessage());
        }
        return lista;
    }

    // Actualizar la asistencia de un alumno (Pase de lista)
    public boolean actualizarAsistencia(int idVisita, int idAlumno, boolean asistio) {
        String sql = "UPDATE Alumno_Visita SET asistio = ? WHERE idVisita = ? AND idAlumno = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, asistio);
            pstmt.setInt(2, idVisita);
            pstmt.setInt(3, idAlumno);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al actualizar asistencia: " + e.getMessage());
            return false;
        }
    }

    // Evaluar Visita (Coordinador) - Actualiza el estado y guarda cartas
    public boolean evaluarVisita(int idVisita, String nuevoEstado, int idCoordinacion, String rutaPres, String rutaAgra) {
        String sql = "UPDATE Visita SET estado = ?, idCoordinacion = ?, RutaCartaPresentacion = ?, RutaCartaAgradecimiento = ? WHERE idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nuevoEstado);
            pstmt.setInt(2, idCoordinacion);
            pstmt.setString(3, rutaPres);
            pstmt.setString(4, rutaAgra);
            pstmt.setInt(5, idVisita);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al evaluar visita: " + e.getMessage());
            return false;
        }
    }

    // Concluir Visita (Coordinador)
    public boolean concluirVisita(int idVisita, int idCoordinacion) {
        String sql = "UPDATE Visita SET estado = 'Concluida', idCoordinacion = ? WHERE idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idCoordinacion);
            pstmt.setInt(2, idVisita);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al concluir visita: " + e.getMessage());
            return false;
        }
    }

    // Registrar NSS del Alumno (V2.0)
    public boolean registrarNssAlumno(int idAlumno, String nss) {
        String sql = "UPDATE Alumno SET nss = ? WHERE idAlumno = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nss);
            pstmt.setInt(2, idAlumno);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al registrar NSS: " + e.getMessage());
            return false;
        }
    }

    // Guardar Reporte del Alumno (V2.0)
    public boolean guardarReporteAlumno(int idVisita, int idAlumno, String incidentes, String aprendizajes) {
        String sql = "UPDATE Alumno_Visita SET reporte_incidentes = ?, reporte_aprendizajes = ? WHERE idVisita = ? AND idAlumno = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, incidentes);
            pstmt.setString(2, aprendizajes);
            pstmt.setInt(3, idVisita);
            pstmt.setInt(4, idAlumno);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al guardar reporte: " + e.getMessage());
            return false;
        }
    }

    // Obtener historial de reportes del Alumno
    public List<Object[]> obtenerHistorialReportesAlumno(int idAlumno) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT v.idVisita, e.nombre as empresa, v.fecha " +
                "FROM Alumno_Visita av " +
                "INNER JOIN Visita v ON av.idVisita = v.idVisita " +
                "INNER JOIN Empresa e ON v.idEmpresa = e.idEmpresa " +
                "WHERE av.idAlumno = ? AND av.reporte_incidentes IS NOT NULL";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idAlumno);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{
                            "V-" + rs.getInt("idVisita"),
                            rs.getString("empresa"),
                            rs.getDate("fecha").toString()
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener historial: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizarRutaCartaPresentacion(int idVisita, String ruta) {
        String sql = "UPDATE Visita SET RutaCartaPresentacion = ? WHERE idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ruta);
            pstmt.setInt(2, idVisita);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al actualizar ruta Carta Presentación: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarRutaCartaAgradecimiento(int idVisita, String ruta) {
        String sql = "UPDATE Visita SET RutaCartaAgradecimiento = ? WHERE idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, ruta);
            pstmt.setInt(2, idVisita);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al actualizar ruta Carta Agradecimiento: " + e.getMessage());
            return false;
        }
    }

    public String generarYGuardarCartaPresentacion(int idVisita) {
        String sql = "SELECT v.idVisita, v.fecha, v.hora, v.proposito, " +
                "e.nombre, e.calle, e.numeroExt, e.colonia, e.correo, " +
                "u.nombres, u.apellidoP, d.academia, " +
                "m.nombre AS materia " +
                "FROM Visita v " +
                "INNER JOIN Empresa e ON v.idEmpresa = e.idEmpresa " +
                "INNER JOIN Docente d ON v.idDocente = d.idDocente " +
                "INNER JOIN Usuario u ON d.idUsuario = u.idUsuario " +
                "INNER JOIN Materia m ON v.idMateria = m.idMateria " +
                "WHERE v.idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Visita v = new Visita();
                    v.setIdVisita(idVisita);
                    v.setFecha(rs.getDate("fecha"));
                    v.setHora(rs.getTime("hora"));
                    v.setProposito(rs.getString("proposito"));

                    Empresa e = new Empresa();
                    e.setNombre(rs.getString("nombre"));
                    e.setCalle(rs.getString("calle"));
                    e.setNumeroExt(rs.getString("numeroExt"));
                    e.setColonia(rs.getString("colonia"));
                    e.setCorreo(rs.getString("correo"));

                    Docente d = new Docente();
                    d.setNombres(rs.getString("nombres"));
                    d.setApellidoP(rs.getString("apellidoP"));
                    d.setAcademia(rs.getString("academia"));

                    Materia m = new Materia();
                    m.setNombre(rs.getString("materia"));

                    return com.itpn.scvi.util.GeneradorPDF.generarCartaPresentacion(v, d, e, m);
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al generar PDF de Carta Presentación: " + ex.getMessage());
        }
        return null;
    }

    public String generarYGuardarCartaAgradecimiento(int idVisita) {
        String sql = "SELECT v.idVisita, v.fecha, v.hora, " +
                "e.nombre, e.correo, " +
                "u.nombres, u.apellidoP, " +
                "m.nombre AS materia " +
                "FROM Visita v " +
                "INNER JOIN Empresa e ON v.idEmpresa = e.idEmpresa " +
                "INNER JOIN Docente d ON v.idDocente = d.idDocente " +
                "INNER JOIN Usuario u ON d.idUsuario = u.idUsuario " +
                "INNER JOIN Materia m ON v.idMateria = m.idMateria " +
                "WHERE v.idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Visita v = new Visita();
                    v.setIdVisita(idVisita);
                    v.setFecha(rs.getDate("fecha"));
                    v.setHora(rs.getTime("hora"));

                    Empresa e = new Empresa();
                    e.setNombre(rs.getString("nombre"));
                    e.setCorreo(rs.getString("correo"));

                    Docente d = new Docente();
                    d.setNombres(rs.getString("nombres"));
                    d.setApellidoP(rs.getString("apellidoP"));

                    Materia m = new Materia();
                    m.setNombre(rs.getString("materia"));

                    int totalAsistentes = obtenerAlumnosRegistrados(idVisita).size();

                    return com.itpn.scvi.util.GeneradorPDF.generarCartaAgradecimiento(v, d, e, m, totalAsistentes);
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error al generar PDF de Carta Agradecimiento: " + ex.getMessage());
        }
        return null;
    }

    // Asignar transporte desde Coordinación
    public boolean asignarTransporteYEvaluar(int idVisita, String nuevoEstado, int idCoordinacion, String nombreChofer, int capacidad) {
        String sqlInsert = "INSERT INTO Transporte (nombreChofer, capacidad, idCoordinacion) VALUES (?, ?, ?)";
        String sqlUpdate = "UPDATE Visita SET estado = ?, idCoordinacion = ?, idTransporte = ? WHERE idVisita = ?";

        Connection conn = null;
        try {
            conn = ConexionDB.getConexion();
            conn.setAutoCommit(false);

            int idTransporteGenerado = -1;

            if ("Aceptada".equals(nuevoEstado) && nombreChofer != null) {
                try (PreparedStatement pstmtInsert = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {
                    pstmtInsert.setString(1, nombreChofer);
                    pstmtInsert.setInt(2, capacidad);
                    pstmtInsert.setInt(3, idCoordinacion);
                    pstmtInsert.executeUpdate();
                    try (ResultSet rs = pstmtInsert.getGeneratedKeys()) {
                        if (rs.next()) idTransporteGenerado = rs.getInt(1);
                    }
                }
            }

            try (PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdate)) {
                pstmtUpdate.setString(1, nuevoEstado);
                pstmtUpdate.setInt(2, idCoordinacion);
                if (idTransporteGenerado != -1) {
                    pstmtUpdate.setInt(3, idTransporteGenerado);
                } else {
                    pstmtUpdate.setNull(3, java.sql.Types.INTEGER);
                }
                pstmtUpdate.setInt(4, idVisita);
                pstmtUpdate.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) { try { conn.rollback(); } catch (SQLException ex) {} }
            System.err.println("Error al asignar transporte: " + e.getMessage());
            return false;
        } finally {
            if (conn != null) { try { conn.setAutoCommit(true); } catch (SQLException ex) {} }
        }
    }

    // Inscribir Alumno en la Visita (INSERT en Alumno_Visita)
    public boolean registrarAlumnoVisita(int idAlumno, int idVisita, String nss) {
        String sqlInsert = "INSERT INTO Alumno_Visita (idAlumno, idVisita, asistio) VALUES (?, ?, 0)";
        String sqlUpdateNss = "UPDATE Alumno SET nss = ? WHERE idAlumno = ?";

        try (Connection conn = ConexionDB.getConexion()) {
            try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                pstmt.setInt(1, idAlumno);
                pstmt.setInt(2, idVisita);
                pstmt.executeUpdate();
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdateNss)) {
                pstmt.setString(1, nss);
                pstmt.setInt(2, idAlumno);
                pstmt.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            System.err.println("Error al inscribir alumno: " + e.getMessage());
            return false;
        }
    }

    // Activar formulario (marca la columna como 1)
    public boolean activarFormularioVisita(int idVisita, int idDocente) {
        String sql = "UPDATE Visita SET formulario_activo = 1 WHERE idVisita = ? AND idDocente = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            pstmt.setInt(2, idDocente);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al activar formulario: " + e.getMessage());
            return false;
        }
    }

    // Obtener estado de los pasos (Formulario, Asistencia/Reporte, Evidencias)
    public boolean[] obtenerEstadoPasos(int idVisita) {
        boolean tieneFormulario = false;
        boolean tieneReporte = false;
        boolean tieneEvidencias = false;

        String sql = "SELECT v.formulario_activo, v.RutaReporteGeneral, " +
                "(SELECT COUNT(*) FROM Alumno_Visita WHERE idVisita = v.idVisita AND asistio = 1) as alumnos_asistieron " +
                "FROM Visita v WHERE v.idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    tieneFormulario = rs.getBoolean("formulario_activo");
                    tieneReporte = rs.getInt("alumnos_asistieron") > 0;
                    tieneEvidencias = rs.getString("RutaReporteGeneral") != null;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener estado de pasos: " + e.getMessage());
        }
        return new boolean[]{tieneFormulario, tieneReporte, tieneEvidencias};
    }

    // Obtener visitas para el Alumno (Ahora revisa que el formulario esté activo)
    public List<Object[]> obtenerVisitasAlumno(int idAlumno) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT v.idVisita, e.nombre as empresa, m.nombre as materia, v.fecha, " +
                "CASE WHEN av.idVisita IS NOT NULL THEN 1 ELSE 0 END as inscrito, " +
                "av.asistio, av.reporte_incidentes, a.nss " +
                "FROM Visita v " +
                "INNER JOIN Empresa e ON v.idEmpresa = e.idEmpresa " +
                "INNER JOIN Materia m ON v.idMateria = m.idMateria " +
                "LEFT JOIN Alumno_Visita av ON av.idVisita = v.idVisita AND av.idAlumno = ? " +
                "INNER JOIN Alumno a ON a.idAlumno = ? " +
                "WHERE v.estado = 'Aceptada' AND v.formulario_activo = 1";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idAlumno);
            pstmt.setInt(2, idAlumno);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{
                            rs.getInt("idVisita"),
                            rs.getString("empresa"),
                            rs.getString("materia"),
                            rs.getDate("fecha").toString(),
                            rs.getBoolean("inscrito"),
                            rs.getBoolean("asistio"),
                            rs.getString("reporte_incidentes") != null,
                            rs.getString("nss") != null && !rs.getString("nss").isEmpty()
                    });
                }
            }
        } catch (SQLException e) { }
        return lista;
    }

    // Obtener visitas concluidas con sus rutas de PDF
    public List<Object[]> obtenerVisitasParaReportes() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT v.idVisita, e.nombre as empresa, u.nombres + ' ' + u.apellidoP as docente, " +
                "v.fecha, v.RutaCartaPresentacion, v.RutaCartaAgradecimiento, v.RutaReporteGeneral, v.RutaAcuseFirmado " +
                "FROM Visita v " +
                "INNER JOIN Empresa e ON v.idEmpresa = e.idEmpresa " +
                "INNER JOIN Docente d ON v.idDocente = d.idDocente " +
                "INNER JOIN Usuario u ON d.idUsuario = u.idUsuario " +
                "WHERE v.estado = 'Concluida' " +
                "ORDER BY v.fecha DESC";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{
                        "V-" + rs.getInt("idVisita"),
                        rs.getString("empresa"),
                        rs.getString("docente"),
                        rs.getDate("fecha").toString(),
                        rs.getString("RutaCartaPresentacion"),
                        rs.getString("RutaCartaAgradecimiento"),
                        rs.getString("RutaReporteGeneral"),
                        rs.getString("RutaAcuseFirmado")
                });
            }
        } catch (SQLException e) { System.err.println("Error reportes: " + e.getMessage()); }
        return lista;
    }

    // Generar Reporte General (Docente) con datos de transporte y alumnos asistentes
    public String generarYGuardarReporteGeneral(int idVisita) {
        String sql = "SELECT v.idVisita, v.fecha, v.hora, v.proposito, " +
                "e.nombre, u.nombres, u.apellidoP, m.nombre AS materia, " +
                "t.nombreChofer, t.capacidad " +
                "FROM Visita v " +
                "INNER JOIN Empresa e ON v.idEmpresa = e.idEmpresa " +
                "INNER JOIN Docente d ON v.idDocente = d.idDocente " +
                "INNER JOIN Usuario u ON d.idUsuario = u.idUsuario " +
                "INNER JOIN Materia m ON v.idMateria = m.idMateria " +
                "LEFT JOIN Transporte t ON v.idTransporte = t.idTransporte " +
                "WHERE v.idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Visita v = new Visita();
                    v.setIdVisita(idVisita);
                    v.setFecha(rs.getDate("fecha"));
                    v.setHora(rs.getTime("hora"));
                    v.setProposito(rs.getString("proposito"));

                    Empresa e = new Empresa();
                    e.setNombre(rs.getString("nombre"));

                    Docente d = new Docente();
                    d.setNombres(rs.getString("nombres"));
                    d.setApellidoP(rs.getString("apellidoP"));

                    Materia m = new Materia();
                    m.setNombre(rs.getString("materia"));

                    String chofer = rs.getString("nombreChofer");
                    int capacidad = rs.getInt("capacidad");
                    String infoTransporte = (chofer != null && !chofer.trim().isEmpty())
                            ? chofer + (capacidad > 0 ? " (Cap. " + capacidad + ")" : "")
                            : "Asignado por Coordinación";

                    List<Object[]> alumnos = obtenerAlumnosRegistrados(idVisita);

                    return com.itpn.scvi.util.GeneradorPDF.generarReporteGeneral(v, d, e, m, infoTransporte, alumnos);
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error Reporte General: " + ex.getMessage());
        }
        return null;
    }

    // Guardar rutas de Reporte General y Acuse Firmado
    public boolean guardarEvidenciasPDF(int idVisita, String rutaReporte, String rutaAcuse) {
        String sql = "UPDATE Visita SET RutaReporteGeneral = ?, RutaAcuseFirmado = ? WHERE idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, rutaReporte);
            pstmt.setString(2, rutaAcuse);
            pstmt.setInt(3, idVisita);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al guardar evidencias PDF: " + e.getMessage());
            return false;
        }
    }
}

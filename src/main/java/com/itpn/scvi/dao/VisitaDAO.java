package com.itpn.scvi.dao;

import com.itpn.scvi.modelo.*;
import com.itpn.scvi.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VisitaDAO {

    public boolean registrarVisita(Visita v) {
        return "OK".equals(registrarVisitaConMensaje(v));
    }

    public String registrarVisitaConMensaje(Visita v) {
        String sql = "{call sp_CrearVisita (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setDate(1, v.getFecha());
            cstmt.setTime(2, v.getHora());
            cstmt.setString(3, v.getProposito());
            cstmt.setInt(4, v.getIdDocente());
            cstmt.setInt(5, v.getIdEmpresa());
            cstmt.setInt(6, v.getIdMateria());
            cstmt.setInt(7, v.getIdPeriodo());
            cstmt.setString(8, v.getCarrera());
            cstmt.setString(9, v.getGrupo());
            cstmt.setInt(10, v.getSemestre());
            cstmt.execute();
            return "OK";
        } catch (SQLException e) {
            System.err.println("Error al crear visita (SP / Trigger): " + e.getMessage());
            return e.getMessage();
        }
    }

    public String eliminarVisita(int idVisita) {
        String sql = "DELETE FROM dbo.Visita WHERE idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            int filas = pstmt.executeUpdate();
            return filas > 0 ? "OK" : "No se encontró la visita especificada.";
        } catch (SQLException e) {
            System.err.println("Error al eliminar visita (Trigger): " + e.getMessage());
            return e.getMessage();
        }
    }

    public List<Object[]> obtenerVisitasPorDocente(int idDocente) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT v.idVisita, e.nombre AS empresa, m.nombreMateria AS materia, v.fecha, v.estado " +
                "FROM Visita v " +
                "INNER JOIN Empresa e ON v.empresa_id = e.idEmpresa " +
                "INNER JOIN Materia m ON v.materia_id = m.idMateria " +
                "WHERE v.docente_id = ? ORDER BY v.fecha DESC";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idDocente);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{
                            "V-" + rs.getInt("idVisita"), rs.getString("empresa"),
                            rs.getString("materia"), rs.getDate("fecha").toString(),
                            rs.getString("estado"), rs.getString("estado")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener visitas: " + e.getMessage());
        }
        return lista;
    }

    public List<Object[]> obtenerTodasLasVisitas() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "{call sp_ListarVisitas}";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql);
             ResultSet rs = cstmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{
                        "V-" + rs.getInt("idVisita"),
                        rs.getString("Empresa"),
                        rs.getString("Docente"),
                        rs.getString("Materia"),
                        rs.getDate("fecha").toString(),
                        rs.getString("estado"),
                        rs.getString("estado")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener todas las visitas (SP): " + e.getMessage());
        }
        return lista;
    }

    public int contarVisitasPorEstado(String estado) {
        int total = 0;
        String sql = "{call sp_ContarVisitas (?, ?)}";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setString(1, estado);
            cstmt.registerOutParameter(2, Types.INTEGER);
            cstmt.execute();
            total = cstmt.getInt(2);
        } catch (SQLException e) {
            System.err.println("Error al contar visitas (SP): " + e.getMessage());
        }
        return total;
    }

    public List<Materia> obtenerMaterias() {
        List<Materia> lista = new ArrayList<>();
        String sql = "SELECT idMateria, nombreMateria FROM Materia ORDER BY nombreMateria";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Materia m = new Materia();
                m.setIdMateria(rs.getInt("idMateria"));
                m.setNombre(rs.getString("nombreMateria"));
                lista.add(m);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener materias: " + e.getMessage());
        }
        return lista;
    }

    public List<Object[]> obtenerAlumnosInscritos(int idVisita) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT a.idAlumno, u.nombres + ' ' + u.apellidoP AS alumno, av.asistio, av.caso_excepcional " +
                "FROM Alumno_Visita av INNER JOIN Alumno a ON av.alumno_id = a.idAlumno " +
                "INNER JOIN Usuario u ON a.usuario_id = u.idUsuario WHERE av.visita_id = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{
                            rs.getInt("idAlumno"),
                            rs.getString("alumno"),
                            rs.getBoolean("asistio"),
                            rs.getString("caso_excepcional")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener alumnos inscritos: " + e.getMessage());
        }
        return lista;
    }

    public List<Object[]> obtenerCasosExcepcionalesVisita(int idVisita) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT a.idAlumno, u.nombres + ' ' + u.apellidoP AS alumno, a.nss, av.caso_excepcional " +
                "FROM Alumno_Visita av " +
                "INNER JOIN Alumno a ON av.alumno_id = a.idAlumno " +
                "INNER JOIN Usuario u ON a.usuario_id = u.idUsuario " +
                "WHERE av.visita_id = ? AND av.caso_excepcional IS NOT NULL AND LTRIM(RTRIM(av.caso_excepcional)) <> '' " +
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
                            rs.getString("caso_excepcional")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener casos excepcionales: " + e.getMessage());
        }
        return lista;
    }

    public boolean actualizarAsistencia(int idVisita, int idAlumno, boolean asistio) {
        String sql = "UPDATE Alumno_Visita SET asistio = ? WHERE visita_id = ? AND alumno_id = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, asistio);
            pstmt.setInt(2, idVisita);
            pstmt.setInt(3, idAlumno);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean evaluarVisita(int idVisita, String nuevoEstado, int idCoordinacion) {
        return "OK".equals(evaluarVisitaConMensaje(idVisita, nuevoEstado, idCoordinacion));
    }

    public String evaluarVisitaConMensaje(int idVisita, String nuevoEstado, int idCoordinacion) {
        String sql = "UPDATE Visita SET estado = ?, coordinacion_id = ? WHERE idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nuevoEstado);
            pstmt.setInt(2, idCoordinacion);
            pstmt.setInt(3, idVisita);
            pstmt.executeUpdate();
            return "OK";
        } catch (SQLException e) {
            System.err.println("Error al evaluar visita (Trigger): " + e.getMessage());
            return e.getMessage();
        }
    }

    public Object[] obtenerDatosVisitaParaReprogramar(int idVisita) {
        String sql = "SELECT fecha, hora, proposito FROM Visita WHERE idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                            rs.getDate("fecha"),
                            rs.getTime("hora"),
                            rs.getString("proposito")
                    };
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al consultar visita para reprogramar: " + e.getMessage());
        }
        return null;
    }

    public String reprogramarVisitaConMensaje(int idVisita, int idDocente, Date nuevaFecha, Time nuevaHora, String nuevoProposito) {
        String sqlCheckPeriodo = "SELECT TOP 1 1 FROM dbo.Periodo WHERE ? BETWEEN fecha_inicio AND fecha_finalizacion";
        String sqlUpdate = "UPDATE dbo.Visita SET fecha = ?, hora = ?, proposito = ?, estado = 'Pendiente' " +
                "WHERE idVisita = ? AND docente_id = ? AND estado = 'Reprogramacion'";
        try (Connection conn = ConexionDB.getConexion()) {
            try (PreparedStatement psPeriodo = conn.prepareStatement(sqlCheckPeriodo)) {
                psPeriodo.setDate(1, nuevaFecha);
                try (ResultSet rs = psPeriodo.executeQuery()) {
                    if (!rs.next()) {
                        return "La nueva fecha debe estar dentro de un periodo de solicitudes autorizado por Coordinación.";
                    }
                }
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdate)) {
                pstmt.setDate(1, nuevaFecha);
                pstmt.setTime(2, nuevaHora);
                pstmt.setString(3, nuevoProposito);
                pstmt.setInt(4, idVisita);
                pstmt.setInt(5, idDocente);
                int filas = pstmt.executeUpdate();
                return filas > 0 ? "OK" : "No se pudo reprogramar la visita (verifica que su estado sea Reprogramacion).";
            }
        } catch (SQLException e) {
            System.err.println("Error al reprogramar visita: " + e.getMessage());
            return e.getMessage();
        }
    }

    public boolean concluirVisita(int idVisita, int idCoordinacion) {
        return "OK".equals(concluirVisitaConMensaje(idVisita, idCoordinacion));
    }

    public String concluirVisitaConMensaje(int idVisita, int idCoordinacion) {
        String sql = "UPDATE Visita SET estado = 'Concluida', coordinacion_id = ? WHERE idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idCoordinacion);
            pstmt.setInt(2, idVisita);
            pstmt.executeUpdate();
            return "OK";
        } catch (SQLException e) {
            System.err.println("Error al concluir visita (Trigger): " + e.getMessage());
            return e.getMessage();
        }
    }

    public boolean registrarNssAlumno(int idAlumno, String nss) {
        String sql = "UPDATE Alumno SET nss = ? WHERE idAlumno = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nss);
            pstmt.setInt(2, idAlumno);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean guardarReporteAlumno(int idVisita, int idAlumno) {
        String sql = "UPDATE Alumno_Visita SET reporte_completado = 1 WHERE visita_id = ? AND alumno_id = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            pstmt.setInt(2, idAlumno);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al marcar reporte completado: " + e.getMessage());
            return false;
        }
    }

    public List<Object[]> obtenerHistorialReportesAlumno(int idAlumno) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT v.idVisita, e.nombre AS empresa, v.fecha FROM Alumno_Visita av " +
                "INNER JOIN Visita v ON av.visita_id = v.idVisita INNER JOIN Empresa e ON v.empresa_id = e.idEmpresa " +
                "WHERE av.alumno_id = ? AND av.reporte_completado = 1 ORDER BY v.fecha DESC";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idAlumno);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{"V-" + rs.getInt("idVisita"), rs.getString("empresa"), rs.getDate("fecha").toString()});
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener historial de reportes del alumno: " + e.getMessage());
        }
        return lista;
    }

    public List<Object[]> obtenerAlumnosRegistrados(int idVisita) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT a.idAlumno, u.nombres + ' ' + u.apellidoP AS alumno, a.nss FROM Alumno_Visita av " +
                "INNER JOIN Alumno a ON av.alumno_id = a.idAlumno INNER JOIN Usuario u ON a.usuario_id = u.idUsuario " +
                "WHERE av.visita_id = ? AND av.asistio = 1 ORDER BY u.apellidoP, u.nombres";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Object[]{rs.getInt("idAlumno"), rs.getString("alumno"), rs.getString("nss")});
                }
            }
        } catch (SQLException e) {
        }
        return lista;
    }

    public boolean registrarAlumnoVisita(int idAlumno, int idVisita, String nss, String casoExcepcional) {
        String sqlInsert = "INSERT INTO Alumno_Visita (alumno_id, visita_id, asistio, caso_excepcional) VALUES (?, ?, 0, ?)";
        String sqlUpdateNss = "UPDATE Alumno SET nss = ? WHERE idAlumno = ?";
        try (Connection conn = ConexionDB.getConexion()) {
            try (PreparedStatement pstmt = conn.prepareStatement(sqlInsert)) {
                pstmt.setInt(1, idAlumno);
                pstmt.setInt(2, idVisita);
                if (casoExcepcional != null && !casoExcepcional.trim().isEmpty()) {
                    String limpio = casoExcepcional.trim();
                    pstmt.setString(3, limpio.length() > 255 ? limpio.substring(0, 255) : limpio);
                } else {
                    pstmt.setNull(3, Types.VARCHAR);
                }
                pstmt.executeUpdate();
            }
            try (PreparedStatement pstmt = conn.prepareStatement(sqlUpdateNss)) {
                pstmt.setString(1, nss);
                pstmt.setInt(2, idAlumno);
                pstmt.executeUpdate();
            }
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean actualizarCasoExcepcional(int idAlumno, int idVisita, String casoExcepcional) {
        String sql = "UPDATE Alumno_Visita SET caso_excepcional = ? WHERE alumno_id = ? AND visita_id = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            if (casoExcepcional != null && !casoExcepcional.trim().isEmpty()) {
                String limpio = casoExcepcional.trim();
                pstmt.setString(1, limpio.length() > 255 ? limpio.substring(0, 255) : limpio);
            } else {
                pstmt.setNull(1, Types.VARCHAR);
            }
            pstmt.setInt(2, idAlumno);
            pstmt.setInt(3, idVisita);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar caso excepcional: " + e.getMessage());
            return false;
        }
    }

    public boolean activarFormularioVisita(int idVisita, int idDocente) {
        String sql = "UPDATE Visita SET formulario_activo = 1 WHERE idVisita = ? AND docente_id = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            pstmt.setInt(2, idDocente);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean[] obtenerEstadoPasos(int idVisita) {
        boolean tieneFormulario = false, tieneReporte = false, tieneEvidencias = false;
        String sql = "SELECT v.formulario_activo, v.RutaReporteGeneral, (SELECT COUNT(*) FROM Alumno_Visita WHERE visita_id = v.idVisita AND asistio = 1) as alumnos_asistieron FROM Visita v WHERE v.idVisita = ?";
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
        }
        return new boolean[]{tieneFormulario, tieneReporte, tieneEvidencias};
    }

    public List<Object[]> obtenerVisitasAlumno(int idAlumno) {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT v.idVisita, e.nombre AS empresa, m.nombreMateria AS materia, v.fecha, " +
                "CASE WHEN av.visita_id IS NOT NULL THEN 1 ELSE 0 END as inscrito, " +
                "ISNULL(av.asistio, 0) AS asistio, ISNULL(av.reporte_completado, 0) AS reporte_completado, a.nss, " +
                "av.caso_excepcional " +
                "FROM Visita v " +
                "INNER JOIN Empresa e ON v.empresa_id = e.idEmpresa " +
                "INNER JOIN Materia m ON v.materia_id = m.idMateria " +
                "LEFT JOIN Alumno_Visita av ON av.visita_id = v.idVisita AND av.alumno_id = ? " +
                "INNER JOIN Alumno a ON a.idAlumno = ? " +
                "WHERE v.estado = 'Aceptada' AND v.formulario_activo = 1 " +
                "AND v.carrera = a.carrera AND v.grupo = a.grupo AND v.semestre = a.semestre";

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
                            rs.getBoolean("reporte_completado"),
                            rs.getString("nss") != null && !rs.getString("nss").isEmpty(),
                            rs.getString("caso_excepcional")
                    });
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener visitas del alumno: " + e.getMessage());
        }
        return lista;
    }

    public List<Object[]> obtenerVisitasParaReportes() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT v.idVisita, e.nombre AS empresa, u.nombres + ' ' + u.apellidoP AS docente, v.fecha, v.RutaReporteGeneral " +
                "FROM Visita v INNER JOIN Empresa e ON v.empresa_id = e.idEmpresa INNER JOIN Docente d ON v.docente_id = d.idDocente " +
                "INNER JOIN Usuario u ON d.usuario_id = u.idUsuario WHERE v.estado = 'Concluida' ORDER BY v.fecha DESC";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Object[]{
                        "V-" + rs.getInt("idVisita"),
                        rs.getString("empresa"),
                        rs.getString("docente"),
                        rs.getDate("fecha").toString(),
                        rs.getString("RutaReporteGeneral")
                });
            }
        } catch (SQLException e) {
        }
        return lista;
    }

    public String generarYGuardarReporteGeneral(int idVisita) {
        String sql = "SELECT v.idVisita, v.fecha, v.hora, v.proposito, v.carrera, v.grupo, v.semestre, " +
                "e.nombre, u.nombres, u.apellidoP, m.nombreMateria AS materia " +
                "FROM Visita v INNER JOIN Empresa e ON v.empresa_id = e.idEmpresa INNER JOIN Docente d ON v.docente_id = d.idDocente " +
                "INNER JOIN Usuario u ON d.usuario_id = u.idUsuario INNER JOIN Materia m ON v.materia_id = m.idMateria " +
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
                    v.setCarrera(rs.getString("carrera"));
                    v.setGrupo(rs.getString("grupo"));
                    v.setSemestre(rs.getInt("semestre"));

                    Empresa e = new Empresa();
                    e.setNombre(rs.getString("nombre"));
                    Docente d = new Docente();
                    d.setNombres(rs.getString("nombres"));
                    d.setApellidoP(rs.getString("apellidoP"));
                    Materia m = new Materia();
                    m.setNombre(rs.getString("materia"));

                    String infoTransporte = "Notificación logística emitida al Área de Transporte";
                    List<Object[]> alumnos = obtenerAlumnosRegistrados(idVisita);
                    return com.itpn.scvi.util.GeneradorPDF.generarReporteGeneral(v, d, e, m, infoTransporte, alumnos);
                }
            }
        } catch (SQLException ex) {
        }
        return null;
    }

    public boolean guardarReporteGeneralPDF(int idVisita, String rutaReporte) {
        String sql = "UPDATE Visita SET RutaReporteGeneral = ? WHERE idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, rutaReporte);
            pstmt.setInt(2, idVisita);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    public Object[] obtenerDatosAvisoTransporte(int idVisita) {
        String sql = "SELECT e.nombre, e.calle, e.colonia, e.numeroExt, v.fecha, v.hora, " +
                "v.carrera, v.grupo, v.semestre, " +
                "(SELECT COUNT(*) FROM Alumno a WHERE a.carrera = v.carrera AND a.grupo = v.grupo AND a.semestre = v.semestre) AS total_grupo, " +
                "(SELECT COUNT(*) FROM Alumno_Visita av WHERE av.visita_id = v.idVisita) AS total_inscritos " +
                "FROM Visita v INNER JOIN Empresa e ON v.empresa_id = e.idEmpresa WHERE v.idVisita = ?";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idVisita);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Object numExt = rs.getObject("numeroExt");
                    String dir = rs.getString("calle") + (numExt != null ? " #" + numExt : " S/N") + ", Col. " + rs.getString("colonia");
                    int totalGrupo = rs.getInt("total_grupo");
                    int totalInscritos = rs.getInt("total_inscritos");
                    int cantidadAlumnos = totalGrupo > 0 ? totalGrupo : totalInscritos;
                    String horaStr = rs.getTime("hora").toString();
                    if (horaStr.length() >= 5) horaStr = horaStr.substring(0, 5);

                    return new Object[]{
                            rs.getString("nombre"),
                            dir,
                            rs.getDate("fecha").toString(),
                            horaStr,
                            cantidadAlumnos,
                            rs.getString("carrera"),
                            rs.getString("grupo"),
                            rs.getInt("semestre")
                    };
                }
            }
        } catch (SQLException e) {
            System.err.println("Error aviso transporte: " + e.getMessage());
        }
        return null;
    }
}

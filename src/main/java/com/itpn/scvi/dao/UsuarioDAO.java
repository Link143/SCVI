package com.itpn.scvi.dao;

import com.itpn.scvi.modelo.*;
import com.itpn.scvi.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    public Usuario login(int idUsuario, String contrasena) {
        Usuario usuarioLogueado = null;
        String sql = "{call sp_Login (?, ?)}";

        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {

            cstmt.setInt(1, idUsuario);
            cstmt.setString(2, contrasena);

            try (ResultSet rs = cstmt.executeQuery()) {
                if (rs.next()) {
                    String rol = rs.getString("Rol");

                    if ("Alumno".equals(rol)) {
                        Alumno a = new Alumno();
                        a.setIdUsuario(rs.getInt("idUsuario"));
                        a.setIdAlumno(rs.getInt("idAlumno"));
                        a.setNombres(rs.getString("nombres"));
                        a.setApellidoP(rs.getString("apellidoP"));
                        a.setApellidoM(rs.getString("apellidoM"));
                        a.setNss(rs.getString("nss"));
                        a.setCarrera(rs.getString("carrera"));
                        a.setSemestre(rs.getInt("semestre"));
                        a.setGrupo(rs.getString("grupo"));
                        usuarioLogueado = a;

                    } else if ("Docente".equals(rol)) {
                        Docente d = new Docente();
                        d.setIdUsuario(rs.getInt("idUsuario"));
                        d.setIdDocente(rs.getInt("idDocente"));
                        d.setNombres(rs.getString("nombres"));
                        d.setApellidoP(rs.getString("apellidoP"));
                        d.setApellidoM(rs.getString("apellidoM"));
                        d.setAcademia(rs.getString("academia"));
                        usuarioLogueado = d;

                    } else if ("Coordinacion".equals(rol)) {
                        Coordinacion c = new Coordinacion();
                        c.setIdUsuario(rs.getInt("idUsuario"));
                        c.setIdCoordinacion(rs.getInt("idCoordinacion"));
                        c.setNombres(rs.getString("nombres"));
                        c.setApellidoP(rs.getString("apellidoP"));
                        c.setApellidoM(rs.getString("apellidoM"));
                        usuarioLogueado = c;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en Login (SP): " + e.getMessage());
        }
        return usuarioLogueado;
    }

    public boolean registrarAlumno(String nss, String carrera, String grupo, int semestre, int usuarioId) {
        try (Connection conn = ConexionDB.getConexion()) {
            return ejecutarSpRegistrarAlumno(conn, nss, carrera, grupo, semestre, usuarioId);
        } catch (SQLException e) {
            System.err.println("Error al registrar alumno (SP): " + e.getMessage());
            return false;
        }
    }

    private boolean ejecutarSpRegistrarAlumno(Connection conn, String nss, String carrera, String grupo, int semestre, int usuarioId) throws SQLException {
        String sql = "{call sp_RegistrarAlumno (?, ?, ?, ?, ?)}";
        try (CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setString(1, nss);
            cstmt.setString(2, carrera);
            cstmt.setString(3, grupo);
            cstmt.setInt(4, semestre);
            cstmt.setInt(5, usuarioId);
            cstmt.execute();
            return true;
        }
    }

    public String registrarUsuarioYAlumno(int usuarioId, String nombres, String apellidoP, String apellidoM,
                                          String contrasena, String nss, String carrera, String grupo, int semestre) {
        try (Connection conn = ConexionDB.getConexion()) {
            try (PreparedStatement psCheckAlumno = conn.prepareStatement("SELECT 1 FROM dbo.Alumno WHERE idAlumno = ?")) {
                psCheckAlumno.setInt(1, usuarioId);
                try (ResultSet rs = psCheckAlumno.executeQuery()) {
                    if (rs.next()) return "Ya existe un alumno registrado con ese número de control.";
                }
            }

            try (PreparedStatement psCheckNss = conn.prepareStatement("SELECT 1 FROM dbo.Alumno WHERE nss = ?")) {
                psCheckNss.setString(1, nss);
                try (ResultSet rs = psCheckNss.executeQuery()) {
                    if (rs.next()) return "El NSS ingresado ya pertenece a otro alumno.";
                }
            }

            boolean existeUsuario = false;
            try (PreparedStatement psCheckUser = conn.prepareStatement("SELECT 1 FROM dbo.Usuario WHERE idUsuario = ?")) {
                psCheckUser.setInt(1, usuarioId);
                try (ResultSet rs = psCheckUser.executeQuery()) {
                    existeUsuario = rs.next();
                }
            }

            if (!existeUsuario) {
                String sqlInsertUser = "INSERT INTO dbo.Usuario (idUsuario, nombres, apellidoP, apellidoM, contrasena) VALUES (?, ?, ?, ?, ?)";
                try (PreparedStatement psUser = conn.prepareStatement(sqlInsertUser)) {
                    psUser.setInt(1, usuarioId);
                    psUser.setString(2, nombres);
                    psUser.setString(3, apellidoP);
                    if (apellidoM != null && !apellidoM.isEmpty()) psUser.setString(4, apellidoM);
                    else psUser.setNull(4, Types.VARCHAR);
                    psUser.setString(5, contrasena);
                    psUser.executeUpdate();
                }
            }

            // Reutiliza la misma conexión activa sin cerrarla antes de verificar
            ejecutarSpRegistrarAlumno(conn, nss, carrera, grupo, semestre, usuarioId);

            try (PreparedStatement psVerify = conn.prepareStatement("SELECT 1 FROM dbo.Alumno WHERE idAlumno = ?")) {
                psVerify.setInt(1, usuarioId);
                try (ResultSet rs = psVerify.executeQuery()) {
                    return rs.next() ? "OK" : "No se pudo completar el registro del alumno. Verifica los datos.";
                }
            }
        } catch (SQLException e) {
            return "Error de base de datos: " + e.getMessage();
        }
    }

    public List<Object[]> obtenerTodosLosAlumnos() {
        List<Object[]> lista = new ArrayList<>();
        String sql = "SELECT idAlumno, nombres, apellidoP, apellidoM, nss, carrera, grupo, semestre FROM dbo.vista_alumno ORDER BY idAlumno DESC";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String apM = rs.getString("apellidoM");
                String nombreCompleto = rs.getString("nombres") + " " + rs.getString("apellidoP") + (apM != null ? " " + apM : "");
                lista.add(new Object[]{
                        rs.getInt("idAlumno"),
                        nombreCompleto.trim(),
                        rs.getString("nss"),
                        rs.getString("carrera"),
                        rs.getString("grupo"),
                        rs.getInt("semestre")
                });
            }
        } catch (SQLException e) {
            System.err.println("Error al listar alumnos: " + e.getMessage());
        }
        return lista;
    }
}

package com.itpn.scvi.dao;

import com.itpn.scvi.modelo.*;
import com.itpn.scvi.util.ConexionDB;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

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

    // NUEVO MÉTODO: Implementando sp_RegistrarAlumno
    public boolean registrarAlumno(String nss, String carrera, String grupo, int semestre, int usuarioId) {
        String sql = "{call sp_RegistrarAlumno (?, ?, ?, ?, ?)}";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setString(1, nss);
            cstmt.setString(2, carrera);
            cstmt.setString(3, grupo);
            cstmt.setInt(4, semestre);
            cstmt.setInt(5, usuarioId);
            cstmt.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al registrar alumno (SP): " + e.getMessage());
            return false;
        }
    }
}
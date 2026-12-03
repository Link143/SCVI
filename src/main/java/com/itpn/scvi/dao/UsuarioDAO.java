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
                        a.setIdAlumno(rs.getInt("idAlumno")); // <-- AHORA SÍ SE GUARDA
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
                        d.setIdDocente(rs.getInt("idDocente")); // <-- AHORA SÍ SE GUARDA
                        d.setNombres(rs.getString("nombres"));
                        d.setApellidoP(rs.getString("apellidoP"));
                        d.setApellidoM(rs.getString("apellidoM"));
                        d.setAcademia(rs.getString("academia"));
                        usuarioLogueado = d;

                    } else if ("Coordinacion".equals(rol)) {
                        Coordinacion c = new Coordinacion();
                        c.setIdUsuario(rs.getInt("idUsuario"));
                        c.setIdCoordinacion(rs.getInt("idCoordinacion")); // <-- AHORA SÍ SE GUARDA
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
}
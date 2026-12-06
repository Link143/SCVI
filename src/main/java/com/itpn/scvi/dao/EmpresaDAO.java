package com.itpn.scvi.dao;

import com.itpn.scvi.modelo.Empresa;
import com.itpn.scvi.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpresaDAO {
    public List<Empresa> obtenerTodas() {
        List<Empresa> lista = new ArrayList<>();
        String sql = "SELECT idEmpresa, nombre, calle, numeroExt, colonia, correo_electronico FROM Empresa ORDER BY nombre";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Empresa e = new Empresa();
                e.setIdEmpresa(rs.getInt("idEmpresa"));
                e.setNombre(rs.getString("nombre"));
                e.setCalle(rs.getString("calle"));
                // numeroExt es INT NULL, lo manejamos como String
                e.setNumeroExt(rs.getString("numeroExt"));
                e.setColonia(rs.getString("colonia"));
                e.setCorreo(rs.getString("correo_electronico"));
                lista.add(e);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener empresas: " + e.getMessage());
        }
        return lista;
    }

    public boolean agregarEmpresa(Empresa emp) {
        String sql = "INSERT INTO Empresa (nombre, calle, numeroExt, colonia, correo_electronico) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, emp.getNombre());
            pstmt.setString(2, emp.getCalle());
            // Convertir a entero si no es nulo
            if (emp.getNumeroExt() != null && !emp.getNumeroExt().trim().isEmpty()) {
                pstmt.setInt(3, Integer.parseInt(emp.getNumeroExt().trim()));
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            pstmt.setString(4, emp.getColonia());
            pstmt.setString(5, emp.getCorreo());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al agregar empresa: " + e.getMessage());
            return false;
        }
    }
}
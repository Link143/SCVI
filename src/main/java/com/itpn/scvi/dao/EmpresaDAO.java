package com.itpn.scvi.dao;

import com.itpn.scvi.modelo.Empresa;
import com.itpn.scvi.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmpresaDAO {
    public List<Empresa> obtenerTodas() {
        List<Empresa> lista = new ArrayList<>();
        String sql = "SELECT * FROM Empresa ORDER BY nombre";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Empresa e = new Empresa();
                e.setIdEmpresa(rs.getInt("idEmpresa"));
                e.setNombre(rs.getString("nombre"));
                e.setCalle(rs.getString("calle"));
                e.setNumeroExt(rs.getString("numeroExt"));
                e.setColonia(rs.getString("colonia"));
                e.setCorreo(rs.getString("correo"));
                lista.add(e);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener empresas: " + e.getMessage());
        }
        return lista;
    }

    public boolean agregarEmpresa(Empresa emp) {
        String sql = "INSERT INTO Empresa (nombre, calle, numeroExt, colonia, correo) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, emp.getNombre());
            pstmt.setString(2, emp.getCalle());
            pstmt.setString(3, emp.getNumeroExt());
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
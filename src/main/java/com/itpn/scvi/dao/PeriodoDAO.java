package com.itpn.scvi.dao;

import com.itpn.scvi.modelo.Periodo;
import com.itpn.scvi.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PeriodoDAO {
    public Periodo obtenerPeriodoActivo() {
        Periodo periodo = null;
        // Busca un periodo donde hoy esté entre la fecha inicio y fin
        String sql = "SELECT * FROM Periodo WHERE CAST(GETDATE() AS DATE) BETWEEN fechaInicio AND fechaFinalizacion";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                periodo = new Periodo();
                periodo.setIdPeriodo(rs.getInt("idPeriodo"));
                periodo.setFechaInicio(rs.getDate("fechaInicio"));
                periodo.setFechaFinalizacion(rs.getDate("fechaFinalizacion"));
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar periodo activo: " + e.getMessage());
        }
        return periodo;
    }

    public List<Periodo> obtenerTodosLosPeriodos() {
        List<Periodo> lista = new ArrayList<>();
        String sql = "SELECT * FROM Periodo ORDER BY idPeriodo DESC";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Periodo p = new Periodo();
                p.setIdPeriodo(rs.getInt("idPeriodo"));
                p.setFechaInicio(rs.getDate("fechaInicio"));
                p.setFechaFinalizacion(rs.getDate("fechaFinalizacion"));
                lista.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener periodos: " + e.getMessage());
        }
        return lista;
    }

    public boolean registrarPeriodo(Periodo p) {
        String sql = "INSERT INTO Periodo (fechaInicio, fechaFinalizacion) VALUES (?, ?)";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDate(1, p.getFechaInicio());
            pstmt.setDate(2, p.getFechaFinalizacion());
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al registrar periodo: " + e.getMessage());
            return false;
        }
    }
}
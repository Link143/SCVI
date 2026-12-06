package com.itpn.scvi.dao;

import com.itpn.scvi.modelo.Periodo;
import com.itpn.scvi.util.ConexionDB;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PeriodoDAO {
    public Periodo obtenerPeriodoActivo() {
        Periodo periodo = null;
        String sql = "SELECT idPeriodo, fecha_inicio, fecha_finalizacion FROM Periodo WHERE CAST(GETDATE() AS DATE) BETWEEN fecha_inicio AND fecha_finalizacion";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                periodo = new Periodo();
                periodo.setIdPeriodo(rs.getInt("idPeriodo"));
                periodo.setFechaInicio(rs.getDate("fecha_inicio"));
                periodo.setFechaFinalizacion(rs.getDate("fecha_finalizacion"));
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar periodo activo: " + e.getMessage());
        }
        return periodo;
    }

    public List<Periodo> obtenerTodosLosPeriodos() {
        List<Periodo> lista = new ArrayList<>();
        String sql = "SELECT idPeriodo, fecha_inicio, fecha_finalizacion FROM Periodo ORDER BY idPeriodo DESC";
        try (Connection conn = ConexionDB.getConexion();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                Periodo p = new Periodo();
                p.setIdPeriodo(rs.getInt("idPeriodo"));
                p.setFechaInicio(rs.getDate("fecha_inicio"));
                p.setFechaFinalizacion(rs.getDate("fecha_finalizacion"));
                lista.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener periodos: " + e.getMessage());
        }
        return lista;
    }

    public boolean registrarPeriodo(Periodo p) {
        String sql = "INSERT INTO Periodo (fecha_inicio, fecha_finalizacion) VALUES (?, ?)";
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

    // NUEVO MÉTODO: Implementando sp_ActualizarFechaVisita
    public boolean actualizarPeriodo(int idPeriodo, Date fechaInicio, Date fechaFin) {
        String sql = "{call sp_ActualizarFechaVisita (?, ?, ?)}";
        try (Connection conn = ConexionDB.getConexion();
             CallableStatement cstmt = conn.prepareCall(sql)) {
            cstmt.setInt(1, idPeriodo);
            cstmt.setDate(2, fechaInicio);
            cstmt.setDate(3, fechaFin);
            cstmt.execute();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al actualizar periodo (SP): " + e.getMessage());
            return false;
        }
    }
}
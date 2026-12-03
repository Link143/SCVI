package com.itpn.scvi.servicio;

import com.itpn.scvi.dao.PeriodoDAO;
import com.itpn.scvi.modelo.Periodo;
import java.util.List;

public class PeriodoService {
    private final PeriodoDAO periodoDAO;

    public PeriodoService() {
        this.periodoDAO = new PeriodoDAO();
    }

    public Periodo obtenerPeriodoActivo() {
        return periodoDAO.obtenerPeriodoActivo();
    }

    public List<Periodo> obtenerTodosLosPeriodos() {
        return periodoDAO.obtenerTodosLosPeriodos();
    }

    public String configurarNuevoPeriodo(Periodo p) {
        if (p.getFechaInicio() == null || p.getFechaFinalizacion() == null) {
            return "Error: Las fechas son obligatorias.";
        }
        if (p.getFechaFinalizacion().before(p.getFechaInicio())) {
            return "Error: La fecha de finalización no puede ser anterior a la de inicio.";
        }

        boolean exito = periodoDAO.registrarPeriodo(p);
        return exito ? "OK" : "Error al guardar el periodo en la base de datos.";
    }
}

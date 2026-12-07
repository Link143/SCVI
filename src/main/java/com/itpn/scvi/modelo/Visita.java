package com.itpn.scvi.modelo;

import java.sql.Date;
import java.sql.Time;

public class Visita {
    private int idVisita;
    private Date fecha;
    private Time hora;
    private String proposito;
    private String estado;

    // Nuevos campos para el control académico
    private String carrera;
    private String grupo;
    private int semestre;

    // Llaves foráneas
    private int idDocente;
    private int idEmpresa;
    private int idMateria;
    private int idPeriodo;
    private int idCoordinacion;
    private int idTransporte;

    public Visita() {}

    public int getIdVisita() { return idVisita; }
    public void setIdVisita(int idVisita) { this.idVisita = idVisita; }

    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }

    public Time getHora() { return hora; }
    public void setHora(Time hora) { this.hora = hora; }

    public String getProposito() { return proposito; }
    public void setProposito(String proposito) { this.proposito = proposito; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getCarrera() { return carrera; }
    public void setCarrera(String carrera) { this.carrera = carrera; }

    public String getGrupo() { return grupo; }
    public void setGrupo(String grupo) { this.grupo = grupo; }

    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }

    public int getIdDocente() { return idDocente; }
    public void setIdDocente(int idDocente) { this.idDocente = idDocente; }

    public int getIdEmpresa() { return idEmpresa; }
    public void setIdEmpresa(int idEmpresa) { this.idEmpresa = idEmpresa; }

    public int getIdMateria() { return idMateria; }
    public void setIdMateria(int idMateria) { this.idMateria = idMateria; }

    public int getIdPeriodo() { return idPeriodo; }
    public void setIdPeriodo(int idPeriodo) { this.idPeriodo = idPeriodo; }

    public int getIdCoordinacion() { return idCoordinacion; }
    public void setIdCoordinacion(int idCoordinacion) { this.idCoordinacion = idCoordinacion; }

    public int getIdTransporte() { return idTransporte; }
    public void setIdTransporte(int idTransporte) { this.idTransporte = idTransporte; }
}
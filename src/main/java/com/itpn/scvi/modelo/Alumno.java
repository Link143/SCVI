package com.itpn.scvi.modelo;

public class Alumno extends Usuario {
    private int idAlumno;
    private String nss;
    private String carrera;
    private String grupo;
    private int semestre;

    public Alumno() { super(); }

    public int getIdAlumno() { return idAlumno; }
    public void setIdAlumno(int idAlumno) { this.idAlumno = idAlumno; }

    public String getNss() { return nss; }
    public void setNss(String nss) { this.nss = nss; }

    public String getCarrera() { return carrera; }
    public void setCarrera(String carrera) { this.carrera = carrera; }

    public String getGrupo() { return grupo; }
    public void setGrupo(String grupo) { this.grupo = grupo; }

    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }
}


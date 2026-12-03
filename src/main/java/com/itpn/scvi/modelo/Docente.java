package com.itpn.scvi.modelo;

public class Docente extends Usuario {
    private int idDocente;
    private String academia;

    public Docente() { super(); }

    public int getIdDocente() { return idDocente; }
    public void setIdDocente(int idDocente) { this.idDocente = idDocente; }

    public String getAcademia() { return academia; }
    public void setAcademia(String academia) { this.academia = academia; }
}
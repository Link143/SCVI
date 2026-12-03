package com.itpn.scvi.modelo;

public class Materia {
    private int idMateria;
    private String nombre;

    public Materia() {}

    public int getIdMateria() { return idMateria; }
    public void setIdMateria(int idMateria) { this.idMateria = idMateria; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    @Override
    public String toString() { return nombre; }
}

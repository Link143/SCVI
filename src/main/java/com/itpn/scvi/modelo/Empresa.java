package com.itpn.scvi.modelo;

public class Empresa {
    private int idEmpresa;
    private String nombre;
    private String calle;
    private String numeroExt;
    private String colonia;
    private String correo;

    public Empresa() {}

    public int getIdEmpresa() { return idEmpresa; }
    public void setIdEmpresa(int idEmpresa) { this.idEmpresa = idEmpresa; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCalle() { return calle; }
    public void setCalle(String calle) { this.calle = calle; }

    public String getNumeroExt() { return numeroExt; }
    public void setNumeroExt(String numeroExt) { this.numeroExt = numeroExt; }

    public String getColonia() { return colonia; }
    public void setColonia(String colonia) { this.colonia = colonia; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    @Override
    public String toString() { return nombre; }
}
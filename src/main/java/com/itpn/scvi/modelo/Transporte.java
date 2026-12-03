package com.itpn.scvi.modelo;

public class Transporte {
    private int idTransporte;
    private String nombreChofer;
    private int capacidad;
    private int idCoordinacion;

    public Transporte() {}

    public int getIdTransporte() { return idTransporte; }
    public void setIdTransporte(int idTransporte) { this.idTransporte = idTransporte; }

    public String getNombreChofer() { return nombreChofer; }
    public void setNombreChofer(String nombreChofer) { this.nombreChofer = nombreChofer; }

    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }

    public int getIdCoordinacion() { return idCoordinacion; }
    public void setIdCoordinacion(int idCoordinacion) { this.idCoordinacion = idCoordinacion; }
}

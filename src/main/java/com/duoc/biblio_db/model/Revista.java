package com.duoc.biblio_db.model;

public class Revista extends MaterialBibliografico {

    private int numeroEdicion;
    private String periodicidad;

    public Revista() {
    }

    public Revista(String codigo, String titulo, String autor, int anioPublicacion, String estado, Miembro miembroAsignado, int numeroEdicion, String periodicidad) {
        super(codigo, titulo, autor, anioPublicacion, estado, miembroAsignado);
        this.numeroEdicion = numeroEdicion;
        this.periodicidad = periodicidad;
    }

    @Override
    public String getTipoMaterial() {
        return "REVISTA";
    }

    public int getNumeroEdicion() {
        return numeroEdicion;
    }

    public void setNumeroEdicion(int numeroEdicion) {
        this.numeroEdicion = numeroEdicion;
    }

    public String getPeriodicidad() {
        return periodicidad;
    }

    public void setPeriodicidad(String periodicidad) {
        this.periodicidad = periodicidad;
    }
}
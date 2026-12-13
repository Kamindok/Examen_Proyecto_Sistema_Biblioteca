package com.duoc.biblio_db.model;

public class Revista extends MaterialBibliografico {
    private int numeroEdicion;
    private Periodicidad periodicidad;

    public Revista( ){
        super();
    }

    public Revista(String codigo, String titulo, String autor, int anioPublicacion, EstadoMaterial estado, Miembro miembroAsignado, int numeroEdicion, Periodicidad periodicidad) {
        super(codigo, titulo, autor, anioPublicacion, estado, miembroAsignado);
        this.numeroEdicion = numeroEdicion;
        this.periodicidad = periodicidad;
    }

    @Override
    public String getTipoMaterial() {
        return "REVISTA";
    }

    @Override
    public String getDetalleEspecifico() {
        return "Edición N° " + numeroEdicion + " (" + periodicidad + ")";
    }

    public int getNumeroEdicion() { return numeroEdicion; }
    public void setNumeroEdicion(int numeroEdicion) { this.numeroEdicion = numeroEdicion; }

    public Periodicidad getPeriodicidad() { return periodicidad; }
    public void setPeriodicidad(Periodicidad periodicidad) { this.periodicidad = periodicidad; }
}
    


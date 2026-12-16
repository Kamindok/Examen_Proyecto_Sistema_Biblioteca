package com.duoc.biblio_db.model;

public class Revista extends MaterialBibliografico {

    private int numeroEdicion;
    private String periodicidad;

    public Revista() {
    }

    public Revista(String codigo, String titulo, String autor, int anioPublicacion, String estado, Miembro socioAsignado, int numeroEdicion, String periodicidad) {
        super(codigo, titulo, autor, anioPublicacion, estado, socioAsignado);
        this.numeroEdicion = numeroEdicion;
        this.periodicidad = periodicidad;
    }

    @Override
    public String getTipoMaterial() {
        return "REVISTA";
    }

    @Override
    public int calcularValorReferencia() {
        int valor = 2500;
        if (Periodicidad.TRIMESTRAL.equals(periodicidad)) {
            valor = valor + 1000;
        } else if (Periodicidad.MENSUAL.equals(periodicidad)) {
            valor = valor + 500;
        }
        return valor;
    }

    @Override
    public String generarFichaResumen() {
        return "Revista: " + getTitulo() + " (" + getCodigo() + ") - Ed. " + numeroEdicion + " (" + periodicidad + ") - Valor ref.: $" + calcularValorReferencia();
    }

    public int getNumeroEdicion() { return numeroEdicion; }
    public void setNumeroEdicion(int numeroEdicion) { this.numeroEdicion = numeroEdicion; }

    public String getPeriodicidad() { return periodicidad; }
    public void setPeriodicidad(String periodicidad) { this.periodicidad = periodicidad; }
}
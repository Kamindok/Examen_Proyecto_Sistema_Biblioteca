package com.duoc.biblio_db.model;

public abstract class MaterialBibliografico implements Catalogable {

    private String codigo;
    private String titulo;
    private String autor;
    private int anioPublicacion;
    private String estado;
    private Miembro miembroAsignado;

    public MaterialBibliografico() {
    }

    public MaterialBibliografico(String codigo, String titulo, String autor, int anioPublicacion, String estado, Miembro miembroAsignado) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.autor = autor;
        this.anioPublicacion = anioPublicacion;
        this.estado = estado;
        this.miembroAsignado = miembroAsignado;
    }

    public abstract String getTipoMaterial();


    public abstract int calcularValorReferencia();


    @Override
    public boolean puedeAvanzarEstado() {
        return !EstadoMaterial.RETIRADO.equals(this.estado);
    }

    public String getNombreMiembroAsignado() {
        if (miembroAsignado != null) {
            return miembroAsignado.getNombreCompleto() + " (" + miembroAsignado.getRut() + ")";
        }
        return "Disponible";
    }

    public String getCodigo() {
        return codigo;
    }
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getTitulo() {

        return titulo; }
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }



    public String getAutor() {
        return autor;
    }
    public void setAutor(String autor) {
        this.autor = autor;
    }

    public int getAnioPublicacion() {
        return anioPublicacion;
    }
    public void setAnioPublicacion(int anioPublicacion) {
        this.anioPublicacion = anioPublicacion;
    }

    public String getEstado() {
        return estado;
    }
    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Miembro getMiembroAsignado() {
        return miembroAsignado;
    }
    public void setMiembroAsignado(Miembro miembroAsignado) {
        this.miembroAsignado = miembroAsignado;
    }
    public int getValorReferencia() {
        return calcularValorReferencia();
    }

    @Override
    public String toString() {
        return codigo + " - " + titulo;
    }
}
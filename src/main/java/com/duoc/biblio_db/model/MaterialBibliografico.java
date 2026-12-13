package com.duoc.biblio_db.model;

import com.duoc.biblio_db.exception.ValidacionException;

public abstract class MaterialBibliografico {
    private String codigo;
    private String titulo;
    private String autor;
    private int anioPublicacion;
    private EstadoMaterial estado;
    private Miembro miembroAsignado;

    protected MaterialBibliografico() {
        this.estado = EstadoMaterial.DISPONIBLE;
    }

    protected MaterialBibliografico(String codigo, String titulo, String autor, int anioPublicacion,
                                    EstadoMaterial estado, Miembro miembroAsignado) {
        this.codigo = codigo;
        this.titulo = titulo;
        this.autor = autor;
        this.anioPublicacion = anioPublicacion;
        this.estado = (estado != null) ? estado : EstadoMaterial.DISPONIBLE;
        this.miembroAsignado = miembroAsignado;
    }

    public abstract String getTipoMaterial();
    public abstract String getDetalleEspecifico();

    public void avanzarEstado() throws ValidacionException {
        EstadoMaterial siguiente = this.estado.siguienteEstado();
        if (siguiente == null) {
            throw new ValidacionException("El material ya se encuentra en estado RETIRADO y no puede avanzar más.");
        }
        this.estado = siguiente;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getAutor() { return autor; }
    public void setAutor(String autor) { this.autor = autor; }

    public int getAnioPublicacion() { return anioPublicacion; }
    public void setAnioPublicacion(int anioPublicacion) { this.anioPublicacion = anioPublicacion; }

    public EstadoMaterial getEstado() { return estado; }
    public void setEstado(EstadoMaterial estado) { this.estado = estado; }

    public Miembro getMiembroAsignado() { return miembroAsignado; }
    public void setMiembroAsignado(Miembro miembroAsignado) { this.miembroAsignado = miembroAsignado; }

    public String getNombreMiembro() {
        return (miembroAsignado != null) ? miembroAsignado.getNombreCompleto() : "Sin asignar";
    }
}
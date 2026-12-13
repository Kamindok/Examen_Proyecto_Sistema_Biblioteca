package com.duoc.biblio_db.model;

public enum EstadoMaterial {
    DISPONIBLE("Disponible"),
    PRESTADO("Prestado"),
    EN_RESTAURACION("En Restauración"),
    RETIRADO("Retirado");

    private final String etiqueta;

    EstadoMaterial(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoMaterial siguienteEstado() {
        return switch (this) {
            case DISPONIBLE -> PRESTADO;
            case PRESTADO -> EN_RESTAURACION;
            case EN_RESTAURACION -> RETIRADO;
            case RETIRADO -> null;
        };
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
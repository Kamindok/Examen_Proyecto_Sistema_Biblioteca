package com.duoc.biblio_db.model;
// Obliga a que los modelos sepan generar su ficha y validar si avanzan de estado.

public interface Catalogable {
    String generarFichaResumen();
    boolean puedeAvanzarEstado();
}
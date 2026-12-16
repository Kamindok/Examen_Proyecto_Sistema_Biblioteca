package com.duoc.biblio_db.model;

public class Libro extends MaterialBibliografico {

    private String isbn;
    private int numeroPaginas;
    private String genero;

    public Libro() {
    }

    public Libro(String codigo, String titulo, String autor, int anioPublicacion, String estado, Miembro miembroAsignado, String isbn, int numeroPaginas, String genero) {
        super(codigo, titulo, autor, anioPublicacion, estado, miembroAsignado);
        this.isbn = isbn;
        this.numeroPaginas = numeroPaginas;
        this.genero = genero;
    }

    @Override
    public String getTipoMaterial() {
        return "LIBRO";
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public int getNumeroPaginas() {
        return numeroPaginas;
    }

    public void setNumeroPaginas(int numeroPaginas) {
        this.numeroPaginas = numeroPaginas;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }
}
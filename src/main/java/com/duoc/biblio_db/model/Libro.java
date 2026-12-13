package com.duoc.biblio_db.model;

public class Libro extends MaterialBibliografico {
    private String isbn;
    private int numeroPaginas;
    private GeneroLiterario genero;

    public Libro() {
        super();
    }

    public Libro(String codigo, String titulo, String autor, int anioPublicacion, EstadoMaterial estado, Miembro miembroAsignado, String isbn, int numeroPagina, GeneroLiterario genero) {
        super(codigo, titulo, autor, anioPublicacion, estado, miembroAsignado);
        this.isbn = isbn;
        this.numeroPaginas = numeroPagina;
        this.genero = genero;
    }

    @Override
    public String getTipoMaterial() {
        return "LIBRO";
    }
@Override
    public String getDetalleEspecifico() {
        return "ISBN: " + isbn + " | " + numeroPaginas + " págs. (" + genero + ")";
    }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public int getNumeroPaginas() { return numeroPaginas; }
    public void setNumeroPaginas(int numeroPaginas) { this.numeroPaginas = numeroPaginas; }

    public GeneroLiterario getGenero() { return genero; }
    public void setGenero(GeneroLiterario genero) { this.genero = genero; }
}

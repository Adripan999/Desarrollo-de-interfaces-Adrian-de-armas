package com.aula.biblioteca.modelo;

import java.time.Year;

/** Un libro del catálogo. */
public class Libro {

    private final String titulo;
    private final String autor;
    private final int anio;
    private final int paginas;
    private final String genero;
    private boolean disponible;

    public Libro(String titulo, String autor, int anio, int paginas,
                 String genero, boolean disponible) {
        this.titulo = titulo;
        this.autor = autor;
        this.anio = anio;
        this.paginas = paginas;
        this.genero = genero;
        this.disponible = disponible;
    }

    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public int getAnio() { return anio; }
    public int getPaginas() { return paginas; }
    public String getGenero() { return genero; }
    public boolean isDisponible() { return disponible; }
    
    

    /** @return false si el libro ya estaba prestado (no cambia nada) */
    public boolean prestar() {
        if (!disponible) return false;
        disponible = false;
        return true;
    }

    /** @return false si el libro ya estaba disponible (no cambia nada) */
    public boolean devolver() {
        if (disponible) return false;
        disponible = true;
        return true;
    }

    /** @return años desde su publicación */
    public int antiguedad() {
        return Year.now().getValue() - anio;
    }

    @Override
    public String toString() {
        return titulo + " — " + autor + " (" + anio + ")";
    }
}

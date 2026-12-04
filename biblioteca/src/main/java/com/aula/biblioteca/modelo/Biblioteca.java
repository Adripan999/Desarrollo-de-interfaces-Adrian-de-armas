package com.aula.biblioteca.modelo;

import java.util.Set;
import java.util.TreeSet;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/** Catálogo de la biblioteca. Los datos solo existen en memoria. */
public class Biblioteca {

    private final ObservableList<Libro> libros = FXCollections.observableArrayList();

    /** @return la lista observable de libros: avisa cuando se añade o se quita uno */
    public ObservableList<Libro> getLibros() {
        return libros;
    }

    /** @return false si es null o ya existe un libro con el mismo título y autor */
    public boolean agregar(Libro libro) {
        if (libro == null || existe(libro.getTitulo(), libro.getAutor())) {
            return false;
        }
        return libros.add(libro);
    }

    /** @return true si hay un libro con ese título y autor (sin distinguir mayúsculas) */
    public boolean existe(String titulo, String autor) {
        return libros.stream().anyMatch(l ->
                l.getTitulo().equalsIgnoreCase(titulo.trim())
                && l.getAutor().equalsIgnoreCase(autor.trim()));
    }

    public boolean eliminar(Libro libro) {
        return libros.remove(libro);
    }

    /** @return géneros sin repetir, en orden alfabético */
    public Set<String> generos() {
        Set<String> generos = new TreeSet<>();
        for (Libro libro : libros) {
            generos.add(libro.getGenero());
        }
        return generos;
    }

    /** @return un catálogo de ejemplo para arrancar la aplicación */
    public static Biblioteca conDatosDeEjemplo() {
        Biblioteca b = new Biblioteca();
        b.agregar(new Libro("El Quijote", "Miguel de Cervantes", 1605, 1250, "novela", true));
        b.agregar(new Libro("La casa de Bernarda Alba", "Federico García Lorca", 1945, 120, "teatro", false));
        b.agregar(new Libro("Niebla", "Miguel de Unamuno", 1914, 280, "novela", true));
        // M1: completado hasta 12 libros, 4 géneros y 4 libros prestados
        b.agregar(new Libro("Rimas y leyendas", "Gustavo Adolfo Bécquer", 1871, 220, "poesía", true));
        b.agregar(new Libro("Fortunata y Jacinta", "Benito Pérez Galdós", 1887, 1100, "novela", false));
        b.agregar(new Libro("La Regenta", "Leopoldo Alas «Clarín»", 1885, 900, "novela", true));
        b.agregar(new Libro("Bodas de sangre", "Federico García Lorca", 1933, 110, "teatro", true));
        b.agregar(new Libro("Campos de Castilla", "Antonio Machado", 1912, 180, "poesía", false));
        b.agregar(new Libro("Luces de bohemia", "Ramón del Valle-Inclán", 1920, 160, "teatro", true));
        b.agregar(new Libro("En torno al casticismo", "Miguel de Unamuno", 1895, 190, "ensayo", true));
        b.agregar(new Libro("La familia de Pascual Duarte", "Camilo José Cela", 1942, 200, "novela", true));
        b.agregar(new Libro("Romancero gitano", "Federico García Lorca", 1928, 130, "poesía", false));
        return b;
    }
}

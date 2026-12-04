package com.aula.biblioteca.controlador;

import com.aula.biblioteca.modelo.Biblioteca;
import com.aula.biblioteca.modelo.Libro;
import com.aula.biblioteca.vista.VistaNuevoLibro;
import java.util.Optional;

/**
 * Controlador del diálogo «Nuevo libro». Valida los datos y, si son correctos,
 * guarda el libro creado para que el controlador principal lo recoja (regla A5).
 */
public class ControladorNuevoLibro {

    private final Biblioteca modelo;
    private final VistaNuevoLibro vista;
    private Libro resultado;

    /**
     * Crea el controlador y registra los eventos del diálogo.
     *
     * @param modelo catálogo, para comprobar duplicados y géneros existentes
     * @param vista vista del diálogo
     */
    public ControladorNuevoLibro(Biblioteca modelo, VistaNuevoLibro vista) {
        this.modelo = modelo;
        this.vista = vista;
        registrarEventosBotones();
    }

    /** E6: eventos de los botones Guardar y Cancelar. */
    private void registrarEventosBotones() {
        vista.getBtnGuardar().setOnAction(e -> guardar());
        vista.getBtnCancelar().setOnAction(e -> cancelar());
    }

    /**
     * Muestra el diálogo modal y espera a que se cierre.
     *
     * @return el libro creado, o vacío si el usuario canceló o cerró la ventana
     */
    public Optional<Libro> mostrarYEsperar() {
        vista.mostrarYEsperar();
        return Optional.ofNullable(resultado);
    }

    /** Valida el formulario; si todo es correcto crea el libro y cierra el diálogo. */
    private void guardar() {
        vista.confirmarEdicion();
        String titulo = vista.getTxtTitulo().getText().trim();
        String autor = vista.getTxtAutor().getText().trim();
        String genero = vista.getGenero().trim();
        Integer anio = vista.getSpnAnio().getValue();
        Integer paginas = vista.getSpnPaginas().getValue();

        String error = validar(titulo, autor, genero, anio, paginas);
        if (error != null) {
            vista.mostrarAviso(error);
            return;
        }
        resultado = new Libro(titulo, autor, anio, paginas, normalizarGenero(genero), true);
        vista.cerrar();
    }

    /** Cierra el diálogo sin crear ningún libro. */
    private void cancelar() {
        resultado = null;
        vista.cerrar();
    }

    /** @return el mensaje del primer error encontrado, o null si los datos son correctos */
    private String validar(String titulo, String autor, String genero, Integer anio, Integer paginas) {
        if (titulo.isEmpty()) {
            return "Falta el título. Escríbelo para poder guardar.";
        }
        if (autor.isEmpty()) {
            return "Falta el autor. Escríbelo para poder guardar.";
        }
        if (genero.isEmpty()) {
            return "Falta el género. Elige uno de la lista o escribe uno nuevo.";
        }
        if (anio == null || anio < VistaNuevoLibro.MIN_ANIO || anio > VistaNuevoLibro.MAX_ANIO) {
            return "El año no es válido. Escribe un año entre " + VistaNuevoLibro.MIN_ANIO + " y " + VistaNuevoLibro.MAX_ANIO + ".";
        }
        if (paginas == null || paginas < VistaNuevoLibro.MIN_PAGINAS || paginas > VistaNuevoLibro.MAX_PAGINAS) {
            return "El número de páginas no es válido. Escribe un número entre " + VistaNuevoLibro.MIN_PAGINAS + " y " + VistaNuevoLibro.MAX_PAGINAS + ".";
        }
        if (modelo.existe(titulo, autor)) {
            return "Ya existe un libro con ese título y autor. Cambia alguno de los dos para poder guardar.";
        }
        return null;
    }

    /** Reutiliza la escritura de un género que ya existe; si es nuevo, lo guarda en minúsculas. */
    private String normalizarGenero(String genero) {
        for (String existente : modelo.generos()) {
            if (existente.equalsIgnoreCase(genero)) {
                return existente;
            }
        }
        return genero.toLowerCase();
    }
}

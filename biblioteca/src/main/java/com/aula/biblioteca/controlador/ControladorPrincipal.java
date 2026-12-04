package com.aula.biblioteca.controlador;

import com.aula.biblioteca.modelo.Biblioteca;
import com.aula.biblioteca.modelo.Libro;
import com.aula.biblioteca.vista.VistaNuevoLibro;
import com.aula.biblioteca.vista.VistaPrincipal;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Optional;
import javafx.collections.transformation.FilteredList;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

/**
 * Controlador de la ventana principal. Registra todos los eventos y listeners,
 * llama al modelo y actualiza la vista. No crea ni coloca controles.
 */
public class ControladorPrincipal {

    private final Biblioteca modelo;
    private final VistaPrincipal vista;
    private final Stage stage;
    private final FilteredList<Libro> filtrados;       // regla A3

    /**
     * Conecta el modelo con la vista y registra todos los eventos (regla A2).
     *
     * @param modelo catálogo de libros
     * @param vista ventana principal
     * @param stage ventana de la aplicación (para el cierre y para abrir diálogos)
     */
    public ControladorPrincipal(Biblioteca modelo, VistaPrincipal vista, Stage stage) {
        this.modelo = modelo;
        this.vista = vista;
        this.stage = stage;

        filtrados = new FilteredList<>(modelo.getLibros());
        vista.getLista().setItems(filtrados);
        vista.cargarGeneros(modelo.generos());

        registrarEventosFiltros();
        registrarEventosSeleccion();
        registrarEventosAcciones();
        registrarEventosVentana();

        actualizarLista();
        actualizarSeleccion();
        vista.mostrarMensaje("Catálogo cargado: " + modelo.getLibros().size() + " libros.");
    }

    /** E1 y E2: cambios en la búsqueda, el género y la disponibilidad. */
    private void registrarEventosFiltros() {
        // E1 (cambio de estado): el texto cambia con cada tecla, sin pulsar nada
        vista.getTxtBusqueda().textProperty().addListener((obs, anterior, nuevo) -> actualizarLista());
        // E2 (evento): el ComboBox lanza onAction al elegir un valor
        vista.getCmbGenero().setOnAction(e -> actualizarLista());
        // E2 (cambio de estado): cambia el RadioButton marcado del grupo
        vista.getGrupoDisponibilidad().selectedToggleProperty()
                .addListener((obs, anterior, nuevo) -> actualizarLista());
    }

    /** E3: cambio de la fila seleccionada en la lista. */
    private void registrarEventosSeleccion() {
        vista.getLista().getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, nuevo) -> actualizarSeleccion());
    }

    /** E4, E5, E6 y E7: opciones de los menús. */
    private void registrarEventosAcciones() {
        vista.getItemPrestar().setOnAction(e -> prestarSeleccionado());
        vista.getItemDevolver().setOnAction(e -> devolverSeleccionado());
        vista.getItemEliminar().setOnAction(e -> eliminarSeleccionado());
        vista.getItemNuevo().setOnAction(e -> abrirDialogoNuevoLibro());
        vista.getItemSalir().setOnAction(e -> salir());
        vista.getItemAcercaDe().setOnAction(e -> vista.mostrarAcercaDe());
    }

    /** E7: botón de cerrar de la ventana. */
    private void registrarEventosVentana() {
        stage.setOnCloseRequest(this::cerrarVentana);
    }

    /** Vuelve a aplicar búsqueda + género + disponibilidad y actualiza el contador. */
    private void actualizarLista() {
        filtrados.setPredicate(this::cumpleFiltros);
        vista.mostrarContador(filtrados.size(), modelo.getLibros().size());
    }

    /** @return true si el libro pasa los tres filtros a la vez */
    private boolean cumpleFiltros(Libro libro) {
        return cumpleBusqueda(libro) && cumpleGenero(libro) && cumpleDisponibilidad(libro);
    }

    private boolean cumpleBusqueda(Libro libro) {
        String texto = normalizar(vista.getTxtBusqueda().getText());
        return texto.isEmpty()
                || normalizar(libro.getTitulo()).contains(texto)
                || normalizar(libro.getAutor()).contains(texto);
    }

    private boolean cumpleGenero(Libro libro) {
        String genero = vista.getCmbGenero().getValue();
        return genero == null
                || VistaPrincipal.GENERO_TODOS.equals(genero)
                || libro.getGenero().equalsIgnoreCase(genero);
    }

    private boolean cumpleDisponibilidad(Libro libro) {
        if (vista.getRbDisponibles().isSelected()) {
            return libro.isDisponible();
        }
        if (vista.getRbPrestados().isSelected()) {
            return !libro.isDisponible();
        }
        return true;
    }

    /** Pasa a minúsculas y quita tildes, para que «garcia» encuentre «García». */
    private String normalizar(String texto) {
        String sinTildes = Normalizer.normalize(texto.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinTildes.toLowerCase(Locale.ROOT);
    }

    /** @return el libro seleccionado, o null si no hay selección */
    private Libro seleccionado() {
        return vista.getLista().getSelectionModel().getSelectedItem();
    }

    /** E3: muestra la ficha del libro seleccionado y habilita las acciones posibles. */
    private void actualizarSeleccion() {
        Libro libro = seleccionado();
        boolean hayLibro = libro != null;
        vista.mostrarFicha(libro);
        vista.habilitarAcciones(hayLibro && libro.isDisponible(),
                hayLibro && !libro.isDisponible(),
                hayLibro);
    }

    /** E4: presta el libro seleccionado. */
    private void prestarSeleccionado() {
        Libro libro = seleccionado();
        if (libro == null) {
            return;
        }
        if (libro.prestar()) {
            vista.mostrarMensaje("«" + libro.getTitulo() + "» prestado. Para devolverlo usa Libro → Devolver.");
        } else {
            vista.mostrarMensaje("No se ha podido prestar «" + libro.getTitulo() + "»: ya estaba prestado.");
        }
        refrescarTrasCambioDeEstado();
    }

    /** E4: devuelve el libro seleccionado. */
    private void devolverSeleccionado() {
        Libro libro = seleccionado();
        if (libro == null) {
            return;
        }
        if (libro.devolver()) {
            vista.mostrarMensaje("«" + libro.getTitulo() + "» devuelto. Ya se puede volver a prestar.");
        } else {
            vista.mostrarMensaje("No se ha podido devolver «" + libro.getTitulo() + "»: ya estaba disponible.");
        }
        refrescarTrasCambioDeEstado();
    }

    /**
     * Prestar y devolver solo cambian un atributo del libro: ni la FilteredList ni el
     * listener de selección se enteran, así que se actualiza todo a mano.
     */
    private void refrescarTrasCambioDeEstado() {
        actualizarLista();
        actualizarSeleccion();
        vista.getLista().refresh();
    }

    /** E5: elimina el libro seleccionado solo si el usuario lo confirma. */
    private void eliminarSeleccionado() {
        Libro libro = seleccionado();
        if (libro == null) {
            return;
        }
        boolean acepta = vista.confirmar("Eliminar libro",
                "¿Quieres eliminar «" + libro.getTitulo() + "»? Esta acción no se puede deshacer.",
                "Eliminar");
        if (!acepta) {
            vista.mostrarMensaje("Eliminación cancelada. El libro sigue en el catálogo.");
            return;
        }
        modelo.eliminar(libro);
        vista.cargarGeneros(modelo.generos());
        actualizarLista();
        actualizarSeleccion();
        vista.mostrarMensaje("«" + libro.getTitulo() + "» eliminado del catálogo.");
    }

    /** E6: abre el diálogo modal y, si devuelve un libro, lo añade y lo selecciona. */
    private void abrirDialogoNuevoLibro() {
        VistaNuevoLibro vistaDialogo = new VistaNuevoLibro(stage, modelo.generos());
        ControladorNuevoLibro controlador = new ControladorNuevoLibro(modelo, vistaDialogo);
        Optional<Libro> resultado = controlador.mostrarYEsperar();

        if (resultado.isEmpty()) {
            vista.mostrarMensaje("Nuevo libro cancelado. No se ha añadido nada.");
            return;
        }
        anadirYSeleccionar(resultado.get());
    }

    /** Añade el libro al modelo, actualiza los géneros y deja el libro seleccionado. */
    private void anadirYSeleccionar(Libro libro) {
        if (!modelo.agregar(libro)) {
            vista.mostrarMensaje("No se ha añadido «" + libro.getTitulo() + "»: ya existía en el catálogo.");
            return;
        }
        vista.cargarGeneros(modelo.generos());
        actualizarLista();
        if (!filtrados.contains(libro)) {
            limpiarFiltros();
        }
        vista.getLista().getSelectionModel().select(libro);
        vista.getLista().scrollTo(libro);
        vista.mostrarMensaje("«" + libro.getTitulo() + "» añadido al catálogo.");
    }

    private void limpiarFiltros() {
        vista.getTxtBusqueda().clear();
        vista.getCmbGenero().setValue(VistaPrincipal.GENERO_TODOS);
        vista.getRbTodos().setSelected(true);
        actualizarLista();
    }

    /** E7: Archivo → Salir y Ctrl+Q. Cierra solo si el usuario confirma. */
    private void salir() {
        if (confirmarSalida()) {
            stage.close();
        }
    }

    /**
     * E7: botón de cerrar de la ventana. Usa el mismo método de confirmación que Salir.
     *
     * @param evento evento de cierre; se consume si el usuario cancela
     */
    private void cerrarVentana(WindowEvent evento) {
        if (!confirmarSalida()) {
            evento.consume();
        }
    }

    /** @return true si el usuario confirma que quiere salir */
    private boolean confirmarSalida() {
        boolean sale = vista.confirmar("Salir de la aplicación",
                "Los datos no se guardan: al salir se perderán los libros añadidos y los préstamos realizados. ¿Quieres salir?",
                "Salir");
        if (!sale) {
            vista.mostrarMensaje("Salida cancelada. Puedes seguir trabajando.");
        }
        return sale;
    }
}

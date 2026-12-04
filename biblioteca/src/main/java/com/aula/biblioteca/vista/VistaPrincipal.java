package com.aula.biblioteca.vista;

import com.aula.biblioteca.modelo.Libro;
import java.util.Collection;
import java.util.Optional;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioButton;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Vista de la ventana principal. Solo construye y coloca los controles y ofrece
 * métodos para mostrar datos. No registra eventos ni llama al modelo.
 *
 * <p>Zonas del BorderPane: menú (arriba), filtros (izquierda), lista (centro),
 * ficha (derecha) y barra de estado (abajo).</p>
 */
public final class VistaPrincipal {

    /** Texto de la opción que no filtra por género. */
    public static final String GENERO_TODOS = "Todos";

    private static final Color COLOR_DISPONIBLE = Color.web("#1b7a2e");
    private static final Color COLOR_PRESTADO = Color.web("#b3261e");

    private final BorderPane raiz = new BorderPane();

    private MenuItem itemNuevo;
    private MenuItem itemSalir;
    private MenuItem itemPrestar;
    private MenuItem itemDevolver;
    private MenuItem itemAcercaDe;
    private MenuItem itemEliminar;
    private TextField txtBusqueda;
    private ComboBox<String> cmbGenero;
    private RadioButton rbTodos;
    private RadioButton rbDisponibles;
    private RadioButton rbPrestados;
    private ToggleGroup grupoDisponibilidad;
    private ListView<Libro> lista;
    private Label lblContador;
    private Label lblSinSeleccion;
    private GridPane gridFicha;
    private Label lblTitulo;
    private Label lblAutor;
    private Label lblAnio;
    private Label lblPaginas;
    private Label lblGenero;
    private Label lblEstadoLibro;
    private Label lblMensaje;

    /** Construye la ventana completa, sin eventos. */
    public VistaPrincipal() {
        raiz.setTop(crearMenu());
        raiz.setLeft(crearFiltros());
        raiz.setCenter(crearLista());
        raiz.setRight(crearFicha());
        raiz.setBottom(crearBarraEstado());
        mostrarFicha(null);
    }

    /** Menú principal: Archivo, Libro y Ayuda (estándar: Archivo primero, Ayuda último). */
    private MenuBar crearMenu() {
        itemNuevo = new MenuItem("Nuevo libro…");
        itemNuevo.setAccelerator(new KeyCodeCombination(KeyCode.N, KeyCombination.SHORTCUT_DOWN));
        itemSalir = new MenuItem("Salir");
        itemSalir.setAccelerator(new KeyCodeCombination(KeyCode.Q, KeyCombination.SHORTCUT_DOWN));
        Menu menuArchivo = new Menu("Archivo");
        menuArchivo.getItems().addAll(itemNuevo, new SeparatorMenuItem(), itemSalir);

        itemPrestar = new MenuItem("Prestar");
        itemDevolver = new MenuItem("Devolver");
        itemPrestar.setDisable(true);
        itemDevolver.setDisable(true);
        Menu menuLibro = new Menu("Libro");
        menuLibro.getItems().addAll(itemPrestar, itemDevolver);

        itemAcercaDe = new MenuItem("Acerca de");
        Menu menuAyuda = new Menu("Ayuda");
        menuAyuda.getItems().add(itemAcercaDe);

        return new MenuBar(menuArchivo, menuLibro, menuAyuda);
    }

    /** Zona izquierda: búsqueda, género y disponibilidad. */
    private VBox crearFiltros() {
        Label titulo = new Label("Filtros");
        titulo.setFont(Font.font(null, FontWeight.BOLD, 14));

        txtBusqueda = new TextField();
        txtBusqueda.setPromptText("Título o autor");
        txtBusqueda.setTooltip(new Tooltip("Escribe parte del título o del autor"));

        cmbGenero = new ComboBox<>();
        cmbGenero.getItems().add(GENERO_TODOS);
        cmbGenero.setValue(GENERO_TODOS);
        cmbGenero.setMaxWidth(Double.MAX_VALUE);
        cmbGenero.setTooltip(new Tooltip("Muestra solo los libros de un género"));

        grupoDisponibilidad = new ToggleGroup();
        rbTodos = new RadioButton("Todos");
        rbDisponibles = new RadioButton("Disponibles");
        rbPrestados = new RadioButton("Prestados");
        rbTodos.setToggleGroup(grupoDisponibilidad);
        rbDisponibles.setToggleGroup(grupoDisponibilidad);
        rbPrestados.setToggleGroup(grupoDisponibilidad);
        rbTodos.setSelected(true);

        VBox caja = new VBox(8,
                titulo,
                new Label("Búsqueda"), txtBusqueda,
                new Label("Género"), cmbGenero,
                new Label("Disponibilidad"), rbTodos, rbDisponibles, rbPrestados);
        caja.setPadding(new Insets(12));
        caja.setPrefWidth(200);
        return caja;
    }

    /** Zona central: lista de libros con menú contextual y contador. */
    private VBox crearLista() {
        lista = new ListView<>();
        VBox.setVgrow(lista, Priority.ALWAYS);

        itemEliminar = new MenuItem("Eliminar");
        itemEliminar.setDisable(true);
        lista.setContextMenu(new ContextMenu(itemEliminar));

        lblContador = new Label();
        VBox caja = new VBox(6, lista, lblContador);
        caja.setPadding(new Insets(12, 6, 12, 6));
        return caja;
    }

    /** Zona derecha: ficha del libro seleccionado y texto de ayuda. */
    private VBox crearFicha() {
        Label titulo = new Label("Ficha del libro");
        titulo.setFont(Font.font(null, FontWeight.BOLD, 14));

        lblSinSeleccion = new Label("Selecciona un libro");
        lblTitulo = crearValor();
        lblAutor = crearValor();
        lblAnio = crearValor();
        lblPaginas = crearValor();
        lblGenero = crearValor();
        lblEstadoLibro = crearValor();
        lblEstadoLibro.setFont(Font.font(null, FontWeight.BOLD, 12));

        gridFicha = new GridPane();
        gridFicha.setHgap(8);
        gridFicha.setVgap(6);
        ColumnConstraints colEtiquetas = new ColumnConstraints();
        ColumnConstraints colValores = new ColumnConstraints();
        colValores.setHgrow(Priority.ALWAYS);
        gridFicha.getColumnConstraints().addAll(colEtiquetas, colValores);
        anadirFila(0, "Título:", lblTitulo);
        anadirFila(1, "Autor:", lblAutor);
        anadirFila(2, "Año:", lblAnio);
        anadirFila(3, "Páginas:", lblPaginas);
        anadirFila(4, "Género:", lblGenero);
        anadirFila(5, "Estado:", lblEstadoLibro);

        Label ayuda = new Label("Prestar y devolver están en el menú Libro. "
                + "Eliminar está en el menú contextual (clic derecho sobre la lista).");
        ayuda.setWrapText(true);
        ayuda.setTextFill(Color.GRAY);

        VBox caja = new VBox(12, titulo, lblSinSeleccion, gridFicha, ayuda);
        caja.setPadding(new Insets(12));
        caja.setPrefWidth(240);
        return caja;
    }

    /** Barra de estado con el mensaje de la última operación. */
    private HBox crearBarraEstado() {
        lblMensaje = new Label("Listo.");
        HBox barra = new HBox(lblMensaje);
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.setPadding(new Insets(4, 12, 4, 12));
        barra.setBackground(new Background(
                new BackgroundFill(Color.web("#eeeeee"), CornerRadii.EMPTY, Insets.EMPTY)));
        return barra;
    }

    private Label crearValor() {
        Label etiqueta = new Label();
        etiqueta.setWrapText(true);
        return etiqueta;
    }

    private void anadirFila(int fila, String texto, Label valor) {
        Label etiqueta = new Label(texto);
        etiqueta.setFont(Font.font(null, FontWeight.BOLD, 12));
        gridFicha.add(etiqueta, 0, fila);
        gridFicha.add(valor, 1, fila);
    }
    
    /**
     * Muestra la ficha de un libro. Sin libro, muestra «Selecciona un libro».
     *
     * @param libro libro seleccionado, o null si no hay selección
     */
    public void mostrarFicha(Libro libro) {
        boolean hayLibro = libro != null;
        lblSinSeleccion.setVisible(!hayLibro);
        lblSinSeleccion.setManaged(!hayLibro);
        gridFicha.setVisible(hayLibro);
        gridFicha.setManaged(hayLibro);
        if (!hayLibro) {
            return;
        }
        lblTitulo.setText(libro.getTitulo());
        lblAutor.setText(libro.getAutor());
        lblAnio.setText(String.valueOf(libro.getAnio()));
        lblPaginas.setText(String.valueOf(libro.getPaginas()));
        lblGenero.setText(libro.getGenero());
        lblEstadoLibro.setText(libro.isDisponible() ? "Disponible" : "Prestado");
        lblEstadoLibro.setTextFill(libro.isDisponible() ? COLOR_DISPONIBLE : COLOR_PRESTADO);
    }

    /**
     * Actualiza el texto «Mostrando X de Y libros».
     *
     * @param mostrados libros que pasan los filtros
     * @param total libros del catálogo
     */
    public void mostrarContador(int mostrados, int total) {
        lblContador.setText("Mostrando " + mostrados + " de " + total + " libros");
    }

    /**
     * Muestra un mensaje en la barra de estado.
     *
     * @param texto mensaje de la última operación
     */
    public void mostrarMensaje(String texto) {
        lblMensaje.setText(texto);
    }

    /**
     * Rellena el ComboBox de género con «Todos» y los géneros indicados.
     * Conserva la selección actual si sigue existiendo.
     *
     * @param generos géneros del catálogo
     */
    public void cargarGeneros(Collection<String> generos) {
        String seleccionado = cmbGenero.getValue();
        cmbGenero.getItems().clear();
        cmbGenero.getItems().add(GENERO_TODOS);
        cmbGenero.getItems().addAll(generos);
        cmbGenero.setValue(cmbGenero.getItems().contains(seleccionado) ? seleccionado : GENERO_TODOS);
    }

    /**
     * Habilita o deshabilita las acciones sobre el libro seleccionado.
     *
     * @param prestar true si Prestar debe poder usarse
     * @param devolver true si Devolver debe poder usarse
     * @param eliminar true si Eliminar debe poder usarse
     */
    public void habilitarAcciones(boolean prestar, boolean devolver, boolean eliminar) {
        itemPrestar.setDisable(!prestar);
        itemDevolver.setDisable(!devolver);
        itemEliminar.setDisable(!eliminar);
    }

    /**
     * Pide una confirmación al usuario con un Alert de tipo CONFIRMATION.
     *
     * @param titulo título del aviso, que nombra la acción
     * @param mensaje pregunta que se hace al usuario
     * @param textoAceptar texto del botón que confirma la acción
     * @return true si el usuario acepta; false si cancela o cierra el aviso
     */
    public boolean confirmar(String titulo, String mensaje, String textoAceptar) {
        ButtonType aceptar = new ButtonType(textoAceptar, ButtonData.OK_DONE);
        ButtonType cancelar = new ButtonType("Cancelar", ButtonData.CANCEL_CLOSE);
        Alert aviso = new Alert(AlertType.CONFIRMATION, mensaje, aceptar, cancelar);
        aviso.setTitle(titulo);
        aviso.setHeaderText(null);
        aviso.initOwner(raiz.getScene().getWindow());
        Optional<ButtonType> respuesta = aviso.showAndWait();
        return respuesta.isPresent() && respuesta.get() == aceptar;
    }

    /** Muestra el aviso informativo «Acerca de» (Alert de tipo INFORMATION). */
    public void mostrarAcercaDe() {
        Alert aviso = new Alert(AlertType.INFORMATION,
                "Biblioteca 1.0\nProyecto de Desarrollo de Interfaces (2.º DAM).\n Creado por Adrián de Armas Peña");
        aviso.setTitle("Acerca de Biblioteca");
        aviso.setHeaderText(null);
        aviso.initOwner(raiz.getScene().getWindow());
        aviso.showAndWait();
    }

    /** @return la raíz de la escena (BorderPane) */
    public BorderPane getRaiz() { return raiz; }

    /** @return la lista de libros */
    public ListView<Libro> getLista() { return lista; }

    /** @return el campo de búsqueda */
    public TextField getTxtBusqueda() { return txtBusqueda; }

    /** @return el ComboBox de género */
    public ComboBox<String> getCmbGenero() { return cmbGenero; }

    /** @return el grupo de los tres RadioButton de disponibilidad */
    public ToggleGroup getGrupoDisponibilidad() { return grupoDisponibilidad; }

    /** @return el RadioButton «Todos» */
    public RadioButton getRbTodos() { return rbTodos; }

    /** @return el RadioButton «Disponibles» */
    public RadioButton getRbDisponibles() { return rbDisponibles; }

    /** @return el RadioButton «Prestados» */
    public RadioButton getRbPrestados() { return rbPrestados; }

    /** @return la opción Archivo → Nuevo libro… */
    public MenuItem getItemNuevo() { return itemNuevo; }

    /** @return la opción Archivo → Salir */
    public MenuItem getItemSalir() { return itemSalir; }

    /** @return la opción Libro → Prestar */
    public MenuItem getItemPrestar() { return itemPrestar; }

    /** @return la opción Libro → Devolver */
    public MenuItem getItemDevolver() { return itemDevolver; }

    /** @return la opción Ayuda → Acerca de */
    public MenuItem getItemAcercaDe() { return itemAcercaDe; }

    /** @return la opción Eliminar del menú contextual */
    public MenuItem getItemEliminar() { return itemEliminar; }
}

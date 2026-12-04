package com.aula.biblioteca.vista;

import java.time.Year;
import java.util.Collection;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory.IntegerSpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

/**
 * Vista del diálogo «Nuevo libro»: una ventana modal con el formulario.
 * No registra eventos ni llama al modelo.
 */
public class VistaNuevoLibro {

    /** Año mínimo admitido. */
    public static final int MIN_ANIO = 1;
    /** Año máximo admitido: el año actual. */
    public static final int MAX_ANIO = Year.now().getValue();
    /** Número mínimo de páginas. */
    public static final int MIN_PAGINAS = 1;
    /** Número máximo de páginas. */
    public static final int MAX_PAGINAS = 10000;

    private final Stage ventana = new Stage();
    private TextField txtTitulo;
    private TextField txtAutor;
    private Spinner<Integer> spnAnio;
    private Spinner<Integer> spnPaginas;
    private ComboBox<String> cmbGenero;
    private Button btnGuardar;
    private Button btnCancelar;

    /**
     * Construye el diálogo, que será modal respecto a la ventana propietaria.
     *
     * @param propietario ventana principal de la aplicación
     * @param generos géneros que se ofrecen en el ComboBox
     */
    public VistaNuevoLibro(Window propietario, Collection<String> generos) {
        ventana.initModality(Modality.APPLICATION_MODAL);
        ventana.initOwner(propietario);
        ventana.setTitle("Nuevo libro");
        ventana.setResizable(false);

        VBox raiz = new VBox(16, crearFormulario(generos), crearBotones());
        raiz.setPadding(new Insets(16));
        ventana.setScene(new Scene(raiz));
    }

    /** Formulario: título, autor, año, páginas y género. */
    private GridPane crearFormulario(Collection<String> generos) {
        txtTitulo = new TextField();
        txtTitulo.setPromptText("Título del libro");
        txtAutor = new TextField();
        txtAutor.setPromptText("Nombre del autor");

        spnAnio = crearSpinner(MIN_ANIO, MAX_ANIO, 2000, 4);
        spnAnio.setTooltip(new Tooltip("Año de publicación"));
        spnPaginas = crearSpinner(MIN_PAGINAS, MAX_PAGINAS, 200, 5);
        spnPaginas.setTooltip(new Tooltip("Número de páginas"));

        cmbGenero = new ComboBox<>();
        cmbGenero.getItems().addAll(generos);
        cmbGenero.setEditable(true);
        cmbGenero.setPromptText("Elige o escribe un género");
        cmbGenero.setMaxWidth(Double.MAX_VALUE);
        cmbGenero.setTooltip(new Tooltip("Elige un género de la lista o escribe uno nuevo"));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        ColumnConstraints colEtiquetas = new ColumnConstraints();
        ColumnConstraints colCampos = new ColumnConstraints(260);
        colCampos.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(colEtiquetas, colCampos);
        grid.addRow(0, new Label("Título:"), txtTitulo);
        grid.addRow(1, new Label("Autor:"), txtAutor);
        grid.addRow(2, new Label("Año:"), spnAnio);
        grid.addRow(3, new Label("Páginas:"), spnPaginas);
        grid.addRow(4, new Label("Género:"), cmbGenero);
        return grid;
    }

    /** Botones Guardar (por defecto, Enter) y Cancelar (de cancelación, Escape). */
    private HBox crearBotones() {
        btnGuardar = new Button("Guardar");
        btnGuardar.setDefaultButton(true);
        btnCancelar = new Button("Cancelar");
        btnCancelar.setCancelButton(true);
        HBox botones = new HBox(10, btnGuardar, btnCancelar);
        botones.setAlignment(Pos.CENTER_RIGHT);
        return botones;
    }

    /**
     * Spinner editable que solo admite dígitos. Si el usuario deja el campo vacío,
     * al confirmar vuelve al último valor válido (así nunca hay un valor null).
     */
    private Spinner<Integer> crearSpinner(int minimo, int maximo, int inicial, int maxDigitos) {
        IntegerSpinnerValueFactory fabrica = new IntegerSpinnerValueFactory(minimo, maximo, inicial);
        fabrica.setConverter(new ConversorEntero(fabrica));
        Spinner<Integer> spinner = new Spinner<>(fabrica);
        spinner.setEditable(true);
        spinner.setPrefWidth(120);
        String patron = "\\d{0," + maxDigitos + "}";
        spinner.getEditor().setTextFormatter(
                new TextFormatter<String>(cambio -> cambio.getControlNewText().matches(patron) ? cambio : null));
        return spinner;
    }

    /** Convierte el texto del Spinner en número; un texto vacío conserva el valor actual. */
    private static class ConversorEntero extends StringConverter<Integer> {
        private final IntegerSpinnerValueFactory fabrica;

        ConversorEntero(IntegerSpinnerValueFactory fabrica) {
            this.fabrica = fabrica;
        }

        @Override
        public String toString(Integer valor) {
            return valor == null ? "" : valor.toString();
        }

        @Override
        public Integer fromString(String texto) {
            if (texto == null || texto.isBlank()) {
                return fabrica.getValue();
            }
            return Integer.valueOf(texto.trim());
        }
    }

    /** Muestra el diálogo y espera a que se cierre (ventana modal). */
    public void mostrarYEsperar() {
        ventana.showAndWait();
    }

    /** Cierra el diálogo. */
    public void cerrar() {
        ventana.close();
    }

    /**
     * Muestra un aviso de validación (Alert de tipo WARNING).
     *
     * @param mensaje qué ha pasado y qué debe hacer el usuario
     */
    public void mostrarAviso(String mensaje) {
        Alert aviso = new Alert(AlertType.WARNING, mensaje);
        aviso.setTitle("Nuevo libro");
        aviso.setHeaderText(null);
        aviso.initOwner(ventana);
        aviso.showAndWait();
    }

    /** Vuelca en los Spinner lo que el usuario haya escrito a mano y aún no se ha confirmado. */
    public void confirmarEdicion() {
        confirmar(spnAnio);
        confirmar(spnPaginas);
    }

    private void confirmar(Spinner<Integer> spinner) {
        spinner.increment(0);
        spinner.getEditor().setText(String.valueOf(spinner.getValue()));
    }

    /** Lleva el foco al campo del título. */
    public void enfocarTitulo() {
        txtTitulo.requestFocus();
    }

    /** @return el campo de texto del título */
    public TextField getTxtTitulo() { return txtTitulo; }

    /** @return el campo de texto del autor */
    public TextField getTxtAutor() { return txtAutor; }

    /** @return el Spinner del año (su valor puede ser null si está vacío) */
    public Spinner<Integer> getSpnAnio() { return spnAnio; }

    /** @return el Spinner de las páginas (su valor puede ser null si está vacío) */
    public Spinner<Integer> getSpnPaginas() { return spnPaginas; }

    /** @return el texto del género, tanto si se ha elegido como si se ha escrito */
    public String getGenero() {
        String texto = cmbGenero.getEditor().getText();
        return texto == null ? "" : texto;
    }

    /** @return el botón Guardar */
    public Button getBtnGuardar() { return btnGuardar; }

    /** @return el botón Cancelar */
    public Button getBtnCancelar() { return btnCancelar; }
}

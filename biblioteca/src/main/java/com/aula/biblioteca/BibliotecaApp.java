package com.aula.biblioteca;

import com.aula.biblioteca.controlador.ControladorPrincipal;
import com.aula.biblioteca.modelo.Biblioteca;
import com.aula.biblioteca.vista.VistaPrincipal;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Clase de arranque (regla A1): solo crea el modelo, la vista y el controlador,
 * los conecta y muestra la ventana.
 */
public class BibliotecaApp extends Application {

    @Override
    public void start(Stage stage) {
        Biblioteca modelo = Biblioteca.conDatosDeEjemplo();
        VistaPrincipal vista = new VistaPrincipal();
        new ControladorPrincipal(modelo, vista, stage);

        stage.setTitle("Biblioteca");
        stage.setScene(new Scene(vista.getRaiz(), 900, 550));
        stage.setMinWidth(750);
        stage.setMinHeight(450);
        stage.show();
    }

    /**
     * Punto de entrada de la aplicación.
     *
     * @param args argumentos de la línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        launch(args);
    }
}

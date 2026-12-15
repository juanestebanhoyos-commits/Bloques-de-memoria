package com.example.bloques_de_memoria;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Aplicacion extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(Aplicacion.class.getResource("juego.fxml"));
        // Sin tamaño fijo: la ventana se ajusta al contenido (el tablero cambia según el nivel).
        Scene escena = new Scene(loader.load());
        escena.getStylesheets().add(Aplicacion.class.getResource("estilos.css").toExternalForm());

        stage.setTitle("Bloques de memoria");
        stage.setScene(escena);
        stage.show();
    }
}



package com.example.bloques_de_memoria;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Aplicacion extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(Aplicacion.class.getResource("juego.fxml"));
        stage.setTitle("Bloques de memoria");
        stage.setScene(new Scene(loader.load(), 640, 480));
        stage.show();
    }
}

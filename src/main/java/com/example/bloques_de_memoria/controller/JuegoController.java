package com.example.bloques_de_memoria.controller;

import com.example.bloques_de_memoria.model.Bloque;
import com.example.bloques_de_memoria.model.EstadoBloque;
import com.example.bloques_de_memoria.model.Nivel;
import com.example.bloques_de_memoria.model.Partida;
import com.example.bloques_de_memoria.model.ResultadoSeleccion;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

public class JuegoController {
    @FXML
    private ComboBox<Nivel> cbNivel;
    @FXML
    private Label lblIntentos;
    @FXML
    private Label lblParejas;
    @FXML
    private Label lblMensaje;
    @FXML
    private GridPane tablero;

    private Partida partida;
    private final PauseTransition pausa = new PauseTransition(Duration.seconds(1));

    @FXML
    private void initialize() {
        cbNivel.getItems().setAll(Nivel.values());
        cbNivel.getSelectionModel().select(Nivel.FACIL);
        pausa.setOnFinished(evento -> {
            partida.ocultarDistintos();
            actualizarVista();
        });
        onNuevaPartida();
    }

    @FXML
    private void onNuevaPartida() {
        partida = new Partida(cbNivel.getValue());
        lblMensaje.setText("");
        construirTablero();
        actualizarVista();
    }

    private void onBloqueClick(int indice) {
        ResultadoSeleccion resultado = partida.seleccionar(indice);
        actualizarVista();

        if (resultado == ResultadoSeleccion.PAR_DISTINTO) {
            lblMensaje.setText("No coinciden");
            pausa.playFromStart();
        } else if (resultado == ResultadoSeleccion.PAREJA_ENCONTRADA) {
            lblMensaje.setText(partida.isTerminada()
                    ? "¡Ganaste en " + partida.getIntentos() + " intentos!"
                    : "¡Pareja encontrada!");
        }
    }

    private void construirTablero() {
        tablero.getChildren().clear();
        int columnas = partida.getNivel().getColumnas();
        for (int i = 0; i < partida.getTotalBloques(); i++) {
            int indice = i;
            Button boton = new Button("?");
            boton.setPrefSize(70, 70);
            boton.setOnAction(evento -> onBloqueClick(indice));
            tablero.add(boton, i % columnas, i / columnas);
        }
    }

    private void actualizarVista() {
        lblIntentos.setText("Intentos: " + partida.getIntentos());
        lblParejas.setText("Parejas: " + partida.getParejasEncontradas()
                + "/" + partida.getNivel().getParejas());

        for (int i = 0; i < partida.getTotalBloques(); i++) {
            Button boton = (Button) tablero.getChildren().get(i);
            Bloque bloque = partida.getBloque(i);
            boton.setText(bloque.getEstado() == EstadoBloque.OCULTO ? "?" : bloque.getSimbolo());
            boton.setDisable(bloque.estaEmparejado() || partida.isTerminada());
        }
    }
}

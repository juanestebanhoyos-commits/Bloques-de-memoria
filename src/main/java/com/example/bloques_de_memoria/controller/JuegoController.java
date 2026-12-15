package com.example.bloques_de_memoria.controller;

import com.example.bloques_de_memoria.model.Bloque;
import com.example.bloques_de_memoria.model.EstadoBloque;
import com.example.bloques_de_memoria.model.Nivel;
import com.example.bloques_de_memoria.model.Partida;
import com.example.bloques_de_memoria.model.ResultadoSeleccion;
import com.example.bloques_de_memoria.persistencia.GestorPartidas;
import com.example.bloques_de_memoria.persistencia.GestorPartidasException;
import com.example.bloques_de_memoria.persistencia.SinPartidaGuardadaException;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Window;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class JuegoController {
    private static final double ANCHO_BLOQUE = 104;
    private static final double ALTO_BLOQUE = 62;

    private static final String MENSAJE_PRIMERO = "Selecciona el primer bloque.";
    private static final String MENSAJE_SEGUNDO = "Selecciona el segundo bloque.";

    @FXML
    private ComboBox<Nivel> cbNivel;
    @FXML
    private Button btnGuardar;
    @FXML
    private Label lblNivelActual;
    @FXML
    private Label lblIntentos;
    @FXML
    private Label lblParejas;
    @FXML
    private Label lblMensaje;
    @FXML
    private GridPane tablero;

    private Partida partida;
    private final List<Casilla> casillas = new ArrayList<>();
    private final GestorPartidas gestor = new GestorPartidas();
    private final PauseTransition pausa = new PauseTransition(Duration.seconds(1));

    @FXML
    private void initialize() {
        cbNivel.getItems().setAll(Nivel.values());
        cbNivel.getSelectionModel().select(Nivel.FACIL);
        pausa.setOnFinished(evento -> {
            partida.ocultarDistintos();
            lblMensaje.setText(MENSAJE_PRIMERO);
            actualizarVista();
        });
        onNuevaPartida();
    }

    @FXML
    private void onNuevaPartida() {
        mostrarPartida(new Partida(cbNivel.getValue()), MENSAJE_PRIMERO);
    }

    /**
     * Guarda la partida en el archivo binario. El botón solo está habilitado entre intentos,
     * pero se vuelve a comprobar aquí. El éxito se confirma únicamente si no hubo excepción.
     */
    @FXML
    private void onGuardarPartida() {
        if (!partida.isListoParaNuevoIntento()) {
            return;
        }
        try {
            gestor.guardar(partida);
            lblMensaje.setText("Partida guardada correctamente (" + gestor.getArchivo().getFileName() + ").");
        } catch (GestorPartidasException e) {
            mostrarError("No se pudo guardar la partida", e.getMessage());
        }
    }

    /**
     * Recupera la partida del archivo. Solo si la lectura y la validación terminan bien se
     * reemplaza la partida actual; si algo falla, la partida en pantalla queda intacta.
     */
    @FXML
    private void onContinuarPartida() {
        try {
            Partida recuperada = gestor.cargar();
            mostrarPartida(recuperada, "Partida recuperada. " + MENSAJE_PRIMERO);
        } catch (SinPartidaGuardadaException e) {
            lblMensaje.setText(e.getMessage());
            Alert aviso = new Alert(Alert.AlertType.INFORMATION, e.getMessage());
            aviso.setTitle("Bloques de memoria");
            aviso.setHeaderText(null);
            iniciarDialogo(aviso);
            aviso.showAndWait();
        } catch (GestorPartidasException e) {
            mostrarError("No se pudo continuar la partida", e.getMessage());
        }
    }

    private void onBloqueClick(int indice) {
        ResultadoSeleccion resultado = partida.seleccionar(indice);
        actualizarVista();

        switch (resultado) {
            case PRIMER_BLOQUE -> lblMensaje.setText(MENSAJE_SEGUNDO);
            case PAR_DISTINTO -> {
                lblMensaje.setText("No coinciden. Memoriza su posición...");
                pausa.playFromStart();
            }
            case PAREJA_ENCONTRADA -> lblMensaje.setText(partida.isTerminada()
                    ? "¡Felicidades! Encontraste todas las parejas en " + partida.getIntentos() + " intentos."
                    : "¡Pareja encontrada! " + MENSAJE_PRIMERO);
            case IGNORADA -> {
                // Mismo bloque, bloque ya emparejado o tablero en pausa: no cuenta como jugada.
            }
        }
    }

    /** Pone una partida (nueva o recuperada) en pantalla. */
    private void mostrarPartida(Partida nueva, String mensaje) {
        pausa.stop();
        partida = nueva;
        cbNivel.setValue(partida.getNivel());
        construirTablero();
        lblMensaje.setText(mensaje);
        actualizarVista();
        ajustarVentana();
    }

    private void construirTablero() {
        tablero.getChildren().clear();
        casillas.clear();
        int columnas = partida.getNivel().getColumnas();
        for (int i = 0; i < partida.getTotalBloques(); i++) {
            int indice = i;
            Casilla casilla = new Casilla();
            casilla.boton.setOnAction(evento -> onBloqueClick(indice));
            casillas.add(casilla);
            tablero.add(casilla.boton, i % columnas, i / columnas);
        }
    }

    private void actualizarVista() {
        lblNivelActual.setText("Nivel actual - " + partida.getNivel());
        lblIntentos.setText("Intentos - " + partida.getIntentos());
        lblParejas.setText("Parejas - " + partida.getParejasEncontradas()
                + " de " + partida.getNivel().getParejas());

        // Guardar solo entre intentos: se deshabilita con un bloque a medio voltear,
        // durante la pausa de un par distinto y cuando la partida ya terminó.
        btnGuardar.setDisable(!partida.isListoParaNuevoIntento());

        for (int i = 0; i < casillas.size(); i++) {
            casillas.get(i).mostrar(partida.getBloque(i));
        }
    }

    /** El tablero cambia de tamaño con el nivel; la ventana se ajusta a su contenido. */
    private void ajustarVentana() {
        if (tablero.getScene() == null) {
            return;
        }
        Window ventana = tablero.getScene().getWindow();
        Platform.runLater(ventana::sizeToScene);
    }

    /**
     * Informa el problema y deja elegir: volver al menú (la partida en pantalla sigue como estaba)
     * o iniciar una partida nueva.
     */
    private void mostrarError(String titulo, String detalle) {
        lblMensaje.setText(titulo + ".");
        ButtonType volver = new ButtonType("Volver al menú", ButtonBar.ButtonData.CANCEL_CLOSE);
        ButtonType nueva = new ButtonType("Nueva partida", ButtonBar.ButtonData.OK_DONE);
        Alert alerta = new Alert(Alert.AlertType.ERROR, detalle, volver, nueva);
        alerta.setTitle("Bloques de memoria");
        alerta.setHeaderText(titulo);
        iniciarDialogo(alerta);
        alerta.showAndWait()
                .filter(boton -> boton == nueva)
                .ifPresent(boton -> onNuevaPartida());
    }

    private void iniciarDialogo(Alert alerta) {
        if (tablero.getScene() != null) {
            alerta.initOwner(tablero.getScene().getWindow());
        }
        alerta.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
    }

    /**
     * Vista de un bloque: un Button con el símbolo y la marca de «emparejado».
     * El aspecto (oculto, volteado, emparejado) se define con clases CSS en estilos.css.
     */
    private static final class Casilla {
        private static final String[] ESTADOS = {"oculto", "volteado", "emparejado"};

        private final Button boton = new Button();
        private final Label simbolo = new Label("?");
        private final Label marca = new Label("✓");

        private Casilla() {
            simbolo.getStyleClass().add("simbolo");
            marca.getStyleClass().add("marca");
            StackPane.setAlignment(marca, Pos.TOP_RIGHT);
            StackPane.setMargin(marca, new Insets(5, 8, 0, 0));

            StackPane contenido = new StackPane(simbolo, marca);
            contenido.setPrefSize(ANCHO_BLOQUE, ALTO_BLOQUE);

            boton.getStyleClass().add("bloque");
            boton.setGraphic(contenido);
            boton.setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            boton.setPadding(Insets.EMPTY);
            boton.setPrefSize(ANCHO_BLOQUE, ALTO_BLOQUE);
            boton.setFocusTraversable(false);
        }

        private void mostrar(Bloque bloque) {
            EstadoBloque estado = bloque.getEstado();
            simbolo.setText(estado == EstadoBloque.OCULTO ? "?" : bloque.getSimbolo());
            marca.setVisible(estado == EstadoBloque.EMPAREJADO);

            boton.getStyleClass().removeAll(ESTADOS);
            switch (estado) {
                case OCULTO -> boton.getStyleClass().add("oculto");
                case VISIBLE -> boton.getStyleClass().add("volteado");
                case EMPAREJADO -> boton.getStyleClass().add("emparejado");
            }
        }
    }
}

module com.example.bloques_de_memoria {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.bloques_de_memoria.controller to javafx.fxml;
    exports com.example.bloques_de_memoria;
}
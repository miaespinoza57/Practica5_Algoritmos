package com.example.practica5;

import javafx.application.Application;
import javafx.stage.Stage;

public class Tablero extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        TableroGUI gui = new TableroGUI(stage);
        gui.mostrar();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
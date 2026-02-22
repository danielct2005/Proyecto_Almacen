package com.ceballos.proyectoalmacen;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("hello-view.fxml"));

        // Aquí ajustamos el ancho (800) y el alto (600)
        Scene scene = new Scene(fxmlLoader.load(), 1024, 768);

        // Le ponemos un nombre profesional a la ventana
        stage.setTitle("Sistema de Punto de Venta - Almacén");

        stage.setScene(scene);
        stage.show();
    }
}

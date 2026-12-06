package org.example.javafx_ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

// Configures and launches the FlightSync JavaFX window.
public class Application extends javafx.application.Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                Application.class.getResource("/org/fxml/javafx_ui/splash.fxml")
        );

        stage.setTitle("FlightSync");
        stage.setScene(ReponsiveScene.createScaledScene(loader.load(), 600, 400, 900, 600));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

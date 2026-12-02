package org.example.javafx_ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Splash extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        // Load splash screen
        FXMLLoader loader = new FXMLLoader(
                Splash.class.getResource(
                        "/org/fxml/javafx_ui/splash.fxml"
                )
        );

        Scene splashScene = ReponsiveScene.createScaledScene(loader.load(), 600, 400, 900, 600);

        stage.setTitle("FlightSync");
        stage.setScene(splashScene);
        stage.show();
    }
}
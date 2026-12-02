package org.example.javafx_ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Login extends javafx.application.Application {

    @Override
    public void start(Stage stage) throws IOException {

        // Load the FXML from its new location
        FXMLLoader loader = new FXMLLoader(
                Application.class.getResource(
                        "/org/fxml/javafx_ui/login.fxml"
                )
        );

        Parent design = loader.load();
        Scene scene = ReponsiveScene.createScaledScene(design, 600, 400, 900, 600);

        stage.setTitle("FlightSync");
        stage.setScene(scene);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

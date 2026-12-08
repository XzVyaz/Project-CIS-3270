package org.example.javafx_ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

// Configures and launches the FlightSync JavaFX window.
public class Application extends javafx.application.Application {

    @Override
    public void start(Stage stage) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    Application.class.getResource("/org/fxml/javafx_ui/splash.fxml")
            );

            stage.setTitle("FlightSync");
            stage.setScene(ResponsiveScene.createScaledScene(loader.load(), 600, 400, 900, 600));
            stage.show();


        } catch (IOException | RuntimeException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(stage);
            alert.setTitle("Startup Error");
            alert.setHeaderText("FlightSync could not start.");
            alert.setContentText(exception.getMessage() == null
                    ? exception.toString()
                    : exception.getMessage());
            alert.showAndWait();
            stage.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

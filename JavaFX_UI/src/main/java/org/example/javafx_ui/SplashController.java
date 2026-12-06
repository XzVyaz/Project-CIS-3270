
package org.example.javafx_ui;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

// Runs the splash animation and opens the main menu.
public class SplashController {

    @FXML
    private Rectangle loadingBar;

    @FXML
    private ImageView airplane;

    @FXML
    public void initialize() {

        // Animate the loading bar and airplane.
        Timeline timeline = new Timeline(

                new KeyFrame(Duration.ZERO,
                        new KeyValue(loadingBar.widthProperty(), 0),
                        new KeyValue(airplane.layoutXProperty(), 85)
                ),

                new KeyFrame(Duration.seconds(3),
                        new KeyValue(loadingBar.widthProperty(), 400),
                        new KeyValue(airplane.layoutXProperty(), 485)
                )
        );

        // Show the main menu after the animation.
        timeline.setOnFinished(event -> {

            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource(
                                "/org/fxml/javafx_ui/mainmenu.fxml"
                        )
                );

                Scene mainMenuScene = ReponsiveScene.createScaledScene(loader.load(), 600, 400, 900, 600);

                Stage stage = (Stage)
                        airplane.getScene().getWindow();

                stage.setScene(mainMenuScene);
                stage.show();

            } catch (IOException | NullPointerException e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Loading Error");
                alert.setHeaderText("Could not open the main menu.");
                alert.setContentText(e.getMessage() == null
                        ? "The main menu screen could not be found."
                        : e.getMessage());
                alert.showAndWait();
            }
        });

        timeline.play();
    }
}

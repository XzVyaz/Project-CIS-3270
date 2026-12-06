
package org.example.javafx_ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;

public class ForgotPasswordController {

    @FXML
    private void handleVerify() {
        // Verify security answer using database later
    }

    @FXML
    private void goToLogin(ActionEvent event)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                        "/org/fxml/javafx_ui/login.fxml"
                )
        );

        Scene scene = ReponsiveScene.createScaledScene(loader.load(), 600, 400, 900, 600);

        Stage stage = (Stage)
                ((Node) event.getSource())
                        .getScene().getWindow();

        stage.setScene(scene);
    }

    @FXML
    private void goToMainMenu(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/org/fxml/javafx_ui/mainmenu.fxml")
            );
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(ReponsiveScene.createScaledScene(root, 600, 400, 900, 600));
            stage.show();
        } catch (IOException | NullPointerException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Navigation Error");
            alert.setHeaderText(null);
            alert.setContentText("Could not load the main menu.");
            alert.showAndWait();
        }
    }
}

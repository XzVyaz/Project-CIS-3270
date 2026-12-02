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

// Controller for mainmenu.fxml. Lets the user choose to log in or register.
public class MainMenuController {

    @FXML
    private void goToLogin(ActionEvent event) {
        switchScene(event, "/org/fxml/javafx_ui/login.fxml");
    }

    @FXML
    private void goToRegister(ActionEvent event) {
        switchScene(event, "/org/fxml/javafx_ui/register.fxml");
    }

    private void switchScene(ActionEvent event, String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            if ("/org/fxml/javafx_ui/register.fxml".equals(fxmlPath)) {
                stage.setScene(ReponsiveScene.createScaledScene(root, 600, 650, 900, 600));
                stage.setWidth(900);
                stage.setHeight(600);
            } else {
                stage.setScene(new Scene(root, 600, 400));
            }
            stage.show();
        } catch (IOException | NullPointerException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Navigation Error");
            alert.setHeaderText(null);
            alert.setContentText("Could not load screen: " + fxmlPath);
            alert.showAndWait();
        }
    }
}

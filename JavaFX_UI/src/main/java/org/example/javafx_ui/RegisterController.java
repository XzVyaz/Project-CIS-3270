
package org.example.javafx_ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;

import java.io.IOException;

public class RegisterController {

    @FXML
    private ChoiceBox<String> securityQuestionBox;

    @FXML
    private ComboBox<String> stateBox;

    @FXML
    public void initialize() {

        securityQuestionBox.getItems().addAll(
                "What was the name of your first pet?",
                "What city were you born in?",
                "What was the name of your first school?",
                "What is your favorite childhood memory?",
                "What was your childhood nickname?"
        );

        securityQuestionBox.setValue(
                "What was the name of your first pet?"
        );

        stateBox.getItems().addAll(
                "Georgia",
                "Florida",
                "Alabama",
                "California",
                "New York",
                "Texas"
        );
    }

    @FXML
    private void handleRegister() {
        // Registration functionality later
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
        stage.setWidth(900);
        stage.setHeight(600);
    }
}

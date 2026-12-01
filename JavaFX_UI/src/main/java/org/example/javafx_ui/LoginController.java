
package org.example.javafx_ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class LoginController {

    @FXML
    private void handleLogin() {
        // Database login functionality later
    }

    @FXML
    private void goToRegister(ActionEvent event)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                        "/org/fxml/javafx_ui/register.fxml"
                )
        );

        Scene scene = new Scene(loader.load());

        Stage stage = (Stage)
                ((Node) event.getSource())
                        .getScene().getWindow();

        stage.setScene(scene);
    }

    @FXML
    private void goToForgotPassword(ActionEvent event)
            throws IOException {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                        "/org/fxml/javafx_ui/forgotpassword.fxml"
                )
        );

        Scene scene = new Scene(loader.load());

        Stage stage = (Stage)
                ((Node) event.getSource())
                        .getScene().getWindow();

        stage.setScene(scene);
    }
}

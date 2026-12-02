
package org.example.javafx_ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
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
}

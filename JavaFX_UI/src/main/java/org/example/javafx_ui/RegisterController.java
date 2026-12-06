package org.example.javafx_ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

// The sign up screen. Checks what was typed, then saves a new customer to the database.
public class RegisterController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField addressField;
    @FXML private TextField zipField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField emailField;
    @FXML private PasswordField ssnField;
    @FXML private TextField securityAnswerField;

    // Composition, same as the login screen. The DAO does the actual SQL.
    private final ReservationDAO dao = new ReservationDAO();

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
    private void handleRegister(ActionEvent event) {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String address = addressField.getText().trim();
        String zip = zipField.getText().trim();
        String state = stateBox.getValue();
        String username = usernameField.getText().trim();
        // Login trims the password too, so we have to match or people get locked out
        String password = passwordField.getText().trim();
        String confirmPassword = confirmPasswordField.getText().trim();
        String email = emailField.getText().trim();
        // The box suggests XXX-XX-XXXX, so toss the dashes and just keep the digits
        String ssn = ssnField.getText().trim().replace("-", "");
        String question = securityQuestionBox.getValue();
        String answer = securityAnswerField.getText().trim();

        // Check everything up front so we don't bother the database with junk
        if (firstName.isEmpty() || lastName.isEmpty() || address.isEmpty() || zip.isEmpty() || state == null
                || username.isEmpty() || password.isEmpty() || email.isEmpty() || ssn.isEmpty()
                || question == null || answer.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields", "Please fill in every field.");
            return;
        }
        if (!password.equals(confirmPassword)) {
            showAlert(Alert.AlertType.WARNING, "Password Mismatch", "Your passwords don't match.");
            return;
        }
        if (!zip.matches("\\d{5}")) {
            showAlert(Alert.AlertType.WARNING, "Invalid ZIP", "ZIP code should be 5 digits.");
            return;
        }
        // Not a perfect email check, just "something@something.something"
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            showAlert(Alert.AlertType.WARNING, "Invalid Email", "That email doesn't look right.");
            return;
        }
        if (!ssn.matches("\\d{9}")) {
            showAlert(Alert.AlertType.WARNING, "Invalid SSN", "SSN should be 9 digits.");
            return;
        }

        // Everyone who signs up here is a Customer. The 0 is a placeholder, the database picks the real id.
        User newUser = new Customer(0, firstName, lastName, address, zip, state, username, password,
                email, ssn, question, answer);

        if (dao.registerUser(newUser)) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Account created! You can log in now.");
            goToLogin(event);
        } else {
            // The DAO only says yes or no, so we guess at the usual reason
            showAlert(Alert.AlertType.ERROR, "Registration Failed",
                    "Could not create the account. That username may already be taken.");
        }
    }

    @FXML
    private void goToLogin(ActionEvent event) {
        try {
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
        } catch (IOException | NullPointerException e) {
            // Show a popup instead of letting the app blow up
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not load the login screen.");
        }
    }

    @FXML
    private void goToMainMenu(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/org/fxml/javafx_ui/mainmenu.fxml")
            );
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(ReponsiveScene.createScaledScene(root, 600, 400, 900, 600));
            stage.setWidth(900);
            stage.setHeight(600);
            stage.show();
        } catch (IOException | NullPointerException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not load the main menu.");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

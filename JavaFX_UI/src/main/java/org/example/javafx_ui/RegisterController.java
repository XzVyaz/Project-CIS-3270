package org.example.javafx_ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

// Controller for register.fxml. Registers new users as Customers.
public class RegisterController {

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField addressField;
    @FXML private TextField zipField;
    @FXML private TextField stateField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField emailField;
    @FXML private TextField ssnField;
    @FXML private TextField questionField;
    @FXML private TextField answerField;

    // Composition: RegisterController uses ReservationDAO
    private final ReservationDAO dao = new ReservationDAO();

    @FXML
    private void handleRegister(ActionEvent event) {
        String first = firstNameField.getText().trim();
        String last = lastNameField.getText().trim();
        String address = addressField.getText().trim();
        String zip = zipField.getText().trim();
        String state = stateField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String email = emailField.getText().trim();
        String ssn = ssnField.getText().trim();
        String question = questionField.getText().trim();
        String answer = answerField.getText().trim();

        // Basic validation
        if (first.isEmpty() || last.isEmpty() || address.isEmpty() || zip.isEmpty() || state.isEmpty()
                || username.isEmpty() || password.isEmpty() || email.isEmpty() || ssn.isEmpty()
                || question.isEmpty() || answer.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields", "Please fill in every field.");
            return;
        }
        if (!zip.matches("\\d{5}")) {
            showAlert(Alert.AlertType.WARNING, "Invalid Zip", "Zip must be 5 digits.");
            return;
        }
        if (!ssn.matches("\\d{9}")) {
            showAlert(Alert.AlertType.WARNING, "Invalid SSN", "SSN must be 9 digits (no dashes).");
            return;
        }
        if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            showAlert(Alert.AlertType.WARNING, "Invalid Email", "Please enter a valid email address.");
            return;
        }

        // userId 0 is a placeholder; the database assigns the real id
        Customer customer = new Customer(0, first, last, address, zip, state, username, password, email, ssn, question, answer);

        if (dao.registerUser(customer)) {
            showAlert(Alert.AlertType.INFORMATION, "Success", "Account created! Please log in.");
            goToMainMenu(event);
        } else {
            showAlert(Alert.AlertType.ERROR, "Registration Failed", "Could not create the account. The username may already be taken.");
        }
    }

    @FXML
    private void goToMainMenu(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/org/fxml/javafx_ui/mainmenu.fxml"));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 600, 400));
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

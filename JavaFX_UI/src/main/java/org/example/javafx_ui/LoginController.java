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
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

// Handles login and password reset actions.
public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    // The DAO handles authentication and database access.
    private final ReservationDAO dao = new ReservationDAO();

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields", "Please enter both your username and password.");
            return;
        }

        User loggedInUser;
        try {
            loggedInUser = dao.loginUser(username, password);
        } catch (DatabaseOperationException e) {
            showAlert(Alert.AlertType.ERROR, "Login Error",
                    "Could not connect to the account service. Please try again later.");
            return;
        }

        if (loggedInUser == null) {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid username or password. Please register first if you do not have an account.");
        } else {
            UserSession.setCurrentUser(loggedInUser);

            if (loggedInUser instanceof Admin) {
                showAlert(Alert.AlertType.INFORMATION, "Admin Login", "Welcome, Admin " + loggedInUser.getFirstName() + "!");
            } else {
                showAlert(Alert.AlertType.INFORMATION, "Customer Login", "Welcome back, " + loggedInUser.getFirstName() + "!");
            }

            // Both admins and customers use the dashboard after login.
            switchScene(event, "/org/fxml/javafx_ui/dashboard.fxml");
        }
    }

    @FXML
    private void goToMainMenu(ActionEvent event) {
        switchScene(event, "/org/fxml/javafx_ui/mainmenu.fxml");
    }

    @FXML
    private void goToRegister(ActionEvent event) {
        switchScene(event, "/org/fxml/javafx_ui/register.fxml");
    }

    @FXML
    private void goToForgotPassword(ActionEvent event) {
        TextInputDialog userDialog = new TextInputDialog();
        userDialog.setTitle("Password Recovery");
        userDialog.setHeaderText("Step 1: Enter your Username");
        userDialog.setContentText("Username:");

        Optional<String> usernameResult = userDialog.showAndWait();
        if (usernameResult.isEmpty() || usernameResult.get().trim().isEmpty()) {
            return;
        }
        String username = usernameResult.get().trim();

        String question;
        try {
            question = getSecurityQuestionForUser(username);
        } catch (DatabaseOperationException e) {
            showAlert(Alert.AlertType.ERROR, "Recovery Error",
                    "Could not access password recovery. Please try again later.");
            return;
        }
        if (question == null) {
            showAlert(Alert.AlertType.ERROR, "User Not Found", "No account found with username: " + username);
            return;
        }

        TextInputDialog answerDialog = new TextInputDialog();
        answerDialog.setTitle("Password Recovery");
        answerDialog.setHeaderText("Security Question: " + question);
        answerDialog.setContentText("Your Answer:");

        Optional<String> answerResult = answerDialog.showAndWait();
        if (answerResult.isPresent()) {
            String recoveredPassword;
            try {
                recoveredPassword = dao.recoverPassword(username, answerResult.get().trim());
            } catch (DatabaseOperationException e) {
                showAlert(Alert.AlertType.ERROR, "Recovery Error",
                        "Could not complete password recovery. Please try again later.");
                return;
            }
            if (recoveredPassword != null) {
                showAlert(Alert.AlertType.INFORMATION, "Password Recovered", "Your password is: " + recoveredPassword);
            } else {
                showAlert(Alert.AlertType.ERROR, "Incorrect Answer", "The security answer did not match our records.");
            }
        }
    }

    private String getSecurityQuestionForUser(String username) {
        String sql = "SELECT security_question FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("security_question");
            }
        } catch (SQLException e) {
            System.err.println("Error fetching security question: " + e.getMessage());
            throw new DatabaseOperationException("Could not retrieve the security question.", e);
        }
        return null;
    }

    private void switchScene(ActionEvent event, String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent root = loader.load();
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            boolean isDashboard = "/org/fxml/javafx_ui/dashboard.fxml".equals(fxmlPath);
            double designWidth = isDashboard ? 1000 : 600;
            double designHeight = isDashboard ? 660
                    : "/org/fxml/javafx_ui/register.fxml".equals(fxmlPath) ? 650 : 400;
            double sceneWidth = isDashboard ? 1000 : 900;
            double sceneHeight = isDashboard ? 660 : 600;
            stage.setScene(ResponsiveScene.createScaledScene(root, designWidth, designHeight, sceneWidth, sceneHeight));
            stage.setWidth(sceneWidth);
            stage.setHeight(sceneHeight);
            stage.show();
        } catch (IOException | NullPointerException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not load screen: " + fxmlPath + "\nMake sure the FXML file exists.");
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
package org.example.javafx_ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Locale;
import java.util.List;

// The screen you land on after logging in: find flights, book them, drop them, log out.
public class DashboardController {

    @FXML private Label welcomeLabel;
    @FXML private Button adminButton;
    @FXML private VBox searchView;
    @FXML private VBox bookingsView;
    @FXML private ComboBox<String> fromCityBox;
    @FXML private ComboBox<String> toCityBox;
    @FXML private DatePicker datePicker;
    @FXML private TextField timeField;
    @FXML private ListView<String> searchList;
    @FXML private ListView<String> bookingList;

    // Composition again, same as LoginController. All the SQL lives in the DAO, not here.
    private final ReservationDAO dao = new ReservationDAO();

    // The lists on screen only hold text, so we keep the real Flight objects here.
    // Row 3 on screen = item 3 in these lists. That's how we know what got clicked.
    private List<Flight> searchResults = new ArrayList<>();
    private List<Flight> myBookings = new ArrayList<>();
    private List<String> allCities = new ArrayList<>();
    private boolean updatingCitySuggestions;

    // JavaFX calls this by itself right after the screen loads
    @FXML
    public void initialize() {
        searchList.setPlaceholder(new Label("No flights to show. Hit Search!"));
        bookingList.setPlaceholder(new Label("You haven't booked anything yet."));
        loadCities();

        User user = UserSession.getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Welcome, " + user.getFirstName() + "!");
            // Admins get everything customers get, plus this extra button
            boolean isAdmin = user instanceof Admin;
            adminButton.setVisible(isAdmin);
            // "managed" off means a hidden button doesn't leave a blank gap
            adminButton.setManaged(isAdmin);
            // Pulled from the database, so bookings from last time are still here
            loadBookings();
        }
    }

    @FXML
    private void handleSearch() {
        // Time is optional. If they typed one, make sure it's readable before bothering the database.
        LocalTime afterTime = null;
        String timeText = timeField.getText().trim();
        if (!timeText.isEmpty()) {
            try {
                afterTime = LocalTime.parse(timeText);
            } catch (DateTimeParseException e) {
                showAlert(Alert.AlertType.WARNING, "Invalid Time", "Use 24 hour time like 09:30 or 17:00.");
                return;
            }
        }

        runSearch(afterTime);

        if (searchResults.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "No Results", "No flights matched your search.");
        }
    }

    // Split out from handleSearch so we can quietly re-run it after booking or cancelling
    private void runSearch(LocalTime afterTime) {
        // Leaving either city unselected means search all cities for that direction.
        String date = datePicker.getValue() == null ? "" : datePicker.getValue().toString();
        String origin = fromCityBox.getEditor().getText().trim();
        String destination = toCityBox.getEditor().getText().trim();
        List<Flight> found = dao.searchFlights(origin, destination, date);

        searchResults = new ArrayList<>();
        searchList.getItems().clear();
        for (Flight flight : found) {
            // The DAO doesn't filter by time, so we skip the too-early ones ourselves
            if (afterTime != null && flight.getDepartureTime().toLocalTime().isBefore(afterTime)) {
                continue;
            }
            searchResults.add(flight);
            searchList.getItems().add(describe(flight));
        }
    }

    @FXML
    private void handleBook() {
        User user = UserSession.getCurrentUser();
        int row = searchList.getSelectionModel().getSelectedIndex();
        // -1 means nothing is highlighted
        if (user == null || row < 0) {
            showAlert(Alert.AlertType.WARNING, "Nothing Selected", "Pick a flight from the search results first.");
            return;
        }

        // The DAO does the hard checks (full, already booked, time clash) and tells us what happened
        String result = dao.bookFlight(user.getUserId(), searchResults.get(row));
        Alert.AlertType type = result.startsWith("Success") ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING;
        showAlert(type, "Booking", result);

        refresh();
    }

    @FXML
    private void handleCancel() {
        User user = UserSession.getCurrentUser();
        int row = bookingList.getSelectionModel().getSelectedIndex();
        if (user == null || row < 0) {
            showAlert(Alert.AlertType.WARNING, "Nothing Selected", "Pick one of your flights first.");
            return;
        }

        Flight flight = myBookings.get(row);
        if (dao.cancelBooking(user.getUserId(), flight.getFlightId())) {
            showAlert(Alert.AlertType.INFORMATION, "Cancelled", "Flight " + flight.getFlightNumber() + " was removed.");
        } else {
            showAlert(Alert.AlertType.ERROR, "Cancel Failed", "Could not cancel that flight. Try again.");
        }

        refresh();
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        // Forget who was logged in, otherwise the next person inherits the session
        UserSession.clearSession();
        switchScene(event, "/org/fxml/javafx_ui/mainmenu.fxml");
    }

    @FXML
    private void handleAdmin(ActionEvent event) {
        switchScene(event, "/org/fxml/javafx_ui/admin.fxml");
    }

    @FXML
    private void showSearchView() {
        searchView.setVisible(true);
        searchView.setManaged(true);
        bookingsView.setVisible(false);
        bookingsView.setManaged(false);
    }

    @FXML
    private void showBookingsView() {
        searchView.setVisible(false);
        searchView.setManaged(false);
        bookingsView.setVisible(true);
        bookingsView.setManaged(true);
    }

    private void switchScene(ActionEvent event, String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            boolean isDashboard = "/org/fxml/javafx_ui/dashboard.fxml".equals(fxmlPath);
            double designWidth = isDashboard ? 1000 : 600;
            double designHeight = isDashboard ? 660 : 400;
            double sceneWidth = isDashboard ? 1000 : 900;
            double sceneHeight = isDashboard ? 660 : 600;
            stage.setScene(ReponsiveScene.createScaledScene(root, designWidth, designHeight, sceneWidth, sceneHeight));
            stage.setWidth(sceneWidth);
            stage.setHeight(sceneHeight);
            stage.show();
        } catch (IOException | NullPointerException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not load screen: " + fxmlPath);
        }
    }

    private void loadBookings() {
        myBookings = dao.getUserBookings(UserSession.getCurrentUser().getUserId());
        bookingList.getItems().clear();
        for (Flight flight : myBookings) {
            bookingList.getItems().add(describe(flight));
        }
    }

    private void loadCities() {
        try {
            allCities = dao.getFlightCities();
            configureCityComboBox(fromCityBox);
            configureCityComboBox(toCityBox);
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "City List Unavailable",
                    "Could not load flight cities from the database: " + e.getMessage());
        }
    }

    private void configureCityComboBox(ComboBox<String> cityBox) {
        cityBox.setEditable(true);
        cityBox.getItems().setAll(allCities);
        cityBox.getEditor().textProperty().addListener((observable, oldText, newText) -> {
            if (updatingCitySuggestions) {
                return;
            }

            String typedText = newText;
            String query = typedText.trim().toLowerCase(Locale.ROOT);
            List<String> matches = allCities.stream()
                    .filter(city -> city.toLowerCase(Locale.ROOT).contains(query))
                    .toList();

            updatingCitySuggestions = true;
            cityBox.getItems().setAll(matches);
            cityBox.getEditor().setText(typedText);
            cityBox.getEditor().positionCaret(typedText.length());
            updatingCitySuggestions = false;

            if (!query.isEmpty() && !matches.isEmpty() && cityBox.isFocused()) {
                cityBox.show();
            }
        });
    }

    // Reload both lists after a change, otherwise the seat counts on screen are stale
    private void refresh() {
        loadBookings();
        if (!searchResults.isEmpty()) {
            LocalTime afterTime = null;
            try {
                afterTime = LocalTime.parse(timeField.getText().trim());
            } catch (DateTimeParseException e) {
                // Box is empty or half typed, so just don't filter by time
            }
            runSearch(afterTime);
        }
    }

    // Turns a Flight into the one-line text shown in the lists
    private String describe(Flight flight) {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("MMM d HH:mm");
        String seats = flight.isFull() ? "FULL" : (flight.getCapacity() - flight.getBookedSeats()) + " seats left";
        return String.format("%s  %s to %s  |  %s - %s  |  $%.2f  |  %s",
                flight.getFlightNumber(), flight.getOriginCity(), flight.getDestinationCity(),
                flight.getDepartureTime().format(format), flight.getArrivalTime().format(format),
                flight.getPrice(), seats);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

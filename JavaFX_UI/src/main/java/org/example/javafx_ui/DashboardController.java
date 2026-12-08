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

// Handles flight search, booking, and cancellation on the dashboard.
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

    // The DAO handles database operations.
    private final ReservationDAO dao = new ReservationDAO();

    // Keep flight objects aligned with the rows displayed in each list.
    private List<Flight> searchResults = new ArrayList<>();
    private List<Flight> myBookings = new ArrayList<>();
    private List<String> allCities = new ArrayList<>();
    private boolean updatingCitySuggestions;

    // Initialize dashboard controls and load user data.
    @FXML
    public void initialize() {
        searchList.setPlaceholder(new Label("No flights to show. Hit Search!"));
        bookingList.setPlaceholder(new Label("You haven't booked anything yet."));
        loadCities();

        User user = UserSession.getCurrentUser();
        if (user != null) {
            welcomeLabel.setText("Welcome, " + user.getFirstName() + "!");
            // Show flight management controls only to admins.
            boolean isAdmin = user instanceof Admin;
            adminButton.setVisible(isAdmin);
            // Hide the button without reserving layout space.
            adminButton.setManaged(isAdmin);
            // Load the user's existing bookings.
            loadBookings();
        }
    }

    @FXML
    private void handleSearch() {
        // Validate the optional departure-time filter.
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

        boolean searchCompleted = runSearch(afterTime);
        if (searchCompleted && searchResults.isEmpty()) {
            showAlert(Alert.AlertType.INFORMATION, "No Results", "No flights matched your search.");
        }
    }

    // Run the search without showing alerts so results can be refreshed after changes.
    private boolean runSearch(LocalTime afterTime) {
        // An empty city selection matches all cities in that direction.
        String date = datePicker.getValue() == null ? "" : datePicker.getValue().toString();
        String origin = fromCityBox.getEditor().getText().trim();
        String destination = toCityBox.getEditor().getText().trim();
        searchResults = new ArrayList<>();
        searchList.getItems().clear();
        List<Flight> found;
        try {
            found = dao.searchFlights(origin, destination, date);
        } catch (DatabaseOperationException e) {
            showAlert(Alert.AlertType.ERROR, "Search Error",
                    "Could not search flights because of a database error. Please try again later.");
            return false;
        }
        for (Flight flight : found) {
            // Apply the departure-time filter after retrieving matching flights.
            if (afterTime != null && flight.getDepartureTime().toLocalTime().isBefore(afterTime)) {
                continue;
            }
            searchResults.add(flight);
            searchList.getItems().add(describe(flight));
        }
        return true;
    }

    @FXML
    private void handleBook() {
        User user = UserSession.getCurrentUser();
        int row = searchList.getSelectionModel().getSelectedIndex();
        // A negative row index means no flight is selected.
        if (user == null || row < 0) {
            showAlert(Alert.AlertType.WARNING, "Nothing Selected", "Pick a flight from the search results first.");
            return;
        }

        // The DAO checks availability, duplicate bookings, and schedule conflicts.
        try {
            String result = dao.bookFlight(user.getUserId(), searchResults.get(row));
            Alert.AlertType type = result.startsWith("Success") ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING;
            showAlert(type, "Booking", result);
            refresh();
        } catch (DatabaseOperationException e) {
            showAlert(Alert.AlertType.ERROR, "Booking Error",
                    "Could not complete the booking because of a database error. Please try again later.");
        }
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
        // Clear the session before returning to the main menu.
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
            stage.setScene(ResponsiveScene.createScaledScene(root, designWidth, designHeight, sceneWidth, sceneHeight));
            stage.setWidth(sceneWidth);
            stage.setHeight(sceneHeight);
            stage.show();
        } catch (IOException | NullPointerException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not load screen: " + fxmlPath);
        }
    }

    private void loadBookings() {
        try {
            myBookings = dao.getUserBookings(UserSession.getCurrentUser().getUserId());
        } catch (DatabaseOperationException e) {
            myBookings = new ArrayList<>();
            showAlert(Alert.AlertType.ERROR, "Bookings Error",
                    "Could not load your bookings because of a database error. Please try again later.");
        }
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

    // Refresh bookings and search results after a booking change.
    private void refresh() {
        loadBookings();
        if (!searchResults.isEmpty()) {
            LocalTime afterTime = null;
            try {
                afterTime = LocalTime.parse(timeField.getText().trim());
            } catch (DateTimeParseException e) {
                // Ignore an empty or incomplete time filter during refresh.
            }
            runSearch(afterTime);
        }
    }

    // Format a flight for display in the lists.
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

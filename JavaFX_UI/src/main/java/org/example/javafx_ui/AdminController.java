package org.example.javafx_ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

// Admin only screen. Part one: see every flight and add new ones. Edit and delete come next.
public class AdminController {

    @FXML private TextField numberField;
    @FXML private TextField originField;
    @FXML private TextField destinationField;
    @FXML private DatePicker departureDatePicker;
    @FXML private TextField departureTimeField;
    @FXML private DatePicker arrivalDatePicker;
    @FXML private TextField arrivalTimeField;
    @FXML private TextField capacityField;
    @FXML private TextField priceField;
    @FXML private ListView<String> flightList;

    // Composition like the other screens, the DAO handles the SQL
    private final ReservationDAO dao = new ReservationDAO();

    // Runs on its own once the screen loads
    @FXML
    public void initialize() {
        flightList.setPlaceholder(new Label("No flights yet."));
        loadFlights();
    }

    @FXML
    private void handleAddFlight() {
        String number = numberField.getText().trim();
        String origin = originField.getText().trim();
        String destination = destinationField.getText().trim();
        LocalDate departureDate = departureDatePicker.getValue();
        String departureTime = departureTimeField.getText().trim();
        LocalDate arrivalDate = arrivalDatePicker.getValue();
        String arrivalTime = arrivalTimeField.getText().trim();
        String capacityText = capacityField.getText().trim();
        String priceText = priceField.getText().trim();

        if (number.isEmpty() || origin.isEmpty() || destination.isEmpty() || departureDate == null
                || departureTime.isEmpty() || arrivalDate == null || arrivalTime.isEmpty()
                || capacityText.isEmpty() || priceText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Fields", "Please fill in every field.");
            return;
        }
        if (origin.equalsIgnoreCase(destination)) {
            showAlert(Alert.AlertType.WARNING, "Same City", "A flight can't land where it took off.");
            return;
        }

        LocalDateTime departure;
        LocalDateTime arrival;
        int capacity;
        double price;
        // Anything typed by hand can be garbage, so each conversion gets caught
        try {
            departure = LocalDateTime.of(departureDate, LocalTime.parse(departureTime));
            arrival = LocalDateTime.of(arrivalDate, LocalTime.parse(arrivalTime));
            capacity = Integer.parseInt(capacityText);
            price = Double.parseDouble(priceText);
        } catch (DateTimeParseException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Time", "Use 24 hour time like 09:30 or 17:00.");
            return;
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Number", "Seats must be a whole number and price a number.");
            return;
        }

        // Booking conflict checks depend on this, a backwards flight would break them
        if (!arrival.isAfter(departure)) {
            showAlert(Alert.AlertType.WARNING, "Invalid Times", "Arrival has to be after departure.");
            return;
        }
        // isFinite is there because Java happily reads "NaN" as a number
        if (capacity <= 0 || price < 0 || !Double.isFinite(price)) {
            showAlert(Alert.AlertType.WARNING, "Invalid Number", "Seats must be above 0 and price can't be negative.");
            return;
        }

        // 0 and 0: the database picks the id, and a brand new flight has nobody booked
        Flight flight = new Flight(0, number, origin, destination, departure, arrival, capacity, 0, price);

        if (dao.addFlight(flight)) {
            showAlert(Alert.AlertType.INFORMATION, "Flight Added", "Flight " + number + " was added.");
            clearForm();
            loadFlights();
        } else {
            showAlert(Alert.AlertType.ERROR, "Add Failed", "Could not add the flight. Check the terminal for details.");
        }
    }

    @FXML
    private void handleBack(ActionEvent event) {
        switchScene(event, "/org/fxml/javafx_ui/dashboard.fxml");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        UserSession.clearSession();
        switchScene(event, "/org/fxml/javafx_ui/mainmenu.fxml");
    }

    private void loadFlights() {
        flightList.getItems().clear();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("MMM d HH:mm");
        // Searching with everything blank is a cheap way to get every flight
        for (Flight flight : dao.searchFlights("", "", "")) {
            flightList.getItems().add(String.format("%s  %s to %s  |  %s - %s  |  $%.2f  |  %d/%d booked",
                    flight.getFlightNumber(), flight.getOriginCity(), flight.getDestinationCity(),
                    flight.getDepartureTime().format(format), flight.getArrivalTime().format(format),
                    flight.getPrice(), flight.getBookedSeats(), flight.getCapacity()));
        }
    }

    // Empty the boxes so the next flight starts fresh
    private void clearForm() {
        numberField.clear();
        originField.clear();
        destinationField.clear();
        departureDatePicker.setValue(null);
        departureTimeField.clear();
        arrivalDatePicker.setValue(null);
        arrivalTimeField.clear();
        capacityField.clear();
        priceField.clear();
    }

    private void switchScene(ActionEvent event, String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(ReponsiveScene.createScaledScene(root, 600, 400, 900, 600));
            stage.setWidth(900);
            stage.setHeight(600);
            stage.show();
        } catch (IOException | NullPointerException e) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", "Could not load screen: " + fxmlPath);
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

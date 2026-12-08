package org.example.javafx_ui;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Allows admins to view, add, edit, and delete flights.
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

    // The DAO handles database operations.
    private final ReservationDAO dao = new ReservationDAO();

    // Keep flight objects aligned with the rows displayed in the list.
    private List<Flight> flights = new ArrayList<>();

    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    // Load flights and populate the edit form when a row is selected.
    @FXML
    public void initialize() {
        flightList.setPlaceholder(new Label("No flights yet."));
        loadFlights();

        // Copy the selected flight into the form.
        flightList.getSelectionModel().selectedIndexProperty().addListener((obs, oldRow, newRow) -> {
            int row = newRow.intValue();
            // Ignore invalid selection indexes.
            if (row >= 0 && row < flights.size()) {
                fillForm(flights.get(row));
            }
        });
    }

    @FXML
    private void handleAddFlight() {
        // Let the database assign the ID; new flights have no bookings.
        Flight flight = readForm(0, 0);
        if (flight == null) {
            return;
        }

        if (dao.addFlight(flight)) {
            showAlert(Alert.AlertType.INFORMATION, "Flight Added", "Flight " + flight.getFlightNumber() + " was added.");
            clearForm();
            loadFlights();
        } else {
            showAlert(Alert.AlertType.ERROR, "Add Failed", "Could not add the flight. That flight number may already exist.");
        }
    }

    @FXML
    private void handleUpdateFlight() {
        Flight selected = getSelectedFlight();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Nothing Selected", "Click a flight in the list first.");
            return;
        }

        // Preserve the flight ID and current booking count.
        Flight updated = readForm(selected.getFlightId(), selected.getBookedSeats());
        if (updated == null) {
            return;
        }
        // Do not set capacity below the number of booked seats.
        if (updated.getCapacity() < selected.getBookedSeats()) {
            showAlert(Alert.AlertType.WARNING, "Too Few Seats",
                    selected.getBookedSeats() + " seats are already booked, so capacity can't go below that.");
            return;
        }

        if (dao.updateFlight(updated)) {
            showAlert(Alert.AlertType.INFORMATION, "Flight Updated", "Flight " + updated.getFlightNumber() + " was updated.");
            clearForm();
            loadFlights();
        } else {
            showAlert(Alert.AlertType.ERROR, "Update Failed", "Could not update the flight. That flight number may already be used by another flight.");
        }
    }

    @FXML
    private void handleDeleteFlight() {
        Flight selected = getSelectedFlight();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "Nothing Selected", "Click a flight in the list first.");
            return;
        }

        // Confirm deletion because cascading deletes also remove the flight's bookings.
        String message = "Delete flight " + selected.getFlightNumber() + "?";
        if (selected.getBookedSeats() > 0) {
            message += "\n" + selected.getBookedSeats() + " customer booking(s) will be deleted too.";
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Delete Flight");
        confirm.setHeaderText(null);
        Optional<ButtonType> answer = confirm.showAndWait();
        if (answer.isEmpty() || answer.get() != ButtonType.YES) {
            return;
        }

        if (dao.deleteFlight(selected.getFlightId())) {
            showAlert(Alert.AlertType.INFORMATION, "Flight Deleted", "Flight " + selected.getFlightNumber() + " was deleted.");
            clearForm();
            loadFlights();
        } else {
            showAlert(Alert.AlertType.ERROR, "Delete Failed", "Could not delete the flight. Check the terminal for details.");
        }
    }

    @FXML
    private void handleClear() {
        clearForm();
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

    // Validate the form and return a flight, or show an error and return null.
    // Shared by the add and update actions.
    private Flight readForm(int flightId, int bookedSeats) {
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
            return null;
        }
        if (origin.equalsIgnoreCase(destination)) {
            showAlert(Alert.AlertType.WARNING, "Same City", "A flight can't land where it took off.");
            return null;
        }

        LocalDateTime departure;
        LocalDateTime arrival;
        int capacity;
        double price;
        // Parse and validate the date, time, capacity, and price fields.
        try {
            departure = LocalDateTime.of(departureDate, LocalTime.parse(departureTime));
            arrival = LocalDateTime.of(arrivalDate, LocalTime.parse(arrivalTime));
            capacity = Integer.parseInt(capacityText);
            price = Double.parseDouble(priceText);
        } catch (DateTimeParseException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Time", "Use 24 hour time like 09:30 or 17:00.");
            return null;
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Invalid Number", "Seats must be a whole number and price a number.");
            return null;
        }

        // Arrival must be later than departure.
        if (!arrival.isAfter(departure)) {
            showAlert(Alert.AlertType.WARNING, "Invalid Times", "Arrival has to be after departure.");
            return null;
        }
        // Reject non-finite prices such as NaN and infinity.
        if (capacity <= 0 || price < 0 || !Double.isFinite(price)) {
            showAlert(Alert.AlertType.WARNING, "Invalid Number", "Seats must be above 0 and price can't be negative.");
            return null;
        }

        return new Flight(flightId, number, origin, destination, departure, arrival, capacity, bookedSeats, price);
    }

    // Return the selected flight, or null if no row is selected.
    private Flight getSelectedFlight() {
        int row = flightList.getSelectionModel().getSelectedIndex();
        if (row < 0 || row >= flights.size()) {
            return null;
        }
        return flights.get(row);
    }

    private void loadFlights() {
        flightList.getItems().clear();
        DateTimeFormatter format = DateTimeFormatter.ofPattern("MMM d HH:mm");
        // Empty criteria return all flights.
        try {
            flights = dao.searchFlights("", "", "");
        } catch (DatabaseOperationException e) {
            flights = new ArrayList<>();
            showAlert(Alert.AlertType.ERROR, "Flight List Error",
                    "Could not load flights because of a database error. Please try again later.");
            return;
        }
        for (Flight flight : flights) {
            flightList.getItems().add(String.format("%s  %s to %s  |  %s - %s  |  $%.2f  |  %d/%d booked",
                    flight.getFlightNumber(), flight.getOriginCity(), flight.getDestinationCity(),
                    flight.getDepartureTime().format(format), flight.getArrivalTime().format(format),
                    flight.getPrice(), flight.getBookedSeats(), flight.getCapacity()));
        }
    }

    // Populate the form with the selected flight's details.
    private void fillForm(Flight flight) {
        numberField.setText(flight.getFlightNumber());
        originField.setText(flight.getOriginCity());
        destinationField.setText(flight.getDestinationCity());
        departureDatePicker.setValue(flight.getDepartureTime().toLocalDate());
        departureTimeField.setText(flight.getDepartureTime().toLocalTime().format(TIME_FORMAT));
        arrivalDatePicker.setValue(flight.getArrivalTime().toLocalDate());
        arrivalTimeField.setText(flight.getArrivalTime().toLocalTime().format(TIME_FORMAT));
        capacityField.setText(String.valueOf(flight.getCapacity()));
        priceField.setText(String.valueOf(flight.getPrice()));
    }

    // Clear the form and selection.
    private void clearForm() {
        flightList.getSelectionModel().clearSelection();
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

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

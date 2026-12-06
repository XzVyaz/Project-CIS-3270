package org.example.javafx_ui;

import java.util.List;


// Defines the reservation system's database operations.
public interface ReservationOperations {

    boolean registerUser(User user);
    User loginUser(String username, String password);
    String recoverPassword(String username, String securityAnswer);
    List<Flight> searchFlights(String origin, String destination, String date);
    String bookFlight(int userId, Flight flight);
    boolean cancelBooking(int userId, int flightId);
    List<Flight> getUserBookings(int userId);

    // Flight management operations.
    boolean addFlight(Flight flight);
    boolean updateFlight(Flight flight);
    boolean deleteFlight(int flightId);
}

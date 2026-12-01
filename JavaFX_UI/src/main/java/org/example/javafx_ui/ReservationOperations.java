package org.example.javafx_ui;

import java.util.List;


// Interface defining core database operations for the reservation system.
public interface ReservationOperations {

    boolean registerUser(User user);
    User loginUser(String username, String password);
    String recoverPassword(String username, String securityAnswer);
    List<Flight> searchFlights(String origin, String destination, String date);
    String bookFlight(int userId, Flight flight);
    boolean cancelBooking(int userId, int flightId);
    List<Flight> getUserBookings(int userId);

    // Admin operations
    boolean addFlight(Flight flight);
    boolean updateFlight(Flight flight);
    boolean deleteFlight(int flightId);
}

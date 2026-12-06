package org.example.javafx_ui;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


// Performs database operations for reservations and users.
public class ReservationDAO implements ReservationOperations{

    @Override
    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (first_name, last_name, address, zip, state, username, password, email, ssn, security_question, security_answer, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getFirstName());
            stmt.setString(2, user.getLastName());
            stmt.setString(3, user.getAddress());
            stmt.setString(4, user.getZip());
            stmt.setString(5, user.getState());
            stmt.setString(6, user.getUsername());
            stmt.setString(7, user.getPassword());
            stmt.setString(8, user.getEmail());
            stmt.setString(9, user.getSsn());
            stmt.setString(10, user.getSecurityQuestion());
            stmt.setString(11, user.getSecurityAnswer());
            stmt.setString(12, user.getRole());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Registration error: " + e.getMessage());
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                return false;
            }
            throw new DatabaseOperationException("Could not register the account.", e);
        }
    }

    @Override
    public User loginUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String role = rs.getString("role");
                if ("ADMIN".equalsIgnoreCase(role)) {
                    return new Admin(rs.getInt("user_id"), rs.getString("first_name"), rs.getString("last_name"),
                            rs.getString("address"), rs.getString("zip"), rs.getString("state"),
                            rs.getString("username"), rs.getString("password"), rs.getString("email"),
                            rs.getString("ssn"), rs.getString("security_question"), rs.getString("security_answer"));
                } else {
                    return new Customer(rs.getInt("user_id"), rs.getString("first_name"), rs.getString("last_name"),
                            rs.getString("address"), rs.getString("zip"), rs.getString("state"),
                            rs.getString("username"), rs.getString("password"), rs.getString("email"),
                            rs.getString("ssn"), rs.getString("security_question"), rs.getString("security_answer"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
            throw new DatabaseOperationException("Could not complete login.", e);
        }
        return null;
    }

    @Override
    public String recoverPassword(String username, String securityAnswer) {
        String sql = "SELECT password FROM users WHERE username = ? AND security_answer = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, securityAnswer);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getString("password");
            }
        } catch (SQLException e) {
            System.err.println("Password recovery error: " + e.getMessage());
            throw new DatabaseOperationException("Could not retrieve password recovery information.", e);
        }
        return null;
    }

    @Override
    public List<Flight> searchFlights(String origin, String destination, String date) {
        List<Flight> flights = new ArrayList<>();
        String sql = "SELECT * FROM flights WHERE origin_city LIKE ? AND destination_city LIKE ? AND DATE(departure_time) LIKE ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + origin + "%");
            stmt.setString(2, "%" + destination + "%");
            stmt.setString(3, (date == null || date.isEmpty()) ? "%" : date);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                flights.add(mapResultSetToFlight(rs));
            }
        } catch (SQLException e) {
            System.err.println("Search flights error: " + e.getMessage());
            throw new DatabaseOperationException("Could not search flights.", e);
        }
        return flights;
    }

    public List<String> getFlightCities() throws SQLException {
        List<String> cities = new ArrayList<>();
        String sql = "SELECT city FROM ("
                + "SELECT origin_city AS city FROM flights "
                + "UNION "
                + "SELECT destination_city AS city FROM flights"
                + ") AS flight_cities "
                + "WHERE city IS NOT NULL AND TRIM(city) <> '' ORDER BY city";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                cities.add(rs.getString("city"));
            }
        }
        return cities;
    }

    @Override
    public String bookFlight(int userId, Flight targetFlight) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Reject bookings when the flight is full.
            if (targetFlight.isFull()) {
                return "Error: This flight is already full.";
            }

            // Reject duplicate bookings and overlapping flights.
            List<Flight> existingBookings = getUserBookings(userId);
            for (Flight booked : existingBookings) {
                if (booked.getFlightId() == targetFlight.getFlightId()) {
                    return "Error: You have already booked this flight.";
                }
                boolean overlaps = targetFlight.getDepartureTime().isBefore(booked.getArrivalTime()) &&
                        targetFlight.getArrivalTime().isAfter(booked.getDepartureTime());
                if (overlaps) {
                    return "Warning: Time conflict with existing flight " + booked.getFlightNumber() + ".";
                }
            }

            // Insert the booking and update the seat count in one transaction.
            conn.setAutoCommit(false);
            String insertSql = "INSERT INTO bookings (user_id, flight_id) VALUES (?, ?)";
            String updateSeatsSql = "UPDATE flights SET booked_seats = booked_seats + 1 WHERE flight_id = ? AND booked_seats < capacity";

            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                 PreparedStatement updateStmt = conn.prepareStatement(updateSeatsSql)) {
                insertStmt.setInt(1, userId);
                insertStmt.setInt(2, targetFlight.getFlightId());
                insertStmt.executeUpdate();

                updateStmt.setInt(1, targetFlight.getFlightId());
                int rows = updateStmt.executeUpdate();
                if (rows == 0) {
                    conn.rollback();
                    return "Error: Flight just filled up.";
                }
                conn.commit();
                return "Success: Flight booked!";
            } catch (SQLException ex) {
                conn.rollback();
                return "Database error while booking: " + ex.getMessage();
            }
        } catch (SQLException e) {
            return "Connection error: " + e.getMessage();
        }
    }

    @Override
    public boolean cancelBooking(int userId, int flightId) {
        String deleteSql = "DELETE FROM bookings WHERE user_id = ? AND flight_id = ?";
        String decrementSql = "UPDATE flights SET booked_seats = booked_seats - 1 WHERE flight_id = ? AND booked_seats > 0";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement delStmt = conn.prepareStatement(deleteSql);
                 PreparedStatement decStmt = conn.prepareStatement(decrementSql)) {
                delStmt.setInt(1, userId);
                delStmt.setInt(2, flightId);
                int deleted = delStmt.executeUpdate();

                if (deleted > 0) {
                    decStmt.setInt(1, flightId);
                    decStmt.executeUpdate();
                    conn.commit();
                    return true;
                }
                conn.rollback();
            } catch (SQLException ex) {
                conn.rollback();
            }
        } catch (SQLException e) {
            System.err.println("Cancel booking error: " + e.getMessage());
        }
        return false;
    }

    @Override
    public List<Flight> getUserBookings(int userId) {
        List<Flight> bookings = new ArrayList<>();
        String sql = "SELECT f.* FROM flights f JOIN bookings b ON f.flight_id = b.flight_id WHERE b.user_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                bookings.add(mapResultSetToFlight(rs));
            }
        } catch (SQLException e) {
            System.err.println("Get user bookings error: " + e.getMessage());
            throw new DatabaseOperationException("Could not load bookings.", e);
        }
        return bookings;
    }

    @Override
    public boolean addFlight(Flight flight) {
        String sql = "INSERT INTO flights (flight_number, origin_city, destination_city, departure_time, arrival_time, capacity, booked_seats, price) VALUES (?, ?, ?, ?, ?, ?, 0, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, flight.getFlightNumber());
            stmt.setString(2, flight.getOriginCity());
            stmt.setString(3, flight.getDestinationCity());
            stmt.setTimestamp(4, Timestamp.valueOf(flight.getDepartureTime()));
            stmt.setTimestamp(5, Timestamp.valueOf(flight.getArrivalTime()));
            stmt.setInt(6, flight.getCapacity());
            stmt.setDouble(7, flight.getPrice());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Add flight error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateFlight(Flight flight) {
        String sql = "UPDATE flights SET flight_number=?, origin_city=?, destination_city=?, departure_time=?, arrival_time=?, capacity=?, price=? WHERE flight_id=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, flight.getFlightNumber());
            stmt.setString(2, flight.getOriginCity());
            stmt.setString(3, flight.getDestinationCity());
            stmt.setTimestamp(4, Timestamp.valueOf(flight.getDepartureTime()));
            stmt.setTimestamp(5, Timestamp.valueOf(flight.getArrivalTime()));
            stmt.setInt(6, flight.getCapacity());
            stmt.setDouble(7, flight.getPrice());
            stmt.setInt(8, flight.getFlightId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Update flight error: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteFlight(int flightId) {
        String sql = "DELETE FROM flights WHERE flight_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, flightId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Delete flight error: " + e.getMessage());
            return false;
        }
    }

    private Flight mapResultSetToFlight(ResultSet rs) throws SQLException {
        return new Flight(
                rs.getInt("flight_id"),
                rs.getString("flight_number"),
                rs.getString("origin_city"),
                rs.getString("destination_city"),
                rs.getTimestamp("departure_time").toLocalDateTime(),
                rs.getTimestamp("arrival_time").toLocalDateTime(),
                rs.getInt("capacity"),
                rs.getInt("booked_seats"),
                rs.getDouble("price")
        );
    }
}

package org.example.javafx_ui;

import java.time.LocalDateTime;

// Represents a flight stored in the database.
public class Flight {

    private int flightId;
    private String flightNumber;
    private String originCity;
    private String destinationCity;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private int capacity;
    private int bookedSeats;
    private double price;

    public Flight(int flightId, String flightNumber, String originCity, String destinationCity,
                  LocalDateTime departureTime, LocalDateTime arrivalTime, int capacity, int bookedSeats, double price) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.originCity = originCity;
        this.destinationCity = destinationCity;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.capacity = capacity;
        this.bookedSeats = bookedSeats;
        this.price = price;
    }

    // Returns whether all seats are booked.
    public boolean isFull() {
        return bookedSeats >= capacity;
    }

    // Provide access to flight details.
    public int getFlightId() { return flightId; }
    public String getFlightNumber() { return flightNumber; }
    public String getOriginCity() { return originCity; }
    public String getDestinationCity() { return destinationCity; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public int getCapacity() { return capacity; }
    public int getBookedSeats() { return bookedSeats; }
    public double getPrice() { return price; }
}

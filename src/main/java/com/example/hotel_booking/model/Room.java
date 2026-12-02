package com.example.hotel_booking.model;

/**
 * A hotel room that guests can book.
 */
public class Room {

    private final Long id;
    private final String roomNumber;
    private final String type;
    private final int capacity;
    private final String description;
    private final double price;

    public Room(Long id, String roomNumber, String type, int capacity,
                String description, double price) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.type = type;
        this.capacity = capacity;
        this.description = description;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public String getType() {
        return type;
    }

    public int getCapacity() {
        return capacity;
    }

    public String getDescription() {
        return description;
    }

    /** Price per night in euros. */
    public double getPrice() {
        return price;
    }
}

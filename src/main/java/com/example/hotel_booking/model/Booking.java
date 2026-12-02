package com.example.hotel_booking.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * A reservation of one room by one guest for a range of nights.
 */
public class Booking {

    private final Long id;
    private final String guestName;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final Room room;

    public Booking(Long id, String guestName,
                   LocalDate checkIn, LocalDate checkOut,
                   Room room) {
        this.id = id;
        this.guestName = guestName;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.room = room;
    }

    public Long getId() {
        return id;
    }

    public String getGuestName() {
        return guestName;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public Room getRoom() {
        return room;
    }

    /** Number of nights between check-in and check-out. */
    public long getNights() {
        return ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    /** Total price for the whole stay. */
    public double getTotalPrice() {
        return getNights() * room.getPrice();
    }

    /** True if this booking uses the same room on at least one of the same nights. */
    public boolean overlaps(Room otherRoom, LocalDate otherCheckIn, LocalDate otherCheckOut) {
        return room.getId().equals(otherRoom.getId())
                && checkIn.isBefore(otherCheckOut)
                && otherCheckIn.isBefore(checkOut);
    }
}

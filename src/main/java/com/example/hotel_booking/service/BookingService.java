package com.example.hotel_booking.service;

import com.example.hotel_booking.model.Booking;
import com.example.hotel_booking.model.Room;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Creates, lists and cancels bookings.
 * Bookings are kept in memory, so they disappear when the app restarts.
 */
@Service
public class BookingService {

    private final List<Booking> bookings = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    /**
     * Books a room. Throws IllegalArgumentException with a message
     * that can be shown to the guest if the input is not valid.
     */
    public synchronized Booking createBooking(String guestName, LocalDate checkIn,
                                              LocalDate checkOut, Room room) {
        if (room == null) {
            throw new IllegalArgumentException("Choose a room to book.");
        }
        if (guestName == null || guestName.isBlank()) {
            throw new IllegalArgumentException("Enter the name the booking should be under.");
        }
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Choose both a check-in and a check-out date.");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in can't be in the past.");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Check-out must be at least one day after check-in.");
        }
        if (!isAvailable(room, checkIn, checkOut)) {
            throw new IllegalArgumentException("Room " + room.getRoomNumber()
                    + " is already booked for some of those nights. Try other dates or another room.");
        }

        Booking booking = new Booking(nextId.getAndIncrement(), guestName.trim(),
                checkIn, checkOut, room);
        bookings.add(booking);
        return booking;
    }

    public synchronized boolean isAvailable(Room room, LocalDate checkIn, LocalDate checkOut) {
        return bookings.stream().noneMatch(b -> b.overlaps(room, checkIn, checkOut));
    }

    /** All bookings, soonest check-in first. */
    public synchronized List<Booking> getAllBookings() {
        return bookings.stream()
                .sorted(Comparator.comparing(Booking::getCheckIn))
                .toList();
    }

    /** Removes a booking. Returns false if there was no booking with that id. */
    public synchronized boolean cancelBooking(Long id) {
        return bookings.removeIf(b -> b.getId().equals(id));
    }
}

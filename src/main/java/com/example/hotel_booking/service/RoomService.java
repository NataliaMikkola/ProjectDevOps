package com.example.hotel_booking.service;

import com.example.hotel_booking.model.Room;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Room search feature: finds rooms that fit the customer's budget.
 */
@Service
public class RoomService {

    private final List<Room> rooms = List.of(
            new Room(1L, "101", "Single room", 1,
                    "A quiet room facing the spruce forest, with a desk and a reading chair.", 80.0),
            new Room(2L, "102", "Double room", 2,
                    "A queen bed and a window over the lake.", 100.0),
            new Room(3L, "103", "Family suite", 4,
                    "Two bedrooms, a small kitchen and a balcony with a lake view.", 120.0)
    );

    public List<Room> getAllRooms() {
        return rooms;
    }

    public Optional<Room> findById(Long id) {
        return rooms.stream()
                .filter(room -> room.getId().equals(id))
                .findFirst();
    }

    /** Returns the rooms whose price per night is at most maxPrice. */
    public List<Room> findRoomsUnderPrice(double maxPrice) {
        if (maxPrice < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        return rooms.stream()
                .filter(room -> room.getPrice() <= maxPrice)
                .toList();
    }
}

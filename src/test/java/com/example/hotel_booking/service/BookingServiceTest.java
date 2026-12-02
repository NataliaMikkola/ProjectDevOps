package com.example.hotel_booking.service;

import com.example.hotel_booking.model.Booking;
import com.example.hotel_booking.model.Room;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BookingServiceTest {

    private final BookingService bookingService = new BookingService();
    private final Room room101 = new Room(1L, "101", "Single room", 1, "Test room", 80.0);
    private final Room room102 = new Room(2L, "102", "Double room", 2, "Test room", 100.0);

    // Dates relative to today so the tests never go stale
    private final LocalDate day10 = LocalDate.now().plusDays(10);
    private final LocalDate day13 = LocalDate.now().plusDays(13);
    private final LocalDate day15 = LocalDate.now().plusDays(15);

    @Test
    void createsBookingAndCalculatesTotalPrice() {
        Booking booking = bookingService.createBooking("Anna", day10, day13, room101);

        assertEquals(3, booking.getNights());
        assertEquals(240.0, booking.getTotalPrice());
        assertEquals(1, bookingService.getAllBookings().size());
    }

    @Test
    void trimsGuestName() {
        Booking booking = bookingService.createBooking("  Anna  ", day10, day13, room101);
        assertEquals("Anna", booking.getGuestName());
    }

    @Test
    void rejectsBlankGuestName() {
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking("   ", day10, day13, room101));
    }

    @Test
    void rejectsMissingDates() {
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking("Anna", null, day13, room101));
    }

    @Test
    void rejectsCheckInInThePast() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking("Anna", yesterday, day10, room101));
    }

    @Test
    void rejectsCheckOutOnOrBeforeCheckIn() {
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking("Anna", day10, day10, room101));
        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking("Anna", day13, day10, room101));
    }

    @Test
    void rejectsOverlappingBookingForSameRoom() {
        bookingService.createBooking("Anna", day10, day15, room101);

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking("Ben", day13, day15.plusDays(2), room101));
    }

    @Test
    void allowsCheckInOnTheDayAnotherGuestChecksOut() {
        bookingService.createBooking("Anna", day10, day13, room101);

        assertDoesNotThrow(() -> bookingService.createBooking("Ben", day13, day15, room101));
    }

    @Test
    void allowsSameDatesInDifferentRooms() {
        bookingService.createBooking("Anna", day10, day13, room101);

        assertDoesNotThrow(() -> bookingService.createBooking("Ben", day10, day13, room102));
    }

    @Test
    void listsBookingsByCheckInDate() {
        bookingService.createBooking("Later", day13, day15, room101);
        bookingService.createBooking("Sooner", day10, day13, room102);

        assertEquals("Sooner", bookingService.getAllBookings().get(0).getGuestName());
    }

    @Test
    void cancelsBooking() {
        Booking booking = bookingService.createBooking("Anna", day10, day13, room101);

        assertTrue(bookingService.cancelBooking(booking.getId()));
        assertTrue(bookingService.getAllBookings().isEmpty());
        assertFalse(bookingService.cancelBooking(booking.getId()));
    }
}

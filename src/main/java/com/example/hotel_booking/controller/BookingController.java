package com.example.hotel_booking.controller;

import com.example.hotel_booking.model.Booking;
import com.example.hotel_booking.model.Room;
import com.example.hotel_booking.service.BookingService;
import com.example.hotel_booking.service.RoomService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
public class BookingController {

    private final RoomService roomService;
    private final BookingService bookingService;

    public BookingController(RoomService roomService, BookingService bookingService) {
        this.roomService = roomService;
        this.bookingService = bookingService;
    }

    /** Shows the booking form for one room. */
    @GetMapping("/rooms/{id}/book")
    public String bookingForm(@PathVariable("id") Long id, Model model) {
        model.addAttribute("room", findRoom(id));
        model.addAttribute("today", LocalDate.now());
        return "book";
    }

    /** Handles the booking form. On success, goes to the bookings page. */
    @PostMapping("/rooms/{id}/book")
    public String book(@PathVariable("id") Long id,
                       @RequestParam(name = "guestName", required = false) String guestName,
                       @RequestParam(name = "checkIn", required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
                       @RequestParam(name = "checkOut", required = false)
                       @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
                       Model model,
                       RedirectAttributes redirectAttributes) {

        Room room = findRoom(id);
        try {
            Booking booking = bookingService.createBooking(guestName, checkIn, checkOut, room);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Room " + room.getRoomNumber() + " is booked for " + booking.getGuestName() + ".");
            return "redirect:/bookings";
        } catch (IllegalArgumentException e) {
            // Show the form again with the error and what the guest already typed
            model.addAttribute("room", room);
            model.addAttribute("today", LocalDate.now());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("guestName", guestName);
            model.addAttribute("checkIn", checkIn);
            model.addAttribute("checkOut", checkOut);
            return "book";
        }
    }

    @GetMapping("/bookings")
    public String bookings(Model model) {
        model.addAttribute("bookings", bookingService.getAllBookings());
        return "bookings";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancel(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        if (bookingService.cancelBooking(id)) {
            redirectAttributes.addFlashAttribute("successMessage", "Booking cancelled.");
        }
        return "redirect:/bookings";
    }

    private Room findRoom(Long id) {
        return roomService.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Room not found"));
    }
}

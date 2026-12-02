package com.example.hotel_booking.controller;

import com.example.hotel_booking.model.Room;
import com.example.hotel_booking.service.RoomService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class HomeController {

    private final RoomService roomService;

    public HomeController(RoomService roomService) {
        this.roomService = roomService;
    }

    /** Room list, optionally filtered by the most a guest wants to pay per night. */
    @GetMapping("/")
    public String home(@RequestParam(name = "maxPrice", required = false) Double maxPrice,
                       Model model) {

        List<Room> rooms;
        if (maxPrice == null) {
            rooms = roomService.getAllRooms();
        } else if (maxPrice < 0) {
            model.addAttribute("searchError", "Enter a price of 0 or more.");
            rooms = roomService.getAllRooms();
        } else {
            rooms = roomService.findRoomsUnderPrice(maxPrice);
        }

        model.addAttribute("rooms", rooms);
        model.addAttribute("maxPrice", maxPrice);
        return "index";
    }
}

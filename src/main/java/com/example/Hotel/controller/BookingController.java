package com.example.Hotel.controller;

import com.example.Hotel.model.Booking;
import com.example.Hotel.model.Room;
import com.example.Hotel.service.BookingService;
import com.example.Hotel.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private RoomService roomService;

    @GetMapping
    public String showBookingManagement(Model model) {
        List<Room> allRooms = roomService.getAllRooms();
        // để hiển thị tên phòng trong bảng
        Map<String, String> roomMap = allRooms.stream()
                .collect(Collectors.toMap(Room::getRoomId, Room::getRoomNumber));

        model.addAttribute("roomMap", roomMap);
        model.addAttribute("allRooms", allRooms);
        model.addAttribute("allBookings", bookingService.getAllBookings());
        model.addAttribute("newBooking", new Booking());

        return "booking/booking-management";
    }

    @PostMapping("/save")
    public String saveBooking(@ModelAttribute("newBooking") Booking booking) {
        bookingService.createBooking(booking);
        return "redirect:/admin/bookings";
    }
    @PostMapping("/checkin/{bookingId}")
    public String checkInBooking(@PathVariable String bookingId) {
        bookingService.checkIn(bookingId);
        return "redirect:/admin/bookings";
    }
    @PostMapping("/checkout/{bookingId}")
    public String checkOutBooking(@PathVariable String bookingId) {
        bookingService.checkOut(bookingId);
        return "redirect:/admin/bookings";
    }

}
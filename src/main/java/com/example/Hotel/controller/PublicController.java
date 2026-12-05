package com.example.Hotel.controller;

import com.example.Hotel.model.Booking;
import com.example.Hotel.model.Room;
import com.example.Hotel.service.BookingService;
import com.example.Hotel.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class PublicController {

    @Autowired
    private RoomService roomService;

    @Autowired
    private BookingService bookingService;

    /**
     * Trang chủ
     */
    @GetMapping("/")
    public String showHomepage(Model model) {
        List<Room> allRooms = roomService.getAllRooms();
        List<Room> featuredRooms = allRooms.stream()
                .filter(room -> "TRONG".equals(room.getStatus()))
                .collect(Collectors.toList());
        model.addAttribute("featuredRooms", featuredRooms);
        return "public/index";
    }

    /**
     Trang danh sách tất cả phòng (Chỉ hiện phòng TRỐNG)
     */
    @GetMapping("/public/rooms")
    public String showAllRooms(Model model) {
        List<Room> availableRooms = roomService.getAllRooms().stream()
                .filter(room -> "TRONG".equals(room.getStatus()))
                .collect(Collectors.toList());
        model.addAttribute("rooms", availableRooms);
        return "public/public-rooms";
    }

    /**
     Trang Form đặt phòng cho khách
     */
    @GetMapping("/public/booking/{roomId}")
    public String showBookingForm(@PathVariable String roomId, Model model) {
        Room room = roomService.findById(roomId);

        // Nếu phòng không tồn tại hoặc không trống, quay về danh sách
        if (room == null || !"TRONG".equals(room.getStatus())) {
            return "redirect:/public/rooms";
        }

        Booking booking = new Booking();
        booking.setRoomId(roomId); // Gán sẵn ID phòng vào đơn

        model.addAttribute("room", room);
        model.addAttribute("newBooking", booking);

        return "public/public-booking";
    }

    /**
     Xử lý lưu đơn đặt phòng của khách
     */
    @PostMapping("/public/booking/save")
    public String savePublicBooking(@ModelAttribute("newBooking") Booking booking) {
        bookingService.createBooking(booking);
        return "redirect:/public/booking-success";
    }

    /**
     Trang thông báo thành công
     */
    @GetMapping("/public/booking-success")
    public String showSuccessPage() {
        return "public/booking-success";
    }
}
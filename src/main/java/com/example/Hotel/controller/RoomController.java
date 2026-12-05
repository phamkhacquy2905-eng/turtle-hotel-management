package com.example.Hotel.controller;

import com.example.Hotel.model.Room;
import com.example.Hotel.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/rooms")
public class RoomController {

    @Autowired
    private RoomService roomService;
    @GetMapping
    public String showRoomManagement(Model model) {
        model.addAttribute("rooms", roomService.getAllRooms());
        model.addAttribute("newRoom", new Room());
        model.addAttribute("pageTitle", "Tạo Mới Phòng");
        return "rooms/room-management"; // Trả về file room-management.html
    }

    // Hiển thị form CHỈNH SỬA
    @GetMapping("/edit/{roomId}")
    public String showEditRoomForm(@PathVariable String roomId, Model model) {
        model.addAttribute("rooms", roomService.getAllRooms());
        model.addAttribute("newRoom", roomService.findById(roomId));
        model.addAttribute("pageTitle", "Chỉnh Sửa Phòng");
        return "rooms/room-management"; // Dùng chung 1 file HTML
    }

    // Hàm save này đã HỖ TRỢ CẢ THÊM MỚI VÀ CẬP NHẬT
    @PostMapping("/save")
    public String saveRoom(@ModelAttribute("newRoom") Room room) {
        roomService.saveRoom(room);
        return "redirect:/admin/rooms"; // Quay lại trang quản lý
    }

    // Xử lý XÓA
    @GetMapping("/delete/{roomId}")
    public String deleteRoom(@PathVariable String roomId) {
        roomService.deleteRoom(roomId);
        return "redirect:/admin/rooms";
    }
}
package com.example.Hotel.controller;

import com.example.Hotel.model.Staff;
import com.example.Hotel.service.StaffService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/staff")
public class StaffController {

    @Autowired
    private StaffService staffService;

    // Hiển thị form THÊM MỚI
    @GetMapping
    public String showStaffManagement(Model model) {
        model.addAttribute("allStaff", staffService.getAllStaff());
        model.addAttribute("newStaff", new Staff());
        model.addAttribute("pageTitle", "Tạo Mới Nhân Viên"); // Thêm tiêu đề
        return "staff/staff-management";
    }

    // Hiển thị form CHỈNH SỬA
    @GetMapping("/edit/{staffId}")
    public String showEditStaffForm(@PathVariable String staffId, Model model) {
        model.addAttribute("allStaff", staffService.getAllStaff());
        model.addAttribute("newStaff", staffService.findById(staffId)); // Tải nhân viên cần sửa
        model.addAttribute("pageTitle", "Chỉnh Sửa Nhân Viên"); // Đổi tiêu đề
        return "staff/staff-management"; // Dùng chung 1 file HTML
    }


    @PostMapping("/save")
    public String saveStaff(@ModelAttribute("newStaff") Staff staff) {
        staffService.saveStaff(staff);
        return "redirect:/admin/staff";
    }

    // HÀM Xử lý XÓA
    @GetMapping("/delete/{staffId}")
    public String deleteStaff(@PathVariable String staffId) {
        staffService.deleteStaff(staffId);
        return "redirect:/admin/staff";
    }
}
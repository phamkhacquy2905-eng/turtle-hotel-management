package com.example.Hotel.service;

import com.example.Hotel.model.Staff;
import com.example.Hotel.repository.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StaffService {

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<Staff> getAllStaff() {
        return staffRepository.findAll();
    }

    // HÀM MỚI
    public Staff findById(String staffId) {
        // Tạm thời dùng hàm findAll để tìm (nếu bạn chưa có findById trong Repository)
        return staffRepository.findAll().stream()
                .filter(s -> s.getStaffId().equals(staffId))
                .findFirst()
                .orElse(null);
    }

    // SỬA LẠI HÀM NÀY
    public void saveStaff(Staff staff) {

        // 1. Trường hợp THÊM MỚI
        if (staff.getStaffId() == null || staff.getStaffId().isEmpty()) {
            staff.setStaffId("S" + System.currentTimeMillis());
            // Chỉ mã hóa mật khẩu khi thêm mới
            staff.setPassword(passwordEncoder.encode(staff.getPassword()));
        }
        // 2. Trường hợp CẬP NHẬT
        else {
            // Lấy nhân viên cũ từ DB
            Staff existingStaff = findById(staff.getStaffId());

            // Kiểm tra xem mật khẩu trên form có rỗng không
            if (staff.getPassword() == null || staff.getPassword().isEmpty()) {
                // Nếu rỗng, giữ nguyên mật khẩu cũ (đã mã hóa)
                staff.setPassword(existingStaff.getPassword());
            } else {
                // Nếu người dùng nhập mật khẩu mới, mã hóa nó
                staff.setPassword(passwordEncoder.encode(staff.getPassword()));
            }
        }

        staffRepository.save(staff);
    }

    // HÀM MỚI
    public void deleteStaff(String staffId) {
        staffRepository.deleteById(staffId);
    }
}
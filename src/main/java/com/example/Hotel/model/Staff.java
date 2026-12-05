package com.example.Hotel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Staff {
    private String staffId;
    private String username;
    private String password; // Mật khẩu (chưa mã hóa khi ở form)
    private String fullName;
    private String role; // Ví dụ: ADMIN, RECEPTIONIST
}
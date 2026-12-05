package com.example.Hotel.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Room {
    private String roomId;
    private String roomNumber;
    private String roomType; // Standard, VIP, Suite
    private BigDecimal pricePerNight;
    private String status; // TRONG, DANG_O, DANG_DON
    private String imageName; // Thêm ảnh

}
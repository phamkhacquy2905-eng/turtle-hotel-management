package com.example.Hotel.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceUsage {
    private String usageId;
    private String bookingId; // Liên kết với Booking
    private String serviceId; // Liên kết với HotelService
    private int quantity;
    private BigDecimal totalPrice;
}
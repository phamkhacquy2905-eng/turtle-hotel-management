package com.example.Hotel.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardStats {
    private BigDecimal totalRevenue;
    private long totalCompletedBookings;
    private long currentOccupancyCount;
    private long totalRooms;
    private double occupancyPercentage;
}

package com.example.Hotel.service;

import com.example.Hotel.dto.DashboardStats;
import com.example.Hotel.model.Booking;
import com.example.Hotel.model.Room;
import com.example.Hotel.repository.BookingRepository;
import com.example.Hotel.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ReportService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RoomRepository roomRepository;

    public DashboardStats getDashboardStats() {
        List<Booking> allBookings = bookingRepository.findAll();
        List<Room> allRooms = roomRepository.findAll();

        // 1. Tính Tổng doanh thu
        BigDecimal totalRevenue = allBookings.stream()
                .filter(b -> "HOAN_THANH".equals(b.getStatus()))
                .map(Booking::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 2. Tổng số booking hoàn thành
        long totalCompletedBookings = allBookings.stream()
                .filter(b -> "HOAN_THANH".equals(b.getStatus()))
                .count();

        // 3. Tính số phòng
        long totalRooms = allRooms.size();

        // 4. Tính số phòng đang ở
        long currentOccupancyCount = allRooms.stream()
                .filter(r -> "DANG_O".equals(r.getStatus()))
                .count();

        // 5. Tính tỷ lệ lấp đầy
        double occupancyPercentage = 0.0;
        if (totalRooms > 0) {
            occupancyPercentage = ((double) currentOccupancyCount / totalRooms) * 100.0;
        }

        return new DashboardStats(
                totalRevenue,
                totalCompletedBookings,
                currentOccupancyCount,
                totalRooms,
                occupancyPercentage
        );
    }
}
package com.example.Hotel.service;

import com.example.Hotel.model.HotelService;
import com.example.Hotel.model.ServiceUsage;
import com.example.Hotel.repository.HotelServiceRepository;
import com.example.Hotel.repository.ServiceUsageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class HotelServiceService {

    @Autowired
    private HotelServiceRepository hotelServiceRepository;

    @Autowired
    private ServiceUsageRepository serviceUsageRepository;

    // Lấy danh sách tất cả dịch vụ (để hiển thị trong dropdown)
    public List<HotelService> getAllServices() {
        return hotelServiceRepository.findAll();
    }

    // Lấy danh sách dịch vụ đã dùng của 1 booking
    public List<ServiceUsage> getUsagesByBookingId(String bookingId) {
        return serviceUsageRepository.findByBookingId(bookingId);
    }

    // Thêm 1 dịch vụ vào booking
    public void addServiceToBooking(String bookingId, String serviceId, int quantity) {
        HotelService service = hotelServiceRepository.findById(serviceId);
        if (service == null) {
            System.err.println("Lỗi: Không tìm thấy dịch vụ " + serviceId);
            return;
        }

        // Tính tổng tiền cho dịch vụ này
        BigDecimal totalPrice = service.getPrice().multiply(new BigDecimal(quantity));

        // Tạo 1 lượt sử dụng mới
        ServiceUsage usage = new ServiceUsage(
                "SU" + System.currentTimeMillis(), // Tạo ID tạm
                bookingId,
                serviceId,
                quantity,
                totalPrice
        );

        serviceUsageRepository.save(usage);
    }

    // Tính tổng tiền dịch vụ cho 1 booking (dùng khi check-out)
    public BigDecimal getTotalServiceCostForBooking(String bookingId) {
        List<ServiceUsage> usages = serviceUsageRepository.findByBookingId(bookingId);
        BigDecimal total = BigDecimal.ZERO;
        for (ServiceUsage usage : usages) {
            total = total.add(usage.getTotalPrice());
        }
        return total;
    }
}
package com.example.Hotel.controller;

import com.example.Hotel.model.Booking;
import com.example.Hotel.model.HotelService;
import com.example.Hotel.model.ServiceUsage;
import com.example.Hotel.service.BookingService;
import com.example.Hotel.service.HotelServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/services")
public class ServiceController {

    @Autowired
    private HotelServiceService hotelServiceService;

    @Autowired
    private BookingService bookingService;

    @GetMapping
    public String showServiceManagement(Model model) {
        // Lấy tất cả booking
        List<Booking> allBookings = bookingService.getAllBookings();

        // Lọc ra những booking đang check-in
        List<Booking> checkedInBookings = allBookings.stream()
                .filter(b -> "DA_CHECKIN".equals(b.getStatus()))
                .collect(Collectors.toList());

        model.addAttribute("checkedInBookings", checkedInBookings);

        return "service/service-management"; // Trả về trang HTML
    }

    /**
     Hiển thị chi tiết và form thêm dịch vụ cho một booking cụ thể
     */
    @GetMapping("/booking/{bookingId}")
    public String showAddServiceForm(@PathVariable String bookingId, Model model) {
        // Lấy thông tin booking
        Booking booking = bookingService.findById(bookingId);

        // Lấy danh sách dịch vụ
        List<HotelService> allServices = hotelServiceService.getAllServices();

        // Lấy danh sách dịch vụ đã dùng
        List<ServiceUsage> usedServices = hotelServiceService.getUsagesByBookingId(bookingId);

        // Tạo Map (serviceId -> serviceName) để hiển thị tên dịch vụ đã dùng
        Map<String, String> serviceNameMap = allServices.stream()
                .collect(Collectors.toMap(HotelService::getServiceId, HotelService::getServiceName));

        model.addAttribute("booking", booking);
        model.addAttribute("allServices", allServices); // Cho dropdown
        model.addAttribute("usedServices", usedServices); // Cho bảng
        model.addAttribute("serviceNameMap", serviceNameMap);

        return "service/add-service-form"; // Trả về trang HTML mới
    }

    /**
     Xử lý việc thêm dịch vụ vào booking
     */
    @PostMapping("/add")
    public String addServiceToBooking(@RequestParam("bookingId") String bookingId,
                                      @RequestParam("serviceId") String serviceId,
                                      @RequestParam("quantity") int quantity) {

        hotelServiceService.addServiceToBooking(bookingId, serviceId, quantity);

        // Quay lại trang chi tiết của booking đó
        return "redirect:/admin/services/booking/" + bookingId;
    }
}
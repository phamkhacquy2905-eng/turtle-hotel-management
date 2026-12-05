package com.example.Hotel.service;

import com.example.Hotel.model.Booking;
import com.example.Hotel.model.Room;
import com.example.Hotel.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.List;


@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private RoomService roomService;

    @Autowired
    private HotelServiceService hotelServiceService;

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public void createBooking(Booking booking) {
        // Tạm thời, logic tính giá và kiểm tra phòng trống sẽ làm sau


        if (booking.getBookingId() == null || booking.getBookingId().isEmpty()) {
            booking.setBookingId("B" + System.currentTimeMillis());
        }
        booking.setStatus("DA_DAT");

        // Tạm thời set giá 0, sẽ tính khi check-out
        if (booking.getTotalPrice() == null) {
            booking.setTotalPrice(BigDecimal.ZERO);
        }

        bookingRepository.save(booking);

        // Khi tạo booking, ta cũng nên cập nhật phòng sang "DA_DAT"
        // (Nếu bạn muốn phòng bị khóa ngay khi đặt)
        // roomService.updateRoomStatus(booking.getRoomId(), "DA_DAT");
    }

    public void checkIn(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId);

        if (booking != null && "DA_DAT".equals(booking.getStatus())) {
            booking.setStatus("DA_CHECKIN");
            bookingRepository.save(booking);
            roomService.updateRoomStatus(booking.getRoomId(), "DANG_O");
        } else {
            System.err.println("Lỗi Check-in: Booking không hợp lệ hoặc đã check-in.");
        }
    }

    // HÀM MỚI: CHECK-OUT VÀ TÍNH TIỀN
    public void checkOut(String bookingId) {
        Booking booking = bookingRepository.findById(bookingId);
        Room room = roomService.findById(booking.getRoomId());

        if (booking != null && room != null && "DA_CHECKIN".equals(booking.getStatus())) {

            // 1. Tính tiền phòng
            long numberOfNights = ChronoUnit.DAYS.between(
                    booking.getCheckInDate(),
                    booking.getCheckOutDate()
            );
            if (numberOfNights == 0) {
                numberOfNights = 1;
            }
            BigDecimal roomTotalPrice = room.getPricePerNight().multiply(new BigDecimal(numberOfNights));

            // 2. TÍNH TIỀN DỊCH VỤ (MỚI)
            BigDecimal serviceTotalPrice = hotelServiceService.getTotalServiceCostForBooking(bookingId);

            // 3. Tính tổng hóa đơn
            BigDecimal finalTotalPrice = roomTotalPrice.add(serviceTotalPrice);

            // 4. Cập nhật Booking
            booking.setTotalPrice(finalTotalPrice); // Lưu tổng tiền cuối cùng
            booking.setStatus("HOAN_THANH");
            bookingRepository.save(booking);

            // 5. Cập nhật Phòng
            roomService.updateRoomStatus(booking.getRoomId(), "DANG_DON");

        } else {
            System.err.println("Lỗi Check-out: Booking không hợp lệ.");
        }
    }
    public Booking findById(String bookingId) {
        return bookingRepository.findById(bookingId);
    }
}
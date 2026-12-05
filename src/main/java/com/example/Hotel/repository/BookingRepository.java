package com.example.Hotel.repository;

import com.example.Hotel.model.Booking;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class BookingRepository {

    @Autowired
    private ExcelUtil excelUtil;

    private static final String FILE_NAME = "bookings.xlsx";
    private static final String SHEET_NAME = "Sheet1";

    public List<Booking> findAll() {
        List<Booking> bookings = new ArrayList<>();
        try (Workbook workbook = excelUtil.getWorkbook(FILE_NAME)) {
            Sheet sheet = excelUtil.getSheet(workbook, SHEET_NAME);

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Bỏ qua header

                String bookingId = excelUtil.getCellValue(row.getCell(0));
                if (bookingId.isEmpty()) continue;

                bookings.add(new Booking(
                        bookingId,
                        excelUtil.getCellValue(row.getCell(1)),
                        excelUtil.getCellValue(row.getCell(2)),
                        excelUtil.getCellValue(row.getCell(3)),
                        // Đọc ngày tháng (Lưu trong Excel dạng YYYY-MM-DD)
                        LocalDate.parse(excelUtil.getCellValue(row.getCell(4))),
                        LocalDate.parse(excelUtil.getCellValue(row.getCell(5))),
                        excelUtil.getCellValue(row.getCell(6)),
                        new BigDecimal(excelUtil.getCellValue(row.getCell(7))),
                        excelUtil.getCellValue(row.getCell(8))
                ));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public void save(Booking booking) {
        try (Workbook workbook = excelUtil.getWorkbook(FILE_NAME)) {
            Sheet sheet = excelUtil.getSheet(workbook, SHEET_NAME);

            Row targetRow = null;
            // Tìm để cập nhật
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;
                if (excelUtil.getCellValue(row.getCell(0)).equals(booking.getBookingId())) {
                    targetRow = row;
                    break;
                }
            }

            // Nếu không tìm thấy -> tạo hàng mới
            if (targetRow == null) {
                targetRow = sheet.createRow(sheet.getLastRowNum() + 1);
            }

            // Ghi dữ liệu
            targetRow.createCell(0).setCellValue(booking.getBookingId());
            targetRow.createCell(1).setCellValue(booking.getCustomerName());
            targetRow.createCell(2).setCellValue(booking.getCustomerPhone());
            targetRow.createCell(3).setCellValue(booking.getCustomerEmail());
            // Ghi ngày tháng (dạng YYYY-MM-DD)
            targetRow.createCell(4).setCellValue(booking.getCheckInDate().toString());
            targetRow.createCell(5).setCellValue(booking.getCheckOutDate().toString());
            targetRow.createCell(6).setCellValue(booking.getRoomId());
            targetRow.createCell(7).setCellValue(booking.getTotalPrice().doubleValue());
            targetRow.createCell(8).setCellValue(booking.getStatus());

            excelUtil.writeWorkbook(workbook, FILE_NAME);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public Booking findById(String bookingId) {
        if (bookingId == null || bookingId.isEmpty()) {
            return null;
        }
        try (Workbook workbook = excelUtil.getWorkbook(FILE_NAME)) {
            Sheet sheet = excelUtil.getSheet(workbook, SHEET_NAME);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Bỏ qua header

                String currentBookingId = excelUtil.getCellValue(row.getCell(0));
                if (currentBookingId.equals(bookingId)) {
                    return new Booking(
                            currentBookingId,
                            excelUtil.getCellValue(row.getCell(1)),
                            excelUtil.getCellValue(row.getCell(2)),
                            excelUtil.getCellValue(row.getCell(3)),
                            LocalDate.parse(excelUtil.getCellValue(row.getCell(4))),
                            LocalDate.parse(excelUtil.getCellValue(row.getCell(5))),
                            excelUtil.getCellValue(row.getCell(6)),
                            new BigDecimal(excelUtil.getCellValue(row.getCell(7))),
                            excelUtil.getCellValue(row.getCell(8))
                    );
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }
}


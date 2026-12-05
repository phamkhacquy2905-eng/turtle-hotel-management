package com.example.Hotel.repository;

import com.example.Hotel.model.ServiceUsage;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ServiceUsageRepository {

    @Autowired
    private ExcelUtil excelUtil;

    private static final String FILE_NAME = "service_usage.xlsx";
    private static final String SHEET_NAME = "Sheet1";

    // Tìm tất cả dịch vụ đã dùng cho 1 booking
    public List<ServiceUsage> findByBookingId(String bookingId) {
        List<ServiceUsage> usages = new ArrayList<>();
        try (Workbook workbook = excelUtil.getWorkbook(FILE_NAME)) {
            Sheet sheet = excelUtil.getSheet(workbook, SHEET_NAME);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;

                String currentBookingId = excelUtil.getCellValue(row.getCell(1));
                if (currentBookingId.equals(bookingId)) {
                    usages.add(new ServiceUsage(
                            excelUtil.getCellValue(row.getCell(0)),
                            currentBookingId,
                            excelUtil.getCellValue(row.getCell(2)),
                            (int) Double.parseDouble(excelUtil.getCellValue(row.getCell(3))),
                            new BigDecimal(excelUtil.getCellValue(row.getCell(4)))
                    ));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return usages;
    }

    // Lưu 1 dịch vụ đã dùng
    public void save(ServiceUsage usage) {
        try (Workbook workbook = excelUtil.getWorkbook(FILE_NAME)) {
            Sheet sheet = excelUtil.getSheet(workbook, SHEET_NAME);

            // Luôn là thêm mới, không cập nhật
            int rowNum = sheet.getLastRowNum() + 1;
            Row row = sheet.createRow(rowNum);

            row.createCell(0).setCellValue(usage.getUsageId());
            row.createCell(1).setCellValue(usage.getBookingId());
            row.createCell(2).setCellValue(usage.getServiceId());
            row.createCell(3).setCellValue(usage.getQuantity());
            row.createCell(4).setCellValue(usage.getTotalPrice().doubleValue());

            excelUtil.writeWorkbook(workbook, FILE_NAME);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

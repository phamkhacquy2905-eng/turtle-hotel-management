package com.example.Hotel.repository;

import com.example.Hotel.model.HotelService;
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
public class HotelServiceRepository {

    @Autowired
    private ExcelUtil excelUtil;

    private static final String FILE_NAME = "services.xlsx";
    private static final String SHEET_NAME = "Sheet1";

    public List<HotelService> findAll() {
        List<HotelService> services = new ArrayList<>();
        try (Workbook workbook = excelUtil.getWorkbook(FILE_NAME)) {
            Sheet sheet = excelUtil.getSheet(workbook, SHEET_NAME);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Bỏ qua header
                String serviceId = excelUtil.getCellValue(row.getCell(0));
                if (serviceId.isEmpty()) continue;

                services.add(new HotelService(
                        serviceId,
                        excelUtil.getCellValue(row.getCell(1)),
                        new BigDecimal(excelUtil.getCellValue(row.getCell(2)))
                ));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return services;
    }

    public HotelService findById(String serviceId) {
        return findAll().stream()
                .filter(s -> s.getServiceId().equals(serviceId))
                .findFirst()
                .orElse(null);
    }
}

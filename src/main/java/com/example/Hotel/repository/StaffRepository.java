package com.example.Hotel.repository;

import com.example.Hotel.model.Staff;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class StaffRepository {

    @Autowired
    private ExcelUtil excelUtil;

    private static final String FILE_NAME = "staff.xlsx";
    private static final String SHEET_NAME = "Sheet1";

    public List<Staff> findAll() {
        List<Staff> staffList = new ArrayList<>();
        try (Workbook workbook = excelUtil.getWorkbook(FILE_NAME)) {
            Sheet sheet = excelUtil.getSheet(workbook, SHEET_NAME);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;
                String staffId = excelUtil.getCellValue(row.getCell(0));
                if (staffId.isEmpty()) continue;

                staffList.add(new Staff(
                        staffId,
                        excelUtil.getCellValue(row.getCell(1)),
                        excelUtil.getCellValue(row.getCell(2)),
                        excelUtil.getCellValue(row.getCell(3)),
                        excelUtil.getCellValue(row.getCell(4))
                ));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return staffList;
    }

    // === CODE SỬA LỖI NẰM Ở HÀM SAVE NÀY ===
    public void save(Staff staffToSave) {
        // 1. Đọc tất cả nhân viên hiện có
        List<Staff> allStaff = findAll();
        boolean found = false;

        // 2. Tìm và Cập nhật nhân viên trong danh sách
        for (int i = 0; i < allStaff.size(); i++) {
            if (allStaff.get(i).getStaffId().equals(staffToSave.getStaffId())) {
                allStaff.set(i, staffToSave); // Cập nhật nhân viên
                found = true;
                break;
            }
        }

        // 3. Nếu không tìm thấy (thêm mới), thêm vào danh sách
        if (!found) {
            allStaff.add(staffToSave);
        }

        // 4. Ghi đè lại TOÀN BỘ file Excel (Cách này sẽ không bị lỗi đọc/ghi)
        try (Workbook workbook = new XSSFWorkbook()) { // Tạo 1 workbook MỚI
            Sheet sheet = workbook.createSheet(SHEET_NAME);

            // 4.1. Tạo Header
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("staffId");
            header.createCell(1).setCellValue("username");
            header.createCell(2).setCellValue("password");
            header.createCell(3).setCellValue("fullName");
            header.createCell(4).setCellValue("role");

            // 4.2. Ghi lại toàn bộ danh sách (đã cập nhật)
            int rowNum = 1;
            for (Staff staff : allStaff) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(staff.getStaffId());
                row.createCell(1).setCellValue(staff.getUsername());
                row.createCell(2).setCellValue(staff.getPassword());
                row.createCell(3).setCellValue(staff.getFullName());
                row.createCell(4).setCellValue(staff.getRole());
            }

            // 4.3. Lưu file
            try (FileOutputStream fos = new FileOutputStream(excelUtil.getExcelFilePath() + FILE_NAME)) {
                workbook.write(fos);
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Staff findByUsername(String username) {
        if (username == null || username.isEmpty()) {
            return null;
        }
        try (Workbook workbook = excelUtil.getWorkbook(FILE_NAME)) {
            Sheet sheet = excelUtil.getSheet(workbook, SHEET_NAME);
            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue;
                String currentUsername = excelUtil.getCellValue(row.getCell(1));
                if (currentUsername.equals(username)) {
                    return new Staff(
                            excelUtil.getCellValue(row.getCell(0)),
                            currentUsername,
                            excelUtil.getCellValue(row.getCell(2)),
                            excelUtil.getCellValue(row.getCell(3)),
                            excelUtil.getCellValue(row.getCell(4))
                    );
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void deleteById(String staffId) {
        if (staffId == null || staffId.isEmpty()) {
            return;
        }
        List<Staff> allStaff = findAll();
        List<Staff> updatedStaff = allStaff.stream()
                .filter(staff -> !staff.getStaffId().equals(staffId))
                .collect(Collectors.toList());

        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(SHEET_NAME);

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("staffId");
            header.createCell(1).setCellValue("username");
            header.createCell(2).setCellValue("password");
            header.createCell(3).setCellValue("fullName");
            header.createCell(4).setCellValue("role");

            int rowNum = 1;
            for (Staff staff : updatedStaff) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(staff.getStaffId());
                row.createCell(1).setCellValue(staff.getUsername());
                row.createCell(2).setCellValue(staff.getPassword());
                row.createCell(3).setCellValue(staff.getFullName());
                row.createCell(4).setCellValue(staff.getRole());
            }

            try (FileOutputStream fos = new FileOutputStream(excelUtil.getExcelFilePath() + FILE_NAME)) {
                workbook.write(fos);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
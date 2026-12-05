package com.example.Hotel.repository;

import java.math.BigDecimal;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import org.apache.poi.ss.usermodel.DateUtil;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

@Component
public class ExcelUtil {

    @Value("${excel.file.path}")
    private String excelFilePath;

    public Workbook getWorkbook(String fileName) throws IOException {
        try (FileInputStream fis = new FileInputStream(excelFilePath + fileName)) {
            return new XSSFWorkbook(fis);
        } catch (IOException e) {
            // Nếu file không tồn tại, tạo mới
            return new XSSFWorkbook();
        }
    }

    public Sheet getSheet(Workbook workbook, String sheetName) {
        Sheet sheet = workbook.getSheet(sheetName);
        if (sheet == null) {
            sheet = workbook.createSheet(sheetName);
        }
        return sheet;
    }

    public void writeWorkbook(Workbook workbook, String fileName) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(excelFilePath + fileName)) {
            workbook.write(fos);
        }
    }

    // Lấy giá trị Cell
    public String getCellValue(Cell cell) {
        if (cell == null) {
            return "";
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return new BigDecimal(cell.getNumericCellValue()).toPlainString();
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }

    public String getExcelFilePath() {
        return excelFilePath;
    }
}
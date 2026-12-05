package com.example.Hotel.repository;

import com.example.Hotel.model.Room;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Repository
public class RoomRepository {

    @Autowired
    private ExcelUtil excelUtil;

    private static final String FILE_NAME = "rooms.xlsx";
    private static final String SHEET_NAME = "Sheet1";

    /**
     Lấy danh sách tất cả các phòng từ file Excel
     */
    public List<Room> findAll() {
        List<Room> rooms = new ArrayList<>();
        try (Workbook workbook = excelUtil.getWorkbook(FILE_NAME)) {
            Sheet sheet = excelUtil.getSheet(workbook, SHEET_NAME);

            for (Row row : sheet) {
                if (row.getRowNum() == 0) continue; // Bỏ qua header

                String roomId = excelUtil.getCellValue(row.getCell(0));
                if (roomId.isEmpty()) continue; // Bỏ qua dòng trống

                // Đọc cột imageName (cột thứ 6, index 5)
                // Nếu file cũ chưa có cột này, getCell(5) có thể null -> xử lý an toàn
                String imageName = "";
                Cell imageCell = row.getCell(5);
                if (imageCell != null) {
                    imageName = excelUtil.getCellValue(imageCell);
                }

                rooms.add(new Room(
                        roomId,
                        excelUtil.getCellValue(row.getCell(1)), // roomNumber
                        excelUtil.getCellValue(row.getCell(2)), // roomType
                        new BigDecimal(excelUtil.getCellValue(row.getCell(3))), // price
                        excelUtil.getCellValue(row.getCell(4)), // status
                        imageName // imageName (MỚI)
                ));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return rooms;
    }

    /**
     Tìm phòng theo ID
     */
    public Room findById(String roomId) {
        if (roomId == null || roomId.isEmpty()) {
            return null;
        }
        // Sử dụng stream để tìm trong list đã load
        return findAll().stream()
                .filter(r -> r.getRoomId().equals(roomId))
                .findFirst()
                .orElse(null);
    }

    /**
     Lưu hoặc Cập nhật phòng vào file Excel
     */
    public void save(Room roomToSave) {
        // 1. Đọc tất cả dữ liệu hiện tại lên bộ nhớ
        List<Room> allRooms = findAll();
        boolean found = false;

        // 2. Cập nhật nếu đã tồn tại
        for (int i = 0; i < allRooms.size(); i++) {
            if (allRooms.get(i).getRoomId().equals(roomToSave.getRoomId())) {
                allRooms.set(i, roomToSave);
                found = true;
                break;
            }
        }

        // 3. Nếu không tìm thấy -> Thêm mới
        if (!found) {
            if (roomToSave.getRoomId() == null || roomToSave.getRoomId().isEmpty()) {
                // Tự tạo ID nếu chưa có (ví dụ R + timestamp)
                roomToSave.setRoomId("R" + System.currentTimeMillis());
            }
            allRooms.add(roomToSave);
        }

        // 4. Ghi đè lại toàn bộ file (An toàn nhất để tránh lỗi file lock)
        writeAllRoomsToFile(allRooms);
    }

    /**
     Xóa phòng theo ID
     */
    public void deleteById(String roomId) {
        if (roomId == null || roomId.isEmpty()) {
            return;
        }

        // 1. Lọc danh sách, loại bỏ phòng cần xóa
        List<Room> allRooms = findAll();
        List<Room> updatedRooms = allRooms.stream()
                .filter(room -> !room.getRoomId().equals(roomId))
                .collect(Collectors.toList());

        // 2. Ghi lại file
        writeAllRoomsToFile(updatedRooms);
    }

    /**
     Ghi danh sách phòng vào file Excel
     */
    private void writeAllRoomsToFile(List<Room> rooms) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet(SHEET_NAME);

            // Tạo Header
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("roomId");
            header.createCell(1).setCellValue("roomNumber");
            header.createCell(2).setCellValue("roomType");
            header.createCell(3).setCellValue("pricePerNight");
            header.createCell(4).setCellValue("status");
            header.createCell(5).setCellValue("imageName"); // Cột mới

            // Ghi dữ liệu
            int rowNum = 1;
            for (Room room : rooms) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(room.getRoomId());
                row.createCell(1).setCellValue(room.getRoomNumber());
                row.createCell(2).setCellValue(room.getRoomType());
                row.createCell(3).setCellValue(room.getPricePerNight().doubleValue());
                row.createCell(4).setCellValue(room.getStatus());

                // Ghi cột ảnh
                String img = room.getImageName();
                row.createCell(5).setCellValue(img != null ? img : "");
            }

            // Lưu xuống đĩa cứng
            try (FileOutputStream fos = new FileOutputStream(excelUtil.getExcelFilePath() + FILE_NAME)) {
                workbook.write(fos);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
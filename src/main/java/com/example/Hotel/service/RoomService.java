package com.example.Hotel.service;

import com.example.Hotel.model.Room;
import com.example.Hotel.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RoomService {

    @Autowired
    private RoomRepository roomRepository;

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public void saveRoom(Room room) {
        // Thêm logic nghiệp vụ ở đây, ví dụ:
        if (room.getStatus() == null || room.getStatus().isEmpty()) {
            room.setStatus("TRONG"); // Trạng thái mặc định
        }
        roomRepository.save(room);
    }

    public Room findById(String roomId) {
        return roomRepository.findById(roomId);
    }

    public void updateRoomStatus(String roomId, String newStatus) {
        Room room = roomRepository.findById(roomId);
        if (room != null) {
            room.setStatus(newStatus);
            roomRepository.save(room); // Hàm save sẽ tự động cập nhật
        } else {
            // Xử lý lỗi nếu phòng không tìm thấy (tùy chọn)
            System.err.println("Lỗi Check-in: Không tìm thấy phòng với ID: " + roomId);
        }
    }

    public void deleteRoom(String roomId) {
        roomRepository.deleteById(roomId);
    }
}

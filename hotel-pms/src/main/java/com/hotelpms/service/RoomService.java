package com.hotelpms.service;

import com.hotelpms.dto.RoomRequest;
import com.hotelpms.entity.Room;

import java.time.LocalDate;
import java.util.List;

public interface RoomService {
    Room createRoom(RoomRequest request);
    Room updateRoom(Long id, RoomRequest request);
    Room getRoomById(Long id);
    List<Room> getAllRooms();
    List<Room> getAvailableRooms(LocalDate checkIn, LocalDate checkOut);
    void deleteRoom(Long id);
}

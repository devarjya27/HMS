package com.hotel.model;

public interface RoomOperations {
    void addRoom(Room room);
    void bookRoom(int roomNumber, Guest guest);
    void checkoutRoom(int roomNumber);
    void deleteRoom(int roomNumber);
    java.util.List<Room> getAllRooms();
}

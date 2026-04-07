package com.hotel.logic;

import com.hotel.data.DataHandler;
import com.hotel.data.LogManager;
import com.hotel.model.Guest;
import com.hotel.model.Room;
import com.hotel.model.RoomOperations;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HotelManager implements RoomOperations {
    private List<Room> rooms;
    private final DataHandler<Room> dataHandler;
    private final ExecutorService saverExecutor;

    public HotelManager() {
        this.dataHandler = new DataHandler<>("rooms.dat");
        this.rooms = Collections.synchronizedList(dataHandler.loadData());
        this.saverExecutor = Executors.newSingleThreadExecutor();
    }

    @Override
    public synchronized void addRoom(Room room) {
        rooms.add(room);
        triggerBackgroundSave();
        LogManager.logTransaction("Added room " + room.getRoomNumber() + " (Type: " + room.getRoomType() + ")");
    }

    @Override
    public synchronized void bookRoom(int roomNumber, Guest guest) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber && !room.isOccupied()) {
                room.setOccupied(true);
                room.setOccupant(guest);
                triggerBackgroundSave();
                LogManager.logTransaction("Room " + roomNumber + " booked for " + guest.getName());
                return;
            }
        }
        throw new RuntimeException("Room " + roomNumber + " is either not found or already occupied.");
    }

    @Override
    public synchronized void checkoutRoom(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber && room.isOccupied()) {
                String guestName = room.getOccupant().getName();
                room.setOccupied(false);
                room.setOccupant(null);
                triggerBackgroundSave();
                LogManager.logTransaction("Room " + roomNumber + " checked out by " + guestName);
                return;
            }
        }
        throw new RuntimeException("Room " + roomNumber + " is either not found or not occupied.");
    }

    @Override
    public synchronized void deleteRoom(int roomNumber) {
        for (int i = 0; i < rooms.size(); i++) {
            Room room = rooms.get(i);
            if (room.getRoomNumber() == roomNumber) {
                if (room.isOccupied()) {
                    throw new RuntimeException("Room " + roomNumber + " is occupied. Check out the guest before deleting it.");
                }

                rooms.remove(i);
                triggerBackgroundSave();
                LogManager.logTransaction("Deleted room " + roomNumber + " (Type: " + room.getRoomType() + ")");
                return;
            }
        }
        throw new RuntimeException("Room " + roomNumber + " not found.");
    }

    @Override
    public synchronized List<Room> getAllRooms() {
        return new ArrayList<>(rooms);
    }

    private void triggerBackgroundSave() {
        saverExecutor.submit(() -> {
            dataHandler.saveData(new ArrayList<>(rooms));
            System.out.println("Data saved automatically in background thread.");
        });
    }

    public void shutdown() {
        saverExecutor.shutdown();
    }
}

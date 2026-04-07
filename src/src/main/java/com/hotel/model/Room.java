package com.hotel.model;

import java.io.Serializable;

public abstract class Room implements Serializable {
    private static final long serialVersionUID = 1L;
    private int roomNumber;
    private boolean isOccupied;
    private Guest occupant;
    private double basePrice;

    public Room(int roomNumber, double basePrice) {
        this.roomNumber = roomNumber;
        this.basePrice = basePrice;
        this.isOccupied = false;
        this.occupant = null;
    }

    public int getRoomNumber() { return roomNumber; }
    public boolean isOccupied() { return isOccupied; }
    public Guest getOccupant() { return occupant; }
    public double getBasePrice() { return basePrice; }

    public void setOccupied(boolean occupied) { isOccupied = occupied; }
    public void setOccupant(Guest occupant) { this.occupant = occupant; }

    public abstract double calculateTotalBill(int days);
    public abstract String getRoomType();

    @Override
    public String toString() {
        return "Room #" + roomNumber + " (" + getRoomType() + ") - " + (isOccupied ? "Occupied by " + occupant.getName() : "Available");
    }
}

package com.hotel.model;

public class StandardRoom extends Room {
    public StandardRoom(int roomNumber, double basePrice) {
        super(roomNumber, basePrice);
    }

    @Override
    public double calculateTotalBill(int days) {
        return getBasePrice() * days;
    }

    @Override
    public String getRoomType() {
        return "Standard";
    }
}

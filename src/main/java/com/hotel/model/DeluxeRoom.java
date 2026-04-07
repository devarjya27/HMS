package com.hotel.model;

public class DeluxeRoom extends Room {
    private static final double LUXURY_TAX = 0.15;

    public DeluxeRoom(int roomNumber, double basePrice) {
        super(roomNumber, basePrice);
    }

    @Override
    public double calculateTotalBill(int days) {
        double subtotal = getBasePrice() * days;
        return subtotal + (subtotal * LUXURY_TAX);
    }

    @Override
    public String getRoomType() {
        return "Deluxe";
    }
}

package com.smt.common.exceptions;

public class VehicleNotFoundException extends RuntimeException {
    public VehicleNotFoundException(String licensePlate) {
        super("Vehicle not found for license plate: " + licensePlate);
    }
}
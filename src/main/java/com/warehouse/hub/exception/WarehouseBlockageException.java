package com.warehouse.hub.exception;

public class WarehouseBlockageException extends RuntimeException {

    private final String robotId;
    private final String binLocation;

    public WarehouseBlockageException(String message, String robotId, String binLocation) {
        super(message);
        this.robotId = robotId;
        this.binLocation = binLocation;
    }

    public String getRobotId() {
        return robotId;
    }

    public String getBinLocation() {
        return binLocation;
    }
}

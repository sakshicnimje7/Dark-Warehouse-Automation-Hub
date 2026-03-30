package com.warehouse.hub.dto;

import jakarta.validation.constraints.NotBlank;

public class ExceptionNotificationRequest {

    @NotBlank
    private String robotId;

    @NotBlank
    private String binLocation;

    @NotBlank
    private String reason;

    public String getRobotId() {
        return robotId;
    }

    public void setRobotId(String robotId) {
        this.robotId = robotId;
    }

    public String getBinLocation() {
        return binLocation;
    }

    public void setBinLocation(String binLocation) {
        this.binLocation = binLocation;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}

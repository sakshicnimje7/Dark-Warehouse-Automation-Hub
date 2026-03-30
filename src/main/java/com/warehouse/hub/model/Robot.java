package com.warehouse.hub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "robot")
public class Robot {

    @Id
    @Column(nullable = false)
    private String robotId;

    private Long currentTask;

    @Column(nullable = false)
    private Boolean isBlocked;

    public String getRobotId() {
        return robotId;
    }

    public void setRobotId(String robotId) {
        this.robotId = robotId;
    }

    public Long getCurrentTask() {
        return currentTask;
    }

    public void setCurrentTask(Long currentTask) {
        this.currentTask = currentTask;
    }

    public Boolean getIsBlocked() {
        return isBlocked;
    }

    public void setIsBlocked(Boolean blocked) {
        isBlocked = blocked;
    }
}

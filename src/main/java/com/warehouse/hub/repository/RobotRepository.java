package com.warehouse.hub.repository;

import com.warehouse.hub.model.Robot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RobotRepository extends JpaRepository<Robot, String> {
}

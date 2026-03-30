package com.warehouse.hub.repository;

import com.warehouse.hub.model.WarehouseTask;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WarehouseTaskRepository extends JpaRepository<WarehouseTask, Long> {
}
